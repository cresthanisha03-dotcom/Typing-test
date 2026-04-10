package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.text.TextFlow;
import model.TestConfiguration;
import model.TestResult;
import model.TypingStats;
import model.User;
import util.AppContext;
import util.CustomModeStrategy;
import util.PromptHighlighter;
import util.TestModeStrategy;
import util.TimedModeStrategy;
import util.TypingObserver;
import util.WordCountModeStrategy;

public class TypingTestController implements ControlledScreen, TypingObserver {
    @FXML
    private ComboBox<String> modeComboBox;

    @FXML
    private Spinner<Integer> timeSpinner;

    @FXML
    private Spinner<Integer> wordSpinner;

    @FXML
    private Label userLabel;

    @FXML
    private Label modeHintLabel;

    @FXML
    private Label timerValueLabel;

    @FXML
    private Label wpmValueLabel;

    @FXML
    private Label accuracyValueLabel;

    @FXML
    private Label progressValueLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private ScrollPane promptScrollPane;

    @FXML
    private TextFlow promptFlow;

    @FXML
    private TextArea inputArea;

    @FXML
    private Button startTestButton;

    @FXML
    private Button endTestButton;

    private AppContext appContext;
    private String promptText = "";

    @Override
    public void setAppContext(AppContext appContext) {
        this.appContext = appContext;
        appContext.getTypingTestService().setOnFinished(this::handleFinishedResult);
        appContext.getTypingTestService().removeObserver(this);
        appContext.getTypingTestService().addObserver(this);
        configureView();
    }

    @FXML
    private void initialize() {
        modeComboBox.setItems(FXCollections.observableArrayList("Timed", "Word Count", "Custom"));
        modeComboBox.getSelectionModel().selectFirst();
        modeComboBox.valueProperty().addListener((observable, oldValue, newValue) -> updateModeHint());

        timeSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(15, 300, 60));
        wordSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 200, 40));

        if (promptFlow != null) {
            promptFlow.setLineSpacing(6.0);
            if (promptScrollPane != null) {
                promptFlow.prefWidthProperty().bind(promptScrollPane.widthProperty().subtract(20));
            }
        }

        inputArea.textProperty().addListener((observable, oldValue, newValue) -> {
            if (appContext != null && appContext.getTypingTestService().isActiveSession()) {
                appContext.getTypingTestService().processInput(newValue);
                updatePromptHighlight(newValue);
            }
        });
    }

    @FXML
    private void handleStartTest() {
        try {
            User currentUser = appContext.getCurrentUser();
            if (currentUser == null) {
                showWarning("User Required", "Go back to the dashboard and select a user first.");
                return;
            }

            TestConfiguration configuration = buildConfiguration();
            appContext.getTypingTestService().startTest(configuration, currentUser);
            promptText = appContext.getTypingTestService().getPromptText();
            updatePromptHighlight("");
            inputArea.clear();
            inputArea.setDisable(false);
            inputArea.requestFocus();
            statusLabel.setText("Test running");
            updateControlsForSession(true);
        } catch (Exception exception) {
            showError("Start Test Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleEndTest() {
        if (appContext == null || !appContext.getTypingTestService().isActiveSession()) {
            showWarning("No Active Test", "Start a test before trying to end it.");
            return;
        }

        appContext.getTypingTestService().forceStop();
        promptText = appContext.getTypingTestService().previewPrompt(buildConfiguration());
        updatePromptHighlight("");
        inputArea.setDisable(true);
        inputArea.clear();
        statusLabel.setText("Test ended manually");
        updateControlsForSession(false);
    }

    @FXML
    private void goBack() {
        try {
            appContext.getTypingTestService().forceStop();
            appContext.getTypingTestService().removeObserver(this);
            appContext.getSceneManager().switchTo("/view/Dashboard.fxml", "INTERACTIVE TYPING SPEED TEST AND TRAINING SYSTEM");
        } catch (Exception exception) {
            showError("Navigation Failed", exception.getMessage());
        }
    }

    @Override
    public void onStatsUpdated(TypingStats stats) {
        timerValueLabel.setText(stats.getTimerDisplay());
        wpmValueLabel.setText(String.format("%.2f", stats.getWpm()));
        accuracyValueLabel.setText(String.format("%.2f%%", stats.getAccuracy()));
        progressValueLabel.setText(stats.getProgressLabel());
        if (stats.isFinished()) {
            inputArea.setDisable(true);
            statusLabel.setText("Test completed");
        } else {
            statusLabel.setText("Typing in progress");
        }
    }

    private void handleFinishedResult(TestResult result) {
        inputArea.setDisable(true);
        inputArea.clear();
        statusLabel.setText("Test saved to database");
        updateControlsForSession(false);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Test Complete");
        alert.setHeaderText("Result stored successfully");
        alert.setContentText(String.format("WPM: %.2f | Accuracy: %.2f%%", result.getWpm(), result.getAccuracy()));
        alert.showAndWait();
    }

    private void configureView() {
        User currentUser = appContext.getCurrentUser();
        userLabel.setText(currentUser == null ? "No user selected" : currentUser.getName());
        inputArea.setDisable(true);
        promptText = "";
        updatePromptHighlight("");
        resetLabels();
        updateModeHint();
        updateControlsForSession(appContext != null && appContext.getTypingTestService().isActiveSession());
    }

    private void updateModeHint() {
        String mode = modeComboBox.getValue();
        if ("Timed".equals(mode)) {
            modeHintLabel.setText("Ends when the countdown reaches zero.");
        } else if ("Word Count".equals(mode)) {
            modeHintLabel.setText("Ends when the target word count is reached.");
        } else {
            modeHintLabel.setText("Ends when time expires or the word goal is reached.");
        }
    }

    private TestConfiguration buildConfiguration() {
        String selectedMode = modeComboBox.getValue();
        TestModeStrategy strategy;

        if ("Word Count".equals(selectedMode)) {
            strategy = new WordCountModeStrategy();
        } else if ("Custom".equals(selectedMode)) {
            strategy = new CustomModeStrategy();
        } else {
            strategy = new TimedModeStrategy();
        }

        return new TestConfiguration(strategy, timeSpinner.getValue(), wordSpinner.getValue(), "INTERMEDIATE");
    }

    private void resetLabels() {
        timerValueLabel.setText("00:00");
        wpmValueLabel.setText("0.00");
        accuracyValueLabel.setText("100.00%");
        progressValueLabel.setText("0 words");
        statusLabel.setText("Ready to start");
    }

    private void updateControlsForSession(boolean running) {
        if (startTestButton != null) {
            startTestButton.setDisable(running);
        }
        if (endTestButton != null) {
            endTestButton.setDisable(!running);
        }
    }

    private void updatePromptHighlight(String userInput) {
        if (promptFlow == null) {
            return;
        }

        PromptHighlighter.render(promptFlow, promptText, userInput);
        if (promptScrollPane != null) {
            promptScrollPane.setVvalue(0.0);
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
