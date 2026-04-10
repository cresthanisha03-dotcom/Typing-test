package controller;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import model.TestResult;
import model.TrainingSession;
import model.User;
import util.AppContext;

public class ResultsHistoryController implements ControlledScreen {
    // Inner class for displaying training sessions with user names
    public static class TrainingSessionDisplay {
        private final int id;
        private final String userName;
        private final String difficulty;
        private final String result;

        public TrainingSessionDisplay(int id, String userName, String difficulty, String result) {
            this.id = id;
            this.userName = userName;
            this.difficulty = difficulty;
            this.result = result;
        }

        public int getId() { return id; }
        public String getUserName() { return userName; }
        public String getDifficulty() { return difficulty; }
        public String getResult() { return result; }
    }
    @FXML
    private Label userLabel;

    @FXML
    private TableView<TestResult> resultsTable;

    @FXML
    private TableColumn<TestResult, Number> idColumn;

    @FXML
    private TableColumn<TestResult, String> dateColumn;

    @FXML
    private TableColumn<TestResult, Number> wpmColumn;

    @FXML
    private TableColumn<TestResult, Number> accuracyColumn;

    @FXML
    private TableView<TrainingSessionDisplay> trainingTable;

    @FXML
    private TableColumn<TrainingSessionDisplay, Number> trainingIdColumn;

    @FXML
    private TableColumn<TrainingSessionDisplay, String> trainingUserColumn;

    @FXML
    private TableColumn<TrainingSessionDisplay, String> trainingDifficultyColumn;

    @FXML
    private TableColumn<TrainingSessionDisplay, String> trainingResultColumn;

    @FXML
    private LineChart<String, Number> analyticsChart;

    @FXML
    private Label wpmMetricValueLabel;

    @FXML
    private Label accuracyMetricValueLabel;

    private AppContext appContext;

    @Override
    public void setAppContext(AppContext appContext) {
        this.appContext = appContext;

        // Check if FXML elements are properly injected
        if (userLabel == null || resultsTable == null || trainingTable == null || analyticsChart == null) {
            System.err.println("ERROR: FXML elements not properly injected in ResultsHistoryController");
            return;
        }

        configureTable();

        // make analytics axis more explicit
        if (analyticsChart.getXAxis() instanceof javafx.scene.chart.CategoryAxis) {
            ((javafx.scene.chart.CategoryAxis) analyticsChart.getXAxis()).setLabel("Recent Attempts");
        }
        if (analyticsChart.getYAxis() instanceof NumberAxis) {
            ((NumberAxis) analyticsChart.getYAxis()).setLabel("WPM / Accuracy (%)");
        }

        loadHistory();
    }

    @FXML
    private void handleRefresh() {
        loadHistory();
    }

