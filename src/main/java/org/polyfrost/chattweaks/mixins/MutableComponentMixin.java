package org.polyfrost.chattweaks.mixins;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;
import org.polyfrost.chattweaks.util.MessageMeta;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MutableComponent.class)
public class MutableComponentMixin implements MessageMeta {

    @Unique
    @Nullable
    private Component chattweaks$stamp;

    @Unique
    private long chattweaks$time;

    @Unique
    private int chattweaks$count;

    @Unique
    @Nullable
    private String chattweaks$json;

    @Override
    @Nullable
    public Component chattweaks$getStamp() {
        return chattweaks$stamp;
    }

    @Override
    public void chattweaks$setStamp(Component stamp) {
        this.chattweaks$stamp = stamp;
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
