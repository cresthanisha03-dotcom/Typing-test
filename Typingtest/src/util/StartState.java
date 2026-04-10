package util;

public class StartState implements TestState {
    @Override
    public void start(TestLifecycleContext context) {
        context.setState(new RunningState());
    }

    @Override
    public void stop(TestLifecycleContext context) {
        context.setState(new EndState());
    }

    @Override
    public boolean canAcceptInput() {
        return false;
    }
}
