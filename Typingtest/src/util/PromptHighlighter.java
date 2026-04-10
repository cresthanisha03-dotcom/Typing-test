package util;

import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public final class PromptHighlighter {
    private static final Color UPCOMING_COLOR = Color.web("#17313f");
    private static final Color CORRECT_COLOR = Color.web("#1f8a46");
    private static final Color INCORRECT_COLOR = Color.web("#c0392b");

    private PromptHighlighter() {
    }

    public static void render(TextFlow textFlow, String promptText, String userInput) {
        textFlow.getChildren().clear();

        String safePrompt = promptText == null ? "" : promptText;
        String safeInput = userInput == null ? "" : userInput;

        for (int index = 0; index < safePrompt.length(); index++) {
            Text character = new Text(String.valueOf(safePrompt.charAt(index)));
            character.setStyle("-fx-font-size: 16px; -fx-font-family: 'Consolas';");

            if (index < safeInput.length()) {
                boolean correct = safeInput.charAt(index) == safePrompt.charAt(index);
                character.setFill(correct ? CORRECT_COLOR : INCORRECT_COLOR);
            } else {
                character.setFill(UPCOMING_COLOR);
            }

            textFlow.getChildren().add(character);
        }
    }
}