    @FXML
    private void handleDeleteResult() {
        TestResult selectedResult = resultsTable.getSelectionModel().getSelectedItem();
        if (selectedResult == null) {
            showWarning("Selection Required", "Select a test result before deleting.");
            return;
        }
        if (trainingTable.getSelectionModel().getSelectedItem() != null) {
            showWarning("Selection Conflict", "Deselect any training session before deleting a test result.");
            return;
        }

        try {
            appContext.getTestResultDAO().deleteResult(selectedResult.getId());
            loadHistory();
        } catch (Exception exception) {
            showError("Delete Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleDeleteTrainingSession() {
        TrainingSessionDisplay selectedTraining = trainingTable.getSelectionModel().getSelectedItem();
        if (selectedTraining == null) {
            showWarning("Selection Required", "Select a training session before deleting.");
            return;
        }
        if (resultsTable.getSelectionModel().getSelectedItem() != null) {
            showWarning("Selection Conflict", "Deselect any test result before deleting a training session.");
            return;
        }

        try {
            appContext.getTrainingDAO().deleteSession(selectedTraining.getId());
            loadHistory();
        } catch (Exception exception) {
            showError("Delete Failed", exception.getMessage());
        }
    }

    @FXML
    private void goBack() {
        try {
            appContext.getSceneManager().switchTo("/view/Dashboard.fxml", "INTERACTIVE TYPING SPEED TEST AND TRAINING SYSTEM");
        } catch (Exception exception) {
            showError("Navigation Failed", exception.getMessage());
        }
    }

    private void configureTable() {
        idColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getId()));
        dateColumn.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));

        wpmColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getWpm()));
        wpmColumn.setCellFactory(column -> new TableCell<TestResult, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.0f WPM", item.doubleValue()));
                }
            }
        });

        accuracyColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getAccuracy()));
        accuracyColumn.setCellFactory(column -> new TableCell<TestResult, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.1f%%", item.doubleValue()));
                }
            }
        });

        // Configure training table columns
        trainingIdColumn.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getId()));
        trainingUserColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUserName()));
        trainingDifficultyColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDifficulty()));
        trainingResultColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getResult()));

        // ensure table headers remain strong and readable on dark theme
        wpmColumn.setStyle("-fx-alignment: CENTER;");
        accuracyColumn.setStyle("-fx-alignment: CENTER;");
        trainingIdColumn.setStyle("-fx-alignment: CENTER;");
        trainingDifficultyColumn.setStyle("-fx-alignment: CENTER;");
        trainingUserColumn.setStyle("-fx-alignment: CENTER;");
    }

    private void loadHistory() {
        if (appContext == null) {
            System.err.println("ERROR: appContext is null in loadHistory");
            return;
        }

        if (appContext.getCurrentUser() == null) {
            System.err.println("ERROR: currentUser is null in loadHistory");
            return;
        }

        try {
            User currentUser = appContext.getCurrentUser();
            System.out.println("Loading history for user: " + currentUser.getName());
            userLabel.setText(currentUser.getName());

            System.out.println("Loading test results...");
            List<TestResult> results = appContext.getTestResultDAO().getResultsByUser(currentUser.getId());
            System.out.println("Found " + results.size() + " test results");
            resultsTable.setItems(FXCollections.observableArrayList(results));

            System.out.println("Loading training sessions...");
            // Load training sessions for current user only
            List<TrainingSession> userTrainingSessions = appContext.getTrainingDAO().getSessionsByUser(currentUser.getId());
            System.out.println("Found " + userTrainingSessions.size() + " training sessions for user " + currentUser.getName());
            List<TrainingSessionDisplay> trainingDisplays = new ArrayList<>();
            for (TrainingSession session : userTrainingSessions) {
                trainingDisplays.add(new TrainingSessionDisplay(
                    session.getId(),
                    currentUser.getName(), // We know this is the current user
                    session.getDifficulty(),
                    session.getResult()
                ));
            }
            trainingTable.setItems(FXCollections.observableArrayList(trainingDisplays));
            System.out.println("Loaded " + trainingDisplays.size() + " training session displays");

            System.out.println("Populating chart...");
            populateChart(results);
            System.out.println("History loading completed successfully");
        } catch (Exception exception) {
            System.err.println("ERROR in loadHistory: " + exception.getMessage());
            exception.printStackTrace();
            showError("Load History Failed", "Error loading history: " + exception.getMessage());
        }
    }

    private void populateChart(List<TestResult> results) {
        analyticsChart.getData().clear();
        analyticsChart.setTitle("Performance Analytics");

        if (results.isEmpty()) {
            analyticsChart.setTitle("No performance data yet — run tests to fill chart.");
            wpmMetricValueLabel.setText("0");
            accuracyMetricValueLabel.setText("0%");
            return;
        }

        TestResult latestResult = results.get(results.size() - 1);
        wpmMetricValueLabel.setText(String.format("%.0f", latestResult.getWpm()));
        accuracyMetricValueLabel.setText(String.format("%.1f%%", latestResult.getAccuracy()));

        if (results.size() < 2) {
            analyticsChart.setTitle("Add at least 2 attempts to display trend lines clearly.");
        }

        double maxObservedValue = 0;
        for (TestResult result : results) {
            maxObservedValue = Math.max(maxObservedValue, Math.max(result.getWpm(), result.getAccuracy()));
        }

        // Scale the chart above 100 when needed so high WPM values remain readable.
        if (analyticsChart.getYAxis() instanceof NumberAxis) {
            NumberAxis yAxis = (NumberAxis) analyticsChart.getYAxis();
            yAxis.setAutoRanging(false);
            yAxis.setLowerBound(0);
            yAxis.setUpperBound(calculateYAxisUpperBound(maxObservedValue));
            yAxis.setTickUnit(calculateYAxisTickUnit(maxObservedValue));
            yAxis.setLabel("WPM / Accuracy (%)");
        }

        XYChart.Series<String, Number> wpmSeries = new XYChart.Series<>();
        wpmSeries.setName("WPM");

        XYChart.Series<String, Number> accuracySeries = new XYChart.Series<>();
        accuracySeries.setName("Accuracy");

        int startIndex = Math.max(0, results.size() - 10);
        for (int index = startIndex; index < results.size(); index++) {
            TestResult result = results.get(index);
            String label = String.valueOf(index - startIndex + 1);

            XYChart.Data<String, Number> wpmData = new XYChart.Data<>(label, result.getWpm());
            XYChart.Data<String, Number> accuracyData = new XYChart.Data<>(label, result.getAccuracy());

            String tooltipText = String.format("Attempt %d\nWPM: %.0f\nAccuracy: %.1f%%", index + 1, result.getWpm(), result.getAccuracy());
            Tooltip tooltip = new Tooltip(tooltipText);

            wpmData.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-background-color: #1d4ed8, white; -fx-background-radius: 7px; -fx-padding: 6px;");
                    Tooltip.install(newNode, tooltip);
                }
            });

            accuracyData.nodeProperty().addListener((obs, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-background-color: #f59e0b, white; -fx-background-radius: 7px; -fx-padding: 6px;");
                    Tooltip.install(newNode, tooltip);
                }
            });

            wpmSeries.getData().add(wpmData);
            accuracySeries.getData().add(accuracyData);
        }

        wpmSeries.nodeProperty().addListener((obs, oldNode, newNode) -> {
            if (newNode != null) {
                newNode.setStyle("-fx-stroke: #1d4ed8; -fx-stroke-width: 4px;");
            }
        });

        accuracySeries.nodeProperty().addListener((obs, oldNode, newNode) -> {
            if (newNode != null) {
                newNode.setStyle("-fx-stroke: #f59e0b; -fx-stroke-width: 4px;");
            }
        });

        analyticsChart.getData().add(wpmSeries);
        analyticsChart.getData().add(accuracySeries);
        updateSeriesVisibility();
    }

    private void updateSeriesVisibility() {
        if (analyticsChart.getData().isEmpty()) {
            return;
        }

        for (XYChart.Series<String, Number> series : analyticsChart.getData()) {
            if ("WPM".equals(series.getName()) || "Accuracy".equals(series.getName())) {
                series.getNode().setVisible(true);
                series.getData().forEach(data -> {
                    if (data.getNode() != null) {
                        data.getNode().setVisible(true);
                    }
                });
            }
        }
    }

    private double calculateYAxisUpperBound(double maxObservedValue) {
        if (maxObservedValue <= 100) {
            return 110;
        }

        double paddedValue = maxObservedValue * 1.15;
        return Math.ceil(paddedValue / 20.0) * 20.0;
    }

    private double calculateYAxisTickUnit(double maxObservedValue) {
        if (maxObservedValue <= 100) {
            return 10;
        }
        if (maxObservedValue <= 160) {
            return 20;
        }
        if (maxObservedValue <= 300) {
            return 25;
        }
        return 50;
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
