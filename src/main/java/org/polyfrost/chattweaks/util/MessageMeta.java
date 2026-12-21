package org.polyfrost.chattweaks.util;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public interface MessageMeta {
    int chattweaks$getStampWidth();

    void chattweaks$setStampWidth(int width);

    @Nullable
    Component chattweaks$getSource();

    void chattweaks$setSource(@Nullable Component source);
}
