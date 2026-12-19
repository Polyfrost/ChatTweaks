package org.polyfrost.chattweaks.util;

import net.minecraft.network.chat.Component;

public interface MessageRecorder {
    default Component chattweaks$record(Component component) {
        throw new UnsupportedOperationException("Implemented by ChatComponentMixin");
    }
}
