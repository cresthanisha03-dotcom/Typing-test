import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import service.SceneManager;
import util.AppContext;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class TypingTestApplication extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            AppContext appContext = new AppContext();
            appContext.initialize();

            SceneManager sceneManager = new SceneManager(primaryStage, appContext);
            appContext.setSceneManager(sceneManager);
            sceneManager.switchTo("/view/Dashboard.fxml", "INTERACTIVE TYPING SPEED TEST AND TRAINING SYSTEM");
        } catch (Exception exception) {
            logStartupError(exception);

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Application Error");
            alert.setHeaderText("Failed to start the application");
            alert.setContentText(exception.getMessage()
                    + "\n\nSee startup-error.log in the project folder for full details.");
            alert.showAndWait();
        }
    }

    private void logStartupError(Exception exception) {
        try {
            StringWriter stringWriter = new StringWriter();
            exception.printStackTrace(new PrintWriter(stringWriter));
            Files.writeString(
                    Path.of("startup-error.log"),
                    stringWriter + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception ignored) {
            exception.printStackTrace();
        }
    }
}
