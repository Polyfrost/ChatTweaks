package org.polyfrost.chattweaks.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.components.ChatComponent;
import org.polyfrost.chattweaks.ChatTweaks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if > 1.8.9 {
import org.spongepowered.asm.mixin.injection.ModifyArg;
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
*///?}

import java.util.List;

@Mixin(value = ChatComponent.class, priority = 900)
public abstract class ChatRescaleMixin {

    @Unique
    private int chattweaks$wrapCount;

    @Unique
    private boolean chattweaks$partlyWrapped;

    @Shadow
    @Final
    private List<?> trimmedMessages;

    @Shadow
    protected abstract void refreshTrimmedMessages();

    @Shadow
    public abstract boolean isChatFocused();

    @Shadow
    public abstract int getLinesPerPage();

    //~ if =1.8.9 'rescaleChat' -> 'refreshTrimmedMessages'
    @WrapMethod(method = "rescaleChat")
    private void chattweaks$wrapNewestMessages(Operation<Void> original) {
        if (!ChatTweaks.config.modEnabled || chattweaks$wrapCount > 0 || this.isChatFocused()) {
            original.call();
            return;
        }
        int page = this.getLinesPerPage();
        int count = page + 1;
        do {
            chattweaks$partlyWrapped = false;
            chattweaks$wrapCount = count;
            original.call();
            count *= 2;
        } while (chattweaks$partlyWrapped && this.trimmedMessages.size() <= page);
    }

    //? if > 1.8.9 {
    @ModifyArg(method = "refreshTrimmedMessages", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Lists;reverse(Ljava/util/List;)Ljava/util/List;", remap = false))
    private List<?> chattweaks$limitMessages(List<?> messages) {
        return messages.subList(0, chattweaks$limitMessageCount(messages.size()));
    }

    @Unique
    //?} else {
    /*@WrapWithCondition(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;removeMessage(I)V"))
    private boolean chattweaks$keepWrappedMessage(ChatComponent instance, int id, @Local(argsOnly = true) boolean refreshing) {
        return !refreshing;
    }

    @ModifyExpressionValue(method = "refreshTrimmedMessages", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", remap = false))
    *///?}
    private int chattweaks$limitMessageCount(int size) {
        int count = chattweaks$wrapCount;
        chattweaks$wrapCount = 0;
        chattweaks$partlyWrapped = count > 0 && count < size;
        return chattweaks$partlyWrapped ? count : size;
    }

    //? if >=26.1 {
    //~ if >=26.4 'Font;IIIL' -> 'Font;IL'
    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;ILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("HEAD"))
    //?} elif >=1.21.11 {
    /*@Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("HEAD"))
    *///?} else {
    /*@Inject(method = "render", at = @At("HEAD"))
    *///?}
    private void chattweaks$wrapRestForRender(CallbackInfo ci) {
        if (this.isChatFocused() || this.trimmedMessages.size() < this.getLinesPerPage()) {
            chattweaks$wrapRest();
        }
    }

    @Inject(method = "scrollChat", at = @At("HEAD"))
    private void chattweaks$wrapRestForScroll(CallbackInfo ci) {
        chattweaks$wrapRest();
    }

    @Unique
    private void chattweaks$wrapRest() {
        if (chattweaks$partlyWrapped) {
            chattweaks$wrapCount = Integer.MAX_VALUE;
            this.refreshTrimmedMessages();
        }
    }
}
