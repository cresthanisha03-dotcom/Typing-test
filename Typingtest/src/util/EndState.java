package util;

public class EndState implements TestState {
    @Override
    public void start(TestLifecycleContext context) {
    }

    @Override
    public void stop(TestLifecycleContext context) {
    }

    @Override
    public boolean canAcceptInput() {
        return false;
    }
}
