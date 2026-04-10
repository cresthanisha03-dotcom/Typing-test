package util;

import model.TypingStats;

public interface TypingSubject {
    void addObserver(TypingObserver observer);

    void removeObserver(TypingObserver observer);

    void notifyObservers(TypingStats stats);
}
