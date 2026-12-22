package org.polyfrost.chattweaks.mixins;

//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage;
//?} elif > 1.8.9 {
/*import net.minecraft.client.GuiMessage;
*///?}
//? if <1.21.11 {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.components.ChatComponent;
*///?}
import net.minecraft.network.chat.Component;
//? if > 1.8.9
import net.minecraft.network.chat.FormattedText;
import org.polyfrost.chattweaks.features.MessageDecorator;
import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.11 {
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//?}
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// applied late so text restyled by other mods still gets its timestamp
//~ if <1.21.11 'GuiMessage.class' -> 'ChatComponent.class'
@Mixin(value = GuiMessage.class, priority = 1500)
public abstract class MessageLinesMixin {
    //? if >=1.21.11 {
    @Shadow
    @Final
    private Component content;

    @ModifyArg(method = "splitLines", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapComponents(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/client/gui/Font;)Ljava/util/List;"), index = 0)
    private FormattedText chattweaks$decorate(FormattedText text) {
        return text instanceof Component component ? MessageDecorator.decorate(component, this.content) : text;
    }
    //?} elif > 1.8.9 {
    /*@ModifyArg(method = "addMessageToDisplayQueue", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapComponents(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/client/gui/Font;)Ljava/util/List;"), index = 0)
    private FormattedText chattweaks$decorate(FormattedText text, @Local(argsOnly = true) GuiMessage message) {
        return text instanceof Component component ? MessageDecorator.decorate(component, message.content()) : text;
    }
    *///?} else {
    /*@ModifyArg(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapText(Lnet/minecraft/network/chat/Component;ILnet/minecraft/client/gui/Font;ZZ)Ljava/util/List;"), index = 0)
    private Component chattweaks$decorate(Component text, @Local(argsOnly = true) Component message) {
        return MessageDecorator.decorate(text, message);
    }
    *///?}
}
