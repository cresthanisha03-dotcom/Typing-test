package model;

public class TrainingSession {
    private int id;
    private int userId;
    private final String difficulty;
    private final String result;

    public TrainingSession(int id, int userId, String difficulty, String result) {
        this.id = id;
        this.userId = userId;
        this.difficulty = difficulty;
        this.result = result;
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

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getResult() {
        return result;
    }
}
