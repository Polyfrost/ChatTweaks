package org.polyfrost.chattweaks.mixins;

import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;
import org.polyfrost.chattweaks.util.MessageMeta;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MutableComponent.class)
public class MutableComponentMixin implements MessageMeta {

    @Unique
    private int chattweaks$stampWidth;

    @Unique
    private long chattweaks$time;

    @Unique
    private int chattweaks$count;

    @Unique
    @Nullable
    private String chattweaks$json;

    @Override
    public int chattweaks$getStampWidth() {
        return chattweaks$stampWidth;
    }

    @Override
    public void chattweaks$setStampWidth(int width) {
        this.chattweaks$stampWidth = width;
    }

    @Override
    public long chattweaks$getTime() {
        return chattweaks$time;
    }

    @Override
    public void chattweaks$setTime(long time) {
        this.chattweaks$time = time;
    }

    @Override
    public int chattweaks$getCount() {
        return chattweaks$count;
    }

    @Override
    public void chattweaks$setCount(int count) {
        this.chattweaks$count = count;
    }

    @Override
    @Nullable
    public String chattweaks$getJson() {
        return chattweaks$json;
    }

    @Override
    public void chattweaks$setJson(String json) {
        this.chattweaks$json = json;
    }
}
