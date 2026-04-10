package util;

public interface TestState {
    void start(TestLifecycleContext context);

    void stop(TestLifecycleContext context);

    boolean canAcceptInput();
}
