package model;

import util.TestModeStrategy;

public class TestConfiguration {
    private final TestModeStrategy strategy;
    private final int durationSeconds;
    private final int targetWords;
    private final String difficulty;

    public TestConfiguration(TestModeStrategy strategy, int durationSeconds, int targetWords, String difficulty) {
        this.strategy = strategy;
        this.durationSeconds = durationSeconds;
        this.targetWords = targetWords;
        this.difficulty = difficulty;
    }

    public TestModeStrategy getStrategy() {
        return strategy;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public int getTargetWords() {
        return targetWords;
    }

    public String getDifficulty() {
        return difficulty;
    }
}
