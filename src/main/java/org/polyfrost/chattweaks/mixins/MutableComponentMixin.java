package org.polyfrost.chattweaks.mixins;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;
import org.polyfrost.chattweaks.util.MessageMeta;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MutableComponent.class)
public class MutableComponentMixin implements MessageMeta {

    @Unique
    private int chattweaks$stampWidth;

    @Unique
    @Nullable
    private Component chattweaks$source;

    @Override
    public int chattweaks$getStampWidth() {
        return chattweaks$stampWidth;
    }

    @Override
    public void chattweaks$setStampWidth(int width) {
        this.chattweaks$stampWidth = width;
    }

    @Override
    public @Nullable Component chattweaks$getSource() {
        return chattweaks$source;
    }

    @Override
    public void chattweaks$setSource(@Nullable Component source) {
        this.chattweaks$source = source;
    }
}
