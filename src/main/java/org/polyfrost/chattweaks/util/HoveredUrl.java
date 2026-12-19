package org.polyfrost.chattweaks.util;

import org.jetbrains.annotations.Nullable;

public interface HoveredUrl {
    @Nullable
    default String chattweaks$hoveredUrl(double mouseX, double mouseY) {
        throw new UnsupportedOperationException("Implemented by ChatHoverMixin");
    }
}
