package org.polyfrost.chattweaks.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.components.ChatComponent;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.RingList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.1 {
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//?} elif >=1.21.11 {
/*import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?} elif > 1.8.9 {
/*import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?} else {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
*///?}

import java.util.ArrayList;
import java.util.List;

@Mixin(value = ChatComponent.class, priority = 900)
public abstract class ChatRescaleMixin {

    @Shadow
    @Final
    @Mutable
    private List<?> allMessages;

    @Shadow
    @Final
    @Mutable
    private List<?> trimmedMessages;

    //? if = 1.8.9 {
    /*@Shadow
    @Final
    private Minecraft minecraft;
    *///?}

    @Shadow
    protected abstract void refreshTrimmedMessages();

    @Shadow
    public abstract void resetChatScroll();

    @Shadow
    public abstract boolean isChatFocused();

    @Shadow
    public abstract int getLinesPerPage();

    //? if > 1.8.9 && <26.1 {
    /*@Shadow
    protected abstract boolean isChatHidden();
    *///?}

    @Unique
    private boolean chattweaks$dirty;

    @Unique
    private boolean chattweaks$partlyWrapped;

    @Unique
    private boolean chattweaks$internalRefresh;

    @Unique
    private int chattweaks$wrapLimit;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void chattweaks$useRingLists(CallbackInfo ci) {
        if (this.allMessages instanceof ArrayList && this.allMessages.isEmpty()) {
            this.allMessages = new RingList<>();
        }
        if (this.trimmedMessages instanceof ArrayList && this.trimmedMessages.isEmpty()) {
            this.trimmedMessages = new RingList<>();
        }
    }

    //? if > 1.8.9 {
    @Inject(method = "clearMessages", at = @At("HEAD"))
    //?} else {
    /*@Inject(method = "clear", at = @At("HEAD"))
    *///?}
    private void chattweaks$resetOnClear(CallbackInfo ci) {
        chattweaks$dirty = false;
        chattweaks$partlyWrapped = false;
    }

    //~ if =1.8.9 'rescaleChat' -> 'refreshTrimmedMessages'
    @WrapMethod(method = "rescaleChat")
    private void chattweaks$deferUnfocusedRescale(Operation<Void> original) {
        if (chattweaks$internalRefresh || ChatTweaks.config == null || !ChatTweaks.config.modEnabled || this.isChatFocused()) {
            original.call();
            return;
        }
        this.resetChatScroll();
        chattweaks$dirty = true;
    }

    //? if > 1.8.9 {
    @ModifyArg(method = "refreshTrimmedMessages", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Lists;reverse(Ljava/util/List;)Ljava/util/List;", remap = false))
    private List<?> chattweaks$limitMessages(List<?> messages) {
        int limit = chattweaks$consumeWrapLimit(messages.size());
        return limit < messages.size() ? messages.subList(0, limit) : messages;
    }

    @Unique
    //?} else {
    /*@WrapWithCondition(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;removeMessage(I)V"))
    private boolean chattweaks$keepWrappedMessage(ChatComponent instance, int id, @Local(argsOnly = true) boolean refreshing) {
        return !refreshing;
    }

    @ModifyExpressionValue(method = "refreshTrimmedMessages", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", remap = false))
    *///?}
    private int chattweaks$consumeWrapLimit(int size) {
        int limit = chattweaks$wrapLimit;
        chattweaks$wrapLimit = 0;
        chattweaks$dirty = false;
        chattweaks$partlyWrapped = limit > 0 && limit < size;
        return chattweaks$partlyWrapped ? limit : size;
    }

    //? if >=26.1 {
    //~ if >=26.4 'Font;IIIL' -> 'Font;IL'
    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;ILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("HEAD"))
    //~ if >=26.4 'ticks, int mouseX, int mouseY, ChatComponent' -> 'ticks, ChatComponent'
    private void chattweaks$prepareForRender(GuiGraphicsExtractor graphics, Font font, int ticks, ChatComponent.DisplayMode mode, boolean changeCursor, CallbackInfo ci) {
        if (!chattweaks$dirty && !chattweaks$partlyWrapped) {
            return;
        }
        chattweaks$syncBeforeRender(mode != ChatComponent.DisplayMode.BACKGROUND || this.isChatFocused());
    }
    //?} elif >=1.21.11 {
    /*@Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("HEAD"))
    private void chattweaks$prepareForRender(GuiGraphics graphics, Font font, int ticks, int mouseX, int mouseY, boolean focused, boolean changeCursor, CallbackInfo ci) {
        if ((!chattweaks$dirty && !chattweaks$partlyWrapped) || this.isChatHidden()) {
            return;
        }
        chattweaks$syncBeforeRender(focused || this.isChatFocused());
    }
    *///?} elif > 1.8.9 {
    /*@Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V", at = @At("HEAD"))
    private void chattweaks$prepareForRender(GuiGraphics graphics, int ticks, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        if ((!chattweaks$dirty && !chattweaks$partlyWrapped) || this.isChatHidden()) {
            return;
        }
        chattweaks$syncBeforeRender(focused || this.isChatFocused());
    }
    *///?} else {
    /*@Inject(method = "render", at = @At("HEAD"))
    private void chattweaks$prepareForRender(int ticks, CallbackInfo ci) {
        if ((!chattweaks$dirty && !chattweaks$partlyWrapped) || this.minecraft.options.chatVisibility == Player.ChatVisibility.HIDDEN) {
            return;
        }
        chattweaks$syncBeforeRender(this.isChatFocused());
    }
    *///?}

    @Inject(method = "scrollChat", at = @At("HEAD"))
    private void chattweaks$flushForScroll(CallbackInfo ci) {
        if (chattweaks$dirty || chattweaks$partlyWrapped) {
            chattweaks$rewrap(0);
        }
    }

    @Unique
    private void chattweaks$syncBeforeRender(boolean focused) {
        if (ChatTweaks.config == null || !ChatTweaks.config.modEnabled || focused) {
            chattweaks$rewrap(0);
            return;
        }
        int page = this.getLinesPerPage();
        if (chattweaks$dirty) {
            chattweaks$rewrap(page + 1);
        }
        if (chattweaks$partlyWrapped && this.trimmedMessages.size() < page) {
            chattweaks$rewrap(0);
        }
    }

    @Unique
    private void chattweaks$rewrap(int limit) {
        chattweaks$wrapLimit = limit;
        chattweaks$internalRefresh = true;
        try {
            this.refreshTrimmedMessages();
        } finally {
            chattweaks$internalRefresh = false;
        }
    }
}
