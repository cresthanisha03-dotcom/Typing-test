package util;

import model.TestConfiguration;
import service.PromptService;

public interface TestModeStrategy {
    String buildPrompt(PromptService promptService, TestConfiguration configuration);

    long getRemainingSeconds(TestConfiguration configuration, long elapsedSeconds);

    boolean usesCountdown();

    boolean shouldFinish(TestConfiguration configuration, String promptText, String currentInput, long elapsedSeconds);
}
