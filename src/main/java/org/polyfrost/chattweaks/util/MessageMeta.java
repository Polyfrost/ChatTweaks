package org.polyfrost.chattweaks.util;

public interface MessageMeta {
    default int chattweaks$getStampWidth() {
        throw new UnsupportedOperationException("Implemented by MutableComponentMixin");
    }

    default void chattweaks$setStampWidth(int width) {
        throw new UnsupportedOperationException("Implemented by MutableComponentMixin");
    }

    // epoch seconds or 0 if the message should be drawn as is
    default long chattweaks$getTime() {
        throw new UnsupportedOperationException("Implemented by MutableComponentMixin");
    }

    default void chattweaks$setTime(long time) {
        throw new UnsupportedOperationException("Implemented by MutableComponentMixin");
    }

    default int chattweaks$getCount() {
        throw new UnsupportedOperationException("Implemented by MutableComponentMixin");
    }

    default void chattweaks$setCount(int count) {
        throw new UnsupportedOperationException("Implemented by MutableComponentMixin");
    }
}
