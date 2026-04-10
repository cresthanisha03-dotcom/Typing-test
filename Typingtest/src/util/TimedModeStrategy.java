package util;

import model.TestConfiguration;
import service.PromptService;

public class TimedModeStrategy implements TestModeStrategy {
    @Override
    public String buildPrompt(PromptService promptService, TestConfiguration configuration) {
        int estimatedWords = Math.max(45, configuration.getDurationSeconds());
        return promptService.buildPromptForWordTarget(estimatedWords, configuration.getDifficulty());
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
        return elapsedSeconds >= configuration.getDurationSeconds();
    }
}
