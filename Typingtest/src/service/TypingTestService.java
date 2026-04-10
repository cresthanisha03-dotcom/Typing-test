package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import dao.TestResultDAO;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import model.TestConfiguration;
import model.TestResult;
import model.TypingStats;
import model.User;
import util.EndState;
import util.StartState;
import util.TestLifecycleContext;
import util.TypingObserver;
import util.TypingSubject;

public class TypingTestService implements TypingSubject {
    private final PromptService promptService;
    private final TestResultDAO testResultDAO;
    private final List<TypingObserver> observers = new ArrayList<>();
    private final TestLifecycleContext lifecycleContext = new TestLifecycleContext();

    private Timeline timerTimeline;
    private TestConfiguration configuration;
    private User currentUser;
    private String promptText = "";
    private String currentInput = "";
    private long elapsedSeconds;
    private Consumer<TestResult> onFinished;
    private boolean resultSaved;
    private boolean activeSession;

    public TypingTestService(PromptService promptService, TestResultDAO testResultDAO) {
        this.promptService = promptService;
        this.testResultDAO = testResultDAO;
        lifecycleContext.setState(new StartState());
    }

    public void startTest(TestConfiguration configuration, User currentUser) {
        this.currentUser = currentUser;
        beginSession(configuration);
    }

    public void startTraining(TestConfiguration configuration) {
        this.currentUser = null;
        beginSession(configuration);
    }

    private void beginSession(TestConfiguration configuration) {
        forceStop();
        this.configuration = configuration;
        this.promptText = configuration.getStrategy().buildPrompt(promptService, configuration);
        this.currentInput = "";
        this.elapsedSeconds = 0;
        this.resultSaved = false;
        lifecycleContext.setState(new StartState());
        lifecycleContext.start();
        this.activeSession = true;
        emitStats(false);

        timerTimeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            elapsedSeconds++;
            emitStats(false);

            if (configuration.getStrategy().shouldFinish(configuration, promptText, currentInput, elapsedSeconds)) {
                finishSession();
            }
        }));
        timerTimeline.setCycleCount(Timeline.INDEFINITE);
        timerTimeline.playFromStart();
    }

    public void processInput(String input) {
        if (!lifecycleContext.canAcceptInput() || configuration == null) {
            return;
        }

        currentInput = input == null ? "" : input;
        emitStats(false);

        if (configuration.getStrategy().shouldFinish(configuration, promptText, currentInput, elapsedSeconds)) {
            finishSession();
        }
    }

    public void forceStop() {
        if (timerTimeline != null) {
            timerTimeline.stop();
            timerTimeline = null;
        }
        activeSession = false;
        lifecycleContext.setState(new EndState());
    }

    public String getPromptText() {
        return promptText;
    }

    public String previewPrompt(TestConfiguration configuration) {
        if (configuration == null) {
            return "";
        }
        return configuration.getStrategy().buildPrompt(promptService, configuration);
    }

    public void setOnFinished(Consumer<TestResult> onFinished) {
        this.onFinished = onFinished;
    }

    public boolean isActiveSession() {
        return activeSession;
    }

    public TypingStats getCurrentStats() {
        return buildStats(false);
    }

    @Override
    public void addObserver(TypingObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(TypingObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(TypingStats stats) {
        for (TypingObserver observer : new ArrayList<>(observers)) {
            observer.onStatsUpdated(stats);
        }
    }

    private void emitStats(boolean finished) {
        notifyObservers(buildStats(finished));
    }

    private TypingStats buildStats(boolean finished) {
        int typedCharacters = currentInput.length();
        int correctCharacters = countCorrectCharacters(promptText, currentInput);
        double accuracy = typedCharacters == 0 ? 100.0 : (correctCharacters * 100.0) / typedCharacters;
        double minutes = Math.max(elapsedSeconds, 1) / 60.0;
        double wpm = (correctCharacters / 5.0) / minutes;
        int typedWords = countWords(currentInput);
        long remainingSeconds = configuration == null ? 0
                : configuration.getStrategy().getRemainingSeconds(configuration, elapsedSeconds);
        int targetWords = configuration == null ? 0 : configuration.getTargetWords();
        boolean countdownMode = configuration != null && configuration.getStrategy().usesCountdown();

        return new TypingStats(
                Math.max(wpm, 0.0),
                Math.max(0.0, Math.min(accuracy, 100.0)),
                elapsedSeconds,
                remainingSeconds,
                countdownMode,
                typedWords,
                targetWords,
                finished);
    }

    private void finishSession() {
        System.out.println("finishSession called! resultSaved: " + resultSaved + ", testResultDAO: " + (testResultDAO != null) + ", currentUser: " + (currentUser != null));
        if (resultSaved) {
            return;
        }

        if (timerTimeline != null) {
            timerTimeline.stop();
            timerTimeline = null;
        }

        lifecycleContext.stop();
        activeSession = false;
        TypingStats stats = buildStats(true);
        notifyObservers(stats);
        resultSaved = true;

        System.out.println("About to call onFinished callback. onFinished is null: " + (onFinished == null));
        if (testResultDAO != null && currentUser != null) {
            try {
                TestResult saved = testResultDAO.saveResult(
                        new TestResult(0, currentUser.getId(), stats.getWpm(), stats.getAccuracy(), LocalDateTime.now()));
                if (onFinished != null) {
                    onFinished.accept(saved);
                }
            } catch (Exception exception) {
                throw new RuntimeException("Failed to save test result: " + exception.getMessage(), exception);
            }
        } else if (onFinished != null) {
            System.out.println("Calling onFinished with dummy TestResult");
            onFinished.accept(new TestResult(0, 0, stats.getWpm(), stats.getAccuracy(), LocalDateTime.now()));
        }
    }

    private int countCorrectCharacters(String prompt, String input) {
        int limit = Math.min(prompt.length(), input.length());
        int correct = 0;

        for (int index = 0; index < limit; index++) {
            if (prompt.charAt(index) == input.charAt(index)) {
                correct++;
            }
        }

        return correct;
    }

    private int countWords(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return 0;
        }
        return trimmed.split("\\s+").length;
    }
}
