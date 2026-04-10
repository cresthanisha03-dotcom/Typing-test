package controller;

import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import model.User;
import util.AppContext;

public class DashboardController implements ControlledScreen {
    @FXML
    private ComboBox<User> userComboBox;

    @FXML
    private TextField newUserField;

    @FXML
    private Button refreshButton;

    private AppContext appContext;

    @Override
    public void setAppContext(AppContext appContext) {
        this.appContext = appContext;
        loadUsers();
    }

    @FXML
    private void initialize() {
        if (refreshButton != null) {
            refreshButton.setDefaultButton(false);
        }
    }

    @FXML
    private void handleCreateUser() {
        String userName = newUserField.getText() == null ? "" : newUserField.getText().trim();
        if (userName.isEmpty()) {
            showWarning("Validation", "Enter a name before creating a user.");
            return;
        }

        try {
            User createdUser = appContext.getUserDAO().createUser(userName);
            appContext.setCurrentUser(createdUser);
            newUserField.clear();
            loadUsers();
            userComboBox.getSelectionModel().select(createdUser);
        } catch (Exception exception) {
            showError("Create User Failed", exception.getMessage());
        }
    }

    @FXML
    private void handleRefreshUsers() {
        loadUsers();
    }

    @FXML
    private void handleSelectUser() {
        User selectedUser = userComboBox.getSelectionModel().getSelectedItem();
        if (selectedUser != null) {
            appContext.setCurrentUser(selectedUser);
        }
    }

    @FXML
    private void openTypingTest() {
        if (ensureUserSelected()) {
            navigate("/view/TypingTest.fxml", "INTERACTIVE TYPING SPEED TEST AND TRAINING SYSTEM");
        }
    }

    @FXML
    private void openTraining() {
        if (ensureUserSelected()) {
            navigate("/view/Training.fxml", "INTERACTIVE TYPING SPEED TEST AND TRAINING SYSTEM");
        }
    }

    @FXML
    private void openHistory() {
        if (ensureUserSelected()) {
            navigate("/view/ResultsHistory.fxml", "INTERACTIVE TYPING SPEED TEST AND TRAINING SYSTEM");
        } else {
            showWarning("No active user", "Select or create a user before viewing history.");
        }
    }

    private boolean ensureUserSelected() {
        User selectedUser = userComboBox.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showWarning("User Required", "Create or select a user to continue.");
            return false;
        }
        appContext.setCurrentUser(selectedUser);
        return true;
    }

    private void loadUsers() {
        if (appContext == null || userComboBox == null) {
            return;
        }

        try {
            List<User> users = appContext.getUserDAO().getAllUsers();
            userComboBox.setItems(FXCollections.observableArrayList(users));

            if (appContext.getCurrentUser() != null) {
                userComboBox.getSelectionModel().select(appContext.getCurrentUser());
            } else if (!users.isEmpty()) {
                userComboBox.getSelectionModel().selectFirst();
                appContext.setCurrentUser(userComboBox.getSelectionModel().getSelectedItem());
            }
        } catch (Exception exception) {
            showError("Load Users Failed", exception.getMessage());
        }
    }

    private void navigate(String fxmlPath, String title) {
        try {
            appContext.getSceneManager().switchTo(fxmlPath, title);
        } catch (Exception exception) {
            exception.printStackTrace();
            String message = exception.getClass().getSimpleName() + ": " + exception.getMessage();
            if (exception.getCause() != null) {
                message += "\nCause: " + exception.getCause().toString();
            }
            showError("Navigation Failed", message);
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
