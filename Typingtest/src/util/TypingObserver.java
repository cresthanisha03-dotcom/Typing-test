package util;

import model.TypingStats;

public interface TypingObserver {
    void onStatsUpdated(TypingStats stats);
}
