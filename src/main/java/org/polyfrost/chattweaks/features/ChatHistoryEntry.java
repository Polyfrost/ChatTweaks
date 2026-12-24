package org.polyfrost.chattweaks.features;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.polyfrost.chattweaks.util.MessageMeta;

public record ChatHistoryEntry(@Nullable Component message, long time, int count, long sessionTime) {
    public static ChatHistoryEntry message(Component message) {
        return message instanceof MessageMeta meta
                ? new ChatHistoryEntry(message, meta.chattweaks$getTime(), meta.chattweaks$getCount(), 0L)
                : new ChatHistoryEntry(message, 0L, 0, 0L);
    }

    public static ChatHistoryEntry session(long sessionTime) {
        return new ChatHistoryEntry(null, 0L, 0, sessionTime);
    }

    public boolean isSession() {
        return message == null;
    }
}
