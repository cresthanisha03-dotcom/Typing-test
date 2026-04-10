package util;

public class TestLifecycleContext {
    private TestState currentState;

    public void setState(TestState currentState) {
        this.currentState = currentState;
    }

    public void start() {
        currentState.start(this);
    }

    public void stop() {
        currentState.stop(this);
    }

    public boolean canAcceptInput() {
        return currentState != null && currentState.canAcceptInput();
    }
}
