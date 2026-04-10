package service;

import java.time.LocalDateTime;
import java.util.function.Consumer;

import dao.TrainingDAO;
import model.TestConfiguration;
import model.TrainingSession;
import model.TypingStats;
import util.TimedModeStrategy;
import util.TypingObserver;
import util.TypingSubject;

public class TrainingService implements TypingSubject {
    private final TrainingDAO trainingDAO;
    private final TypingTestService typingTestService;
    private Consumer<TrainingSession> onFinished;

    public TrainingService(PromptService promptService, TrainingDAO trainingDAO) {
        this.trainingDAO = trainingDAO;
        this.typingTestService = new TypingTestService(promptService, null);
    }

    public void startTraining(String difficulty, int userId) {
        TestConfiguration configuration = new TestConfiguration(new TimedModeStrategy(), 60, 0, difficulty);

        typingTestService.setOnFinished(result -> {
            System.out.println("Training finished callback called!");
            System.out.println("Result - WPM: " + result.getWpm() + ", Accuracy: " + result.getAccuracy());
            String summary = String.format("Difficulty: %s | WPM: %.2f | Accuracy: %.2f%% | Date: %s",
                    difficulty, result.getWpm(), result.getAccuracy(), LocalDateTime.now().withNano(0));
            TrainingSession session = new TrainingSession(0, userId, difficulty, summary);
            System.out.println("Created training session for user: " + userId);

            try {
                TrainingSession savedSession = trainingDAO.saveSession(session);
                System.out.println("Training session saved with ID: " + savedSession.getId());
                if (onFinished != null) {
                    onFinished.accept(savedSession);
                }
            } catch (Exception exception) {
                System.err.println("ERROR: Failed to save training session: " + exception.getMessage());
                exception.printStackTrace();
                throw new RuntimeException("Failed to save training session: " + exception.getMessage(), exception);
            }
        });

        typingTestService.startTraining(configuration);
        System.out.println("Training started for user: " + userId + " with difficulty: " + difficulty);
    }

    public void processInput(String input) {
        typingTestService.processInput(input);
    }

    public TypingStats getCurrentStats() {
        return typingTestService.getCurrentStats();
    }

    public void forceStop() {
        typingTestService.forceStop();
    }

    public String getPromptText() {
        return typingTestService.getPromptText();
    }

    public String previewPrompt(String difficulty) {
        TestConfiguration configuration = new TestConfiguration(new TimedModeStrategy(), 60, 0, difficulty);
        return typingTestService.previewPrompt(configuration);
    }

    public void setOnFinished(Consumer<TrainingSession> onFinished) {
        this.onFinished = onFinished;
    }

    public boolean isActiveSession() {
        return typingTestService.isActiveSession();
    }

    @Override
    public void addObserver(TypingObserver observer) {
        typingTestService.addObserver(observer);
    }

    @Override
    public void removeObserver(TypingObserver observer) {
        typingTestService.removeObserver(observer);
    }

    @Override
    public void notifyObservers(TypingStats stats) {
        typingTestService.notifyObservers(stats);
    }
}
