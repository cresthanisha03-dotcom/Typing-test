package model;

import java.time.LocalDateTime;

public class TestResult {
    private int id;
    private final int userId;
    private final double wpm;
    private final double accuracy;
    private final LocalDateTime date;

    public TestResult(int id, int userId, double wpm, double accuracy, LocalDateTime date) {
        this.id = id;
        this.userId = userId;
        this.wpm = wpm;
        this.accuracy = accuracy;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public double getWpm() {
        return wpm;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
