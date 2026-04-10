package util;

import dao.TestResultDAO;
import dao.TrainingDAO;
import dao.UserDAO;
import model.User;
import service.PromptService;
import service.SceneManager;
import service.TrainingService;
import service.TypingTestService;

public class AppContext {
    private final UserDAO userDAO = new UserDAO();
    private final TestResultDAO testResultDAO = new TestResultDAO();
    private final TrainingDAO trainingDAO = new TrainingDAO();
    private final PromptService promptService = new PromptService();
    private final TypingTestService typingTestService = new TypingTestService(promptService, testResultDAO);
    private final TrainingService trainingService = new TrainingService(promptService, trainingDAO);

    private SceneManager sceneManager;
    private User currentUser;

    public void initialize() throws Exception {
        DatabaseConnection.getInstance().initializeSchema();
    }

    public UserDAO getUserDAO() {
        return userDAO;
    }

    public TestResultDAO getTestResultDAO() {
        return testResultDAO;
    }

    public TrainingDAO getTrainingDAO() {
        return trainingDAO;
    }

    public TypingTestService getTypingTestService() {
        return typingTestService;
    }

    public TrainingService getTrainingService() {
        return trainingService;
    }

    public SceneManager getSceneManager() {
        return sceneManager;
    }

    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }
}
