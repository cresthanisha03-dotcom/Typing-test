package util;

import model.TestConfiguration;
import service.PromptService;

public class CustomModeStrategy implements TestModeStrategy {
    @Override
    public String buildPrompt(PromptService promptService, TestConfiguration configuration) {
        return promptService.buildPromptForWordTarget(configuration.getTargetWords(), configuration.getDifficulty());
    }

    @Override
    public long getRemainingSeconds(TestConfiguration configuration, long elapsedSeconds) {
        return Math.max(0, configuration.getDurationSeconds() - elapsedSeconds);
    }

    @Override
    public boolean usesCountdown() {
        return true;
    }

    @Override
    public boolean shouldFinish(TestConfiguration configuration, String promptText, String currentInput,
            long elapsedSeconds) {
        return elapsedSeconds >= configuration.getDurationSeconds()
                || countWords(currentInput) >= configuration.getTargetWords();
    }

    private int countWords(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return 0;
        }
        return trimmed.split("\\s+").length;
    }
}
