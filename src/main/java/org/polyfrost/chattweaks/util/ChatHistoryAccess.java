package org.polyfrost.chattweaks.util;

import org.polyfrost.chattweaks.features.ChatHistoryEntry;

import java.util.List;

public interface ChatHistoryAccess {
    default boolean chattweaks$isEmpty() {
        throw new UnsupportedOperationException("Implemented by ChatHistoryMixin");
    }

    default List<ChatHistoryEntry> chattweaks$captureHistory() {
        throw new UnsupportedOperationException("Implemented by ChatHistoryMixin");
    }

    default void chattweaks$beginSession(List<ChatHistoryEntry> restored, boolean clear, long sessionTime) {
        throw new UnsupportedOperationException("Implemented by ChatHistoryMixin");
    }
}
