package util;

public class RunningState implements TestState {
    @Override
    public void start(TestLifecycleContext context) {
    }

    @Override
    public void stop(TestLifecycleContext context) {
        context.setState(new EndState());
    }

    @Override
    public boolean canAcceptInput() {
        return true;
    }
}
