package org.polyfrost.chattweaks.util;

public interface MessageMeta {
    int chattweaks$getStampWidth();

    void chattweaks$setStampWidth(int width);

    // epoch seconds or 0 if the message should be drawn as is
    long chattweaks$getTime();

    void chattweaks$setTime(long time);

    int chattweaks$getCount();

    void chattweaks$setCount(int count);
}
