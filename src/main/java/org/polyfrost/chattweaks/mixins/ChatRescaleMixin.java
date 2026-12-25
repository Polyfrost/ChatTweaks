package org.polyfrost.chattweaks.mixins;

import net.minecraft.client.gui.components.ChatComponent;
import org.jspecify.annotations.Nullable;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.features.MessageDecorator;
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
//?} elif >=1.21.11 {
/*import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
*///?} elif > 1.8.9 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.ChatVisiblity;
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
    private List<Object> trimmedMessages;

    //? if = 1.8.9 {
    /*@Shadow
    @Final
    private Minecraft minecraft;
    *///?}

    @Shadow
    //~ if =1.8.9 'refreshTrimmedMessages' -> 'rescaleChat'
    protected abstract void refreshTrimmedMessages();

    @Shadow
    public abstract void resetChatScroll();

    @Shadow
    public abstract int getLinesPerPage();

    //? if > 1.8.9 && <26.1 {
    /*@Shadow
    protected abstract boolean isChatHidden();
    *///?}

    @Shadow
    private int chatScrollbarPos;

    @Shadow
    //~ if =1.8.9 'newMessageSinceScroll' -> 'hasNewMessagesSinceScroll'
    private boolean newMessageSinceScroll;

    @Unique
    private static final int chattweaks$BATCH = 100;

    @Unique
    private static final int chattweaks$BATCHES_PER_FRAME = 10;

    @Unique
    private static final int chattweaks$LINES_AHEAD = 100;

    @Unique
    private boolean chattweaks$partlyWrapped;

    // null to start over from the newest message
    @Unique
    @Nullable
    private Object chattweaks$oldestWrapped;

    @Unique
    private boolean chattweaks$wrapping;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void chattweaks$useRingLists(CallbackInfo ci) {
        if (this.allMessages instanceof ArrayList && this.allMessages.isEmpty()) {
            this.allMessages = new RingList<>();
        }
        if (this.trimmedMessages instanceof ArrayList && this.trimmedMessages.isEmpty()) {
            this.trimmedMessages = new RingList<>();
        }
    }

    // cancels before other mods' hooks: those that already ran at HEAD, such as Chatting's, would never reach RETURN
    //~ if =1.8.9 'refreshTrimmedMessages' -> 'rescaleChat'
    @Inject(method = "refreshTrimmedMessages", at = @At("HEAD"), cancellable = true)
    private void chattweaks$deferRefresh(CallbackInfo ci) {
        if (chattweaks$wrapping) {
            return;
        }
        if (!ChatTweaks.config.modEnabled) {
            chattweaks$partlyWrapped = false;
            return;
        }
        this.resetChatScroll();
        chattweaks$partlyWrapped = true;
        chattweaks$oldestWrapped = null;
        ci.cancel();
    }

    //? if = 1.8.9 {
    /*@WrapWithCondition(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/ChatComponent;removeMessage(I)V"))
    private boolean chattweaks$keepWrappedMessage(ChatComponent instance, int id, Component message, int messageId, int ticks, boolean refreshing) {
        return !refreshing;
    }
    *///?}

    //? if >=26.1 {
    //~ if >=26.4 'Font;IIIL' -> 'Font;IL'
    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;ILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V", at = @At("HEAD"))
    //~ if >=26.4 'ticks, int mouseX, int mouseY, ChatComponent' -> 'ticks, ChatComponent'
    private void chattweaks$prepareForRender(GuiGraphicsExtractor graphics, Font font, int ticks, ChatComponent.DisplayMode mode, boolean changeCursor, CallbackInfo ci) {
        if (!chattweaks$partlyWrapped) {
            return;
        }
        chattweaks$wrapVisible();
    }
    //?} elif >=1.21.11 {
    /*@Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;IIIZZ)V", at = @At("HEAD"))
    private void chattweaks$prepareForRender(GuiGraphics graphics, Font font, int ticks, int mouseX, int mouseY, boolean focused, boolean changeCursor, CallbackInfo ci) {
        if (!chattweaks$partlyWrapped || this.isChatHidden()) {
            return;
        }
        chattweaks$wrapVisible();
    }
    *///?} elif > 1.8.9 {
    /*@Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIIZ)V", at = @At("HEAD"))
    private void chattweaks$prepareForRender(GuiGraphics graphics, int ticks, int mouseX, int mouseY, boolean focused, CallbackInfo ci) {
        if (!chattweaks$partlyWrapped || this.isChatHidden()) {
            return;
        }
        chattweaks$wrapVisible();
    }
    *///?} else {
    /*@Inject(method = "render", at = @At("HEAD"))
    private void chattweaks$prepareForRender(int ticks, CallbackInfo ci) {
        if (!chattweaks$partlyWrapped || this.minecraft.options.chatVisibility == ChatVisiblity.HIDDEN) {
            return;
        }
        chattweaks$wrapVisible();
    }
    *///?}

    // GuiMessage is a record, so only identity tells apart two equal messages
    @SuppressWarnings("ReferenceEquality")
    @Unique
    private void chattweaks$wrapVisible() {
        List<?> history = this.allMessages;
        int scroll = this.chatScrollbarPos;
        int page = this.getLinesPerPage();
        int limit = ChatTweaks.config.increaseChatHistoryLimit;
        //~ if =1.8.9 'newMessageSinceScroll' -> 'hasNewMessagesSinceScroll'
        boolean newMessages = this.newMessageSinceScroll;
        // vanilla scrolls for every line it adds while scrolled up
        this.chatScrollbarPos = 0;
        chattweaks$wrapping = true;
        try {
            for (int i = 0; i < chattweaks$BATCHES_PER_FRAME && chattweaks$partlyWrapped; i++) {
                if (chattweaks$oldestWrapped != null && this.trimmedMessages.size() >= scroll + page + chattweaks$LINES_AHEAD) {
                    break;
                }
                int from = history.size();
                while (from > 0 && history.get(from - 1) != chattweaks$oldestWrapped) {
                    from--;
                }
                int to = MessageDecorator.endOfStamp(history, Math.min(from + chattweaks$BATCH, history.size()));
                List<Object> lines = from == 0 ? new RingList<>() : this.trimmedMessages;
                // vanilla only adds lines below the ones it has, so older messages are wrapped on their own and then moved above
                this.allMessages = history.subList(from, to);
                this.trimmedMessages = new RingList<>();
                String newestStamp = MessageDecorator.getLastStamp();
                //~ if =1.8.9 'refreshTrimmedMessages' -> 'rescaleChat'
                this.refreshTrimmedMessages();
                if (from > 0 && !newestStamp.isEmpty()) {
                    MessageDecorator.setLastStamp(newestStamp);
                }
                lines.addAll(this.trimmedMessages);
                this.trimmedMessages = lines;
                chattweaks$oldestWrapped = to == 0 ? null : history.get(to - 1);
                chattweaks$partlyWrapped = to < history.size() && lines.size() < limit;
                if (lines.size() > limit) {
                    lines.subList(limit, lines.size()).clear();
                }
            }
        } finally {
            chattweaks$wrapping = false;
            this.allMessages = history;
            this.chatScrollbarPos = Math.clamp(this.trimmedMessages.size() - page, 0, scroll);
            //~ if =1.8.9 'newMessageSinceScroll' -> 'hasNewMessagesSinceScroll'
            this.newMessageSinceScroll = newMessages;
        }
    }
}
