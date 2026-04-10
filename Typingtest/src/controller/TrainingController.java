package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.text.TextFlow;
import java.time.LocalDateTime;
import model.TrainingSession;
import model.User;
import util.AppContext;
import model.TypingStats;
import util.PromptHighlighter;
import util.TypingObserver;

public class TrainingController implements ControlledScreen, TypingObserver {
    private static final String DEFAULT_STATUS =
            "Select Beginner, Intermediate, Advanced, or Expert to begin training.";

    @FXML
    private ComboBox<String> difficultyComboBox;

    @FXML
    private ScrollPane promptScrollPane;

    @FXML
    private TextFlow promptFlow;

    @FXML
    private TextArea inputArea;

    @FXML
    private Label timerValueLabel;

    @FXML
    private Label wpmValueLabel;

    @FXML
    private Label accuracyValueLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Button startTrainingButton;

    @FXML
    private Button endSessionButton;

    @FXML
    private Label userLabel;

    private AppContext appContext;
    private String promptText = "";
    private String selectedDifficulty = "INTERMEDIATE";

    @Override
    public void setAppContext(AppContext appContext) {
        this.appContext = appContext;
        appContext.getTrainingService().setOnFinished(this::handleFinishedTraining);
        appContext.getTrainingService().removeObserver(this);
        appContext.getTrainingService().addObserver(this);
        inputArea.setDisable(true);
        statusLabel.setText(DEFAULT_STATUS);
        updateControlsForSession(false);

        // Display current user
        User currentUser = appContext.getCurrentUser();
        userLabel.setText(currentUser != null ? currentUser.getName() : "No user selected");
    }

    @FXML
    private void initialize() {
        difficultyComboBox.setItems(FXCollections.observableArrayList("Beginner", "Intermediate", "Advanced", "Expert"));
        difficultyComboBox.getSelectionModel().select("Intermediate");
        difficultyComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && inputArea.isDisabled()) {
                statusLabel.setText("Ready for " + newValue + " mode.");
            }
        });

        if (promptFlow != null) {
            promptFlow.setLineSpacing(6.0);
            if (promptScrollPane != null) {
                promptFlow.prefWidthProperty().bind(promptScrollPane.widthProperty().subtract(20));
            }
        }

        inputArea.textProperty().addListener((observable, oldValue, newValue) -> {
            if (appContext != null && appContext.getTrainingService().isActiveSession()) {
                appContext.getTrainingService().processInput(newValue);
                updatePromptHighlight(newValue);
            }
        });
    }

    @FXML
    private void handleStartTraining() {
        try {
            selectedDifficulty = difficultyComboBox.getValue().toUpperCase();
            int userId = appContext.getCurrentUser().getId();
            appContext.getTrainingService().startTraining(selectedDifficulty, userId);
            promptText = appContext.getTrainingService().getPromptText();
            updatePromptHighlight("");
            inputArea.clear();
            inputArea.setDisable(false);
            inputArea.requestFocus();
            statusLabel.setText(formatDifficultyLabel(selectedDifficulty) + " mode running");
            updateControlsForSession(true);
        } catch (Exception exception) {
            showError("Training Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleEndTraining() {
        if (appContext == null || !appContext.getTrainingService().isActiveSession()) {
            showError("No Active Session", "Start a training session before trying to end it.");
            return;
        }

        // Save the training session before stopping
        saveTrainingSession();

        appContext.getTrainingService().forceStop();
        promptText = appContext.getTrainingService().previewPrompt(selectedDifficulty);
        updatePromptHighlight("");
        inputArea.setDisable(true);
        inputArea.clear();
        statusLabel.setText(formatDifficultyLabel(selectedDifficulty) + " mode ended manually");
        updateControlsForSession(false);
    }

    private void saveTrainingSession() {
        try {
            // Get current user
            User currentUser = appContext.getCurrentUser();
            if (currentUser == null) return;

            // Get current stats from the typing test service
            model.TypingStats currentStats = appContext.getTrainingService().getCurrentStats();

            // Create training session with current stats
            String summary = String.format("Difficulty: %s | WPM: %.2f | Accuracy: %.2f%% | Date: %s | Manually Ended",
                    selectedDifficulty, currentStats.getWpm(), currentStats.getAccuracy(), LocalDateTime.now().withNano(0));
            TrainingSession session = new TrainingSession(0, currentUser.getId(), selectedDifficulty, summary);

            // Save to database
            appContext.getTrainingDAO().saveSession(session);

            System.out.println("Training session saved manually with ID: " + session.getId() + ", WPM: " + currentStats.getWpm() + ", Accuracy: " + currentStats.getAccuracy());

        } catch (Exception e) {
            System.err.println("Failed to save training session: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void goBack() {
        try {
            appContext.getTrainingService().forceStop();
            appContext.getTrainingService().removeObserver(this);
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
        if (stats.isFinished()) {
            inputArea.setDisable(true);
            statusLabel.setText(formatDifficultyLabel(selectedDifficulty) + " mode session completed");
        } else {
            statusLabel.setText("Training in progress");
        }
    }

    private void handleFinishedTraining(TrainingSession session) {
        System.out.println("handleFinishedTraining called with session ID: " + session.getId());
        inputArea.setDisable(true);
        inputArea.clear();
        statusLabel.setText(formatDifficultyLabel(selectedDifficulty) + " mode session saved");
        updateControlsForSession(false);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Training Complete");
        alert.setHeaderText("Session stored successfully");
        alert.setContentText(session.getResult());
        alert.showAndWait();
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

    private String formatDifficultyLabel(String difficulty) {
        if (difficulty == null || difficulty.isBlank()) {
            return "Training";
        }

        String lowerCase = difficulty.toLowerCase();
        return Character.toUpperCase(lowerCase.charAt(0)) + lowerCase.substring(1);
    }

    private void updateControlsForSession(boolean running) {
        if (startTrainingButton != null) {
            startTrainingButton.setDisable(running);
        }
        if (endSessionButton != null) {
            endSessionButton.setDisable(!running);
        }
    }

}
