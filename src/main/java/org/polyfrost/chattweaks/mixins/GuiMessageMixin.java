package org.polyfrost.chattweaks.mixins;

//? if < 26.1 {
/*import net.minecraft.client.GuiMessage;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.polyfrost.chattweaks.util.ChatLineParent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

//~ if > 1.8.9 'GuiMessage.class' -> 'GuiMessage.Line.class'
@Mixin(GuiMessage.class)
public class GuiMessageMixin implements ChatLineParent {
    @Unique
    @Nullable
    private Component chattweaks$parent;

    @Override
    @Nullable
    public Component chattweaks$getParent() {
        return chattweaks$parent;
    }

    @Override
    public void chattweaks$setParent(Component parent) {
        this.chattweaks$parent = parent;
    }
}
*///?}
