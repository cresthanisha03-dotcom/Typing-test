package service;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import controller.ControlledScreen;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import util.AppContext;

public class SceneManager {
    private final Stage stage;
    private final AppContext appContext;

    public SceneManager(Stage stage, AppContext appContext) {
        this.stage = stage;
        this.appContext = appContext;
    }

    public void switchTo(String fxmlPath, String title) throws IOException {
        boolean wasShowing = stage.isShowing();
        boolean wasMaximized = stage.isMaximized();
        boolean wasFullScreen = stage.isFullScreen();
        double currentWidth = stage.getWidth();
        double currentHeight = stage.getHeight();

        // Normalize path: allow '/view/ResultsHistory.fxml', 'view/ResultsHistory.fxml' or just 'ResultsHistory.fxml'
        String normalized = fxmlPath.startsWith("/") ? fxmlPath.substring(1) : fxmlPath;
        if (normalized.startsWith("view/")) {
            normalized = normalized.substring("view/".length());
        }

        URL resource = null;
        resource = getClass().getClassLoader().getResource("view/" + normalized);
        if (resource == null) {
            resource = getClass().getClassLoader().getResource(normalized);
        }
        if (resource == null) {
            // fallback to explicit filesystem paths (useful in IDE non-resource setups)
            Path[] candidates = new Path[] {
                    Paths.get("src", "view", normalized),
                    Paths.get("Typingtest", "src", "view", normalized),
                    Paths.get("view", normalized),
                    Paths.get(normalized)
            };

            for (Path candidate : candidates) {
                if (Files.exists(candidate)) {
                    resource = candidate.toUri().toURL();
                    break;
                }
            }
        }

        if (resource == null) {
            throw new IOException("FXML not found: " + fxmlPath
                    + " (tried classpath and filesystem paths)." );
        }

        FXMLLoader loader = new FXMLLoader(resource);
        Parent root = loader.load();

        Object controller = loader.getController();
        if (controller instanceof ControlledScreen) {
            ((ControlledScreen) controller).setAppContext(appContext);
        }

        Scene scene;
        if (wasShowing && currentWidth > 0 && currentHeight > 0) {
            scene = new Scene(root, currentWidth, currentHeight);
        } else {
            scene = new Scene(root, 1100, 720);
        }

        URL cssResource = getClass().getClassLoader().getResource("view/styles.css");
        if (cssResource == null) {
            Path cssCandidate = Paths.get("src", "view", "styles.css");
            if (Files.exists(cssCandidate)) {
                cssResource = cssCandidate.toUri().toURL();
            }
        }

        if (cssResource == null) {
            throw new IOException("CSS not found: view/styles.css");
        }

        scene.getStylesheets().add(cssResource.toExternalForm());

        stage.setTitle(title);
        stage.setScene(scene);
        if (!wasShowing) {
            stage.setMinWidth(1100);
            stage.setMinHeight(720);
            stage.show();
        }

        if (wasMaximized) {
            stage.setMaximized(true);
        }
        if (wasFullScreen) {
            stage.setFullScreen(true);
        }
    }
}
