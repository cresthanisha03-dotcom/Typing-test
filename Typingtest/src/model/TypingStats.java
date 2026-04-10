package model;

public class TypingStats {
    private final double wpm;
    private final double accuracy;
    private final long elapsedSeconds;
    private final long remainingSeconds;
    private final boolean countdownMode;
    private final int typedWords;
    private final int targetWords;
    private final boolean finished;

    public TypingStats(double wpm, double accuracy, long elapsedSeconds, long remainingSeconds,
            boolean countdownMode, int typedWords, int targetWords, boolean finished) {
        this.wpm = wpm;
        this.accuracy = accuracy;
        this.elapsedSeconds = elapsedSeconds;
        this.remainingSeconds = remainingSeconds;
        this.countdownMode = countdownMode;
        this.typedWords = typedWords;
        this.targetWords = targetWords;
        this.finished = finished;
    }

    public double getWpm() {
        return wpm;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public long getElapsedSeconds() {
        return elapsedSeconds;
    }

    public long getRemainingSeconds() {
        return remainingSeconds;
    }

    public boolean isCountdownMode() {
        return countdownMode;
    }

    public int getTypedWords() {
        return typedWords;
    }

    public int getTargetWords() {
        return targetWords;
    }

    public boolean isFinished() {
        return finished;
    }

    public String getTimerDisplay() {
        long secondsToShow = countdownMode ? remainingSeconds : elapsedSeconds;
        long minutes = secondsToShow / 60;
        long seconds = secondsToShow % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public String getProgressLabel() {
        if (targetWords > 0) {
            return typedWords + " / " + targetWords + " words";
        }
        return typedWords + " words";
    }
}
