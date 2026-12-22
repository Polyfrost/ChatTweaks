package org.polyfrost.chattweaks.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
//? if > 1.8.9 {
import net.minecraft.network.chat.MessageSignature;
//?} else {
/*import com.llamalad7.mixinextras.sugar.Local;
import org.polyfrost.chattweaks.util.ChatLineParent;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}
import org.jspecify.annotations.Nullable;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.features.CompactChat;
import org.polyfrost.chattweaks.features.MentionPing;
import org.polyfrost.chattweaks.features.MessageDecorator;
import org.polyfrost.chattweaks.util.ChatUtils;
import org.polyfrost.chattweaks.util.MessageMeta;
import org.polyfrost.chattweaks.util.MessageRecorder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
//?} elif > 1.8.9 {
/*import net.minecraft.client.GuiMessage;
import net.minecraft.client.GuiMessageTag;
*///?} else {
/*import net.minecraft.client.GuiMessage;
*///?}

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin implements MessageRecorder {

    @Shadow
    @Final
    private List<GuiMessage> allMessages;

    @Shadow
    @Final
    //~ if =1.8.9 'GuiMessage.Line' -> 'GuiMessage'
    private List<GuiMessage.Line> trimmedMessages;

    @Shadow
    private int chatScrollbarPos;

    //? if >=26.1 {

    @WrapMethod(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V")
    private void chattweaks$onAddMessage(Component component, @Nullable MessageSignature signature, GuiMessageSource source, @Nullable GuiMessageTag tag, Operation<Void> original) {
        if (source != GuiMessageSource.SYSTEM_CLIENT) {
            MentionPing.onMessage(component);
        }
        if (!chattweaks$dropsBlank(component)) {
            original.call(component, signature, source, tag);
        }
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V", at = @At("RETURN"))
    private void chattweaks$afterAddMessage(Component component, @Nullable MessageSignature signature, GuiMessageSource source, @Nullable GuiMessageTag tag, CallbackInfo ci) {
        CompactChat.settle(this.allMessages);
    }

    //?} elif > 1.8.9 {
    /*@WrapMethod(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V")
    private void chattweaks$onAddMessage(Component component, @Nullable MessageSignature signature, @Nullable GuiMessageTag tag, Operation<Void> original) {
        MentionPing.onMessage(component);
        if (!chattweaks$dropsBlank(component)) {
            original.call(component, signature, tag);
        }
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("RETURN"))
    private void chattweaks$afterAddMessage(Component component, @Nullable MessageSignature signature, @Nullable GuiMessageTag tag, CallbackInfo ci) {
        CompactChat.settle(this.allMessages);
    }
    *///?} else {
    /*@WrapMethod(method = "addMessage(Lnet/minecraft/network/chat/Component;I)V")
    private void chattweaks$onAddMessage(Component component, int id, Operation<Void> original) {
        // a non-zero id replaces an earlier line instead of adding a new message
        if (id == 0) {
            MentionPing.onMessage(component);
        }
        if (!chattweaks$dropsBlank(component)) {
            original.call(component, id);
        }
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;I)V", at = @At("RETURN"))
    private void chattweaks$afterAddMessage(Component component, int id, CallbackInfo ci) {
        CompactChat.settle(this.allMessages);
    }

    @ModifyArg(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "INVOKE", target = "Ljava/util/List;add(ILjava/lang/Object;)V", ordinal = 0, remap = false), index = 1)
    private Object chattweaks$rememberParent(Object line, @Local(argsOnly = true) Component message) {
        ((ChatLineParent) line).chattweaks$setParent(message);
        return line;
    }
    *///?}

    //? if > 1.8.9 {
    @ModifyExpressionValue(method = {"addMessageToDisplayQueue", "addMessageToQueue"}, at = @At(value = "CONSTANT", args = "intValue=100"), require = 2, allow = 2)
    //?} else
    //@ModifyExpressionValue(method = "addMessage(Lnet/minecraft/network/chat/Component;IIZ)V", at = @At(value = "CONSTANT", args = "intValue=100"), require = 2, allow = 2)
    private int chattweaks$increaseChatHistoryLimit(int original) {
        return ChatTweaks.config.modEnabled ? ChatTweaks.config.increaseChatHistoryLimit : original;
    }

    // GuiMessage and its lines are records, so only identity tells apart two equal messages
    @SuppressWarnings("ReferenceEquality")
    @Unique
    //? if >=26.1 || =1.8.9 {
    private void chattweaks$untrim(GuiMessage message) {
    //?} else
    //private void chattweaks$untrim(int index) {
        if (trimmedMessages.isEmpty()) {
            return;
        }

        int from = -1;
        int to = -1;

        //? if >=26.1 || =1.8.9 {
        for (int i = 0; i < trimmedMessages.size(); i++) {
            //~ if =1.8.9 'trimmedMessages.get(i).parent() == message' -> '((ChatLineParent) trimmedMessages.get(i)).chattweaks$getParent() == message.content()'
            if (trimmedMessages.get(i).parent() == message) {
                if (from < 0) {
                    from = i;
                }
                to = i + 1;
            } else if (from >= 0) {
                break;
            }
        }
        //?} else {
        /*int run = -1;
        for (int i = 0; i < trimmedMessages.size(); i++) {
            if (!trimmedMessages.get(i).endOfEntry()) {
                continue;
            }
            run++;
            if (run == index) {
                from = i;
            } else if (run == index + 1) {
                to = i;
                break;
            }
        }
        if (from >= 0 && to < 0) {
            to = trimmedMessages.size();
        }
        *///?}

        if (from < 0) {
            return;
        }

        trimmedMessages.subList(from, to).clear();

        if (chatScrollbarPos > 0) {
            chatScrollbarPos -= Math.clamp(chatScrollbarPos - from, 0, to - from);
        }
    }

    @Unique
    private static boolean chattweaks$dropsBlank(Component component) {
        return ChatTweaks.config.modEnabled && ChatTweaks.config.removeBlankMessages && ChatUtils.isBlank(component.getString());
    }

    //~ if =1.8.9 'refreshTrimmedMessages' -> 'rescaleChat'
    @Inject(method = "refreshTrimmedMessages", at = @At("HEAD"))
    private void chattweaks$restartTimestamps(CallbackInfo ci) {
        MessageDecorator.restart();
    }

    @Override
    public Component chattweaks$record(Component component) {
        if (!ChatTweaks.config.modEnabled) {
            return component;
        }
        String raw = component.getString();
        if (ChatUtils.isBlank(raw)) {
            CompactChat.expect(null, null);
            return component;
        }
        // another mod can send the same instance twice and each message needs its own time and count
        Component message = component instanceof MessageMeta meta && meta.chattweaks$getTime() != 0L ? component.copy() : component;
        if (message instanceof MessageMeta meta) {
            meta.chattweaks$setTime(System.currentTimeMillis() / 1000L);
            meta.chattweaks$setCount(chattweaks$stack(message, chattweaks$compactKey(message, raw)));
        }
        return message;
    }

    @Unique
    @Nullable
    private static String chattweaks$compactKey(Component component, String raw) {
        if (!ChatTweaks.config.compactChat) {
            return null;
        }
        if (ChatTweaks.config.dontCompactScreenshots && ChatUtils.isScreenshot(component, raw)) {
            return null;
        }
        String key = ChatUtils.compactKey(component, raw);
        if (key.isEmpty() || ChatUtils.isDivider(raw)) {
            return null;
        }
        return key;
    }

    // GuiMessage is a record, so only identity tells apart two equal messages
    @SuppressWarnings("ReferenceEquality")
    @Unique
    private int chattweaks$stack(Component component, @Nullable String key) {
        CompactChat.expect(key, component);
        if (key == null) {
            return 1;
        }

        GuiMessage found = CompactChat.touch(key, System.currentTimeMillis(), ChatTweaks.config.compactChatTime * 1000L);
        if (found == null) {
            return 1;
        }
        if (ChatTweaks.config.consecutiveCompactChat && (allMessages.isEmpty() || allMessages.getFirst() != found)) {
            return 1;
        }
        int dropped = CompactChat.drop(allMessages, found);
        if (dropped < 0) {
            return 1;
        }
        //~ if >1.8.9 && <26.1 'untrim(found)' -> 'untrim(dropped)'
        chattweaks$untrim(found);
        return found.content() instanceof MessageMeta meta ? Math.max(1, meta.chattweaks$getCount()) + 1 : 2;
    }
}
