package org.polyfrost.chattweaks.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
//? if > 1.8.9 {
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.TextColor;
//?} else {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.text.LiteralText;
import org.polyfrost.chattweaks.util.ChatLineParent;
import org.spongepowered.asm.mixin.injection.ModifyArg;
*///?}
import org.jetbrains.annotations.Nullable;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.features.ChatMentions;
import org.polyfrost.chattweaks.features.CompactChat;
import org.polyfrost.chattweaks.util.ChatCompat;
import org.polyfrost.chattweaks.util.ChatUtils;
import org.polyfrost.chattweaks.util.Spacing;
import org.polyfrost.chattweaks.util.TimestampWidths;
import org.spongepowered.asm.mixin.*;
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
public abstract class ChatComponentMixin {

    @Unique
    private static String chattweaks$lastStamp = "";
    @Unique
    private static int chattweaks$stampWidth = 0;

    @Unique
    private static String chattweaks$widthStamp = null;
    @Unique
    private static int chattweaks$widthValue = 0;

    @Unique
    private static int chattweaks$styleRgb = -1;
    @Unique
    private static Style chattweaks$style = null;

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

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V", at = @At("HEAD"), cancellable = true)
    private void chattweaks$onAddMessage(Component component, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag, CallbackInfo ci) {
        if (source != GuiMessageSource.SYSTEM_CLIENT) {
            ChatMentions.MessageSource msgSource = source == GuiMessageSource.PLAYER
                    ? ChatMentions.MessageSource.PLAYER
                    : ChatMentions.MessageSource.SERVER_SYSTEM;
            ChatMentions.onMessage(component, msgSource);
        }
        chattweaks$dropBlank(component, ci);
    }

    @ModifyVariable(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V", at = @At("HEAD"), argsOnly = true)
    private Component chattweaks$decorateMessage(Component component) {
        return chattweaks$decorate(component);
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V", at = @At("RETURN"))
    private void chattweaks$afterAddMessage(Component component, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag, CallbackInfo ci) {
        CompactChat.settle(this.allMessages);
    }

    //?} elif > 1.8.9 {
    /*@Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("HEAD"), cancellable = true)
    private void chattweaks$onAddMessage(Component component, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
        ChatMentions.MessageSource msgSource = signature != null
                ? ChatMentions.MessageSource.PLAYER
                : ChatMentions.MessageSource.UNKNOWN;
        ChatMentions.onMessage(component, msgSource);
        chattweaks$dropBlank(component, ci);
    }

    @ModifyVariable(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Component chattweaks$decorateMessage(Component component) {
        return chattweaks$decorate(component);
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/GuiMessageTag;)V", at = @At("RETURN"))
    private void chattweaks$afterAddMessage(Component component, MessageSignature signature, GuiMessageTag tag, CallbackInfo ci) {
        CompactChat.settle(this.allMessages);
    }
    *///?} else {
    /*@Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;I)V", at = @At("HEAD"), cancellable = true)
    private void chattweaks$onAddMessage(Component component, int id, CallbackInfo ci) {
        if (id == 0) {
            ChatMentions.onMessage(component, ChatMentions.MessageSource.UNKNOWN);
        }
        chattweaks$dropBlank(component, ci);
    }

    @ModifyVariable(method = "addMessage(Lnet/minecraft/network/chat/Component;I)V", at = @At("HEAD"), argsOnly = true)
    private Component chattweaks$decorateMessage(Component component) {
        return chattweaks$decorate(component);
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

    @Unique
    private void chattweaks$untrim(GuiMessage message, int index) {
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
    private void chattweaks$dropBlank(Component component, CallbackInfo ci) {
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.removeBlankMessages) {
            return;
        }
        if (ChatUtils.isBlank(component.getString())) {
            ci.cancel();
        }
    }

    @Unique
    private Component chattweaks$decorate(Component component) {
        if (!ChatTweaks.config.modEnabled) {
            return component;
        }
        chattweaks$stampWidth = 0;
        String raw = component.getString();
        String key = chattweaks$compactKey(component, raw);
        Component result = chattweaks$applyTimestamp(component, raw);
        result = chattweaks$applyCompact(result, key);
        TimestampWidths.put(result, chattweaks$stampWidth);
        return result;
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

    @Unique
    private Component chattweaks$applyTimestamp(Component component, String raw) {
        if (!ChatTweaks.config.timestamps) {
            return component;
        }
        if (ChatUtils.isBlank(raw)) {
            return component;
        }
        String time = ChatUtils.getCurrentTime();

        if (ChatTweaks.config.timestampsStyle == 0) {
            String stamp = ChatUtils.formatTimestamp(time) + " ";
            if (ChatTweaks.config.onlyNewTimestamps) {
                if (stamp.equals(chattweaks$lastStamp)) {
                    chattweaks$stampWidth = chattweaks$measure(stamp);
                    //~ if =1.8.9 'Component.empty()' -> 'new LiteralText("")'
                    return Component.empty()
                            .append(Spacing.of(chattweaks$stampWidth))
                            .append(component);
                }
                chattweaks$lastStamp = stamp;
            }
            chattweaks$stampWidth = chattweaks$measure(stamp);
            //? if > 1.8.9 {
            return Component.empty()
                    .append(Component.literal(stamp).withStyle(chattweaks$timestampStyle()))
                    .append(component);
            //?} else {
            /*return new LiteralText("")
                    .append(new LiteralText(stamp).setStyle(chattweaks$timestampStyle()))
                    .append(component);
            *///?}
        }

        //? if > 1.8.9 {
        MutableComponent copy = component.copy();
        Style style = copy.getStyle();
        MutableComponent hoverText = Component.literal("Sent at " + time).withStyle(chattweaks$timestampStyle());
        Component existing = ChatCompat.showTextValue(style.getHoverEvent());
        if (existing != null) {
            hoverText = existing.copy().append("\n").append(hoverText);
        }
        return copy.setStyle(style.withHoverEvent(ChatCompat.showText(hoverText)));
        //?} else {
        /*Component copy = component.copy();
        Component hoverText = new LiteralText("Sent at " + time).setStyle(chattweaks$timestampStyle());
        Component existing = ChatCompat.showTextValue(copy.getStyle().getHoverEvent());
        if (existing != null) {
            hoverText = existing.copy().append("\n").append(hoverText);
        }
        copy.getStyle().setHoverEvent(ChatCompat.showText(hoverText));
        return copy;
        *///?}
    }

    @Unique
    private static int chattweaks$measure(String stamp) {
        if (!stamp.equals(chattweaks$widthStamp)) {
            chattweaks$widthStamp = stamp;
            chattweaks$widthValue = Minecraft.getInstance().font.width(stamp);
        }
        return chattweaks$widthValue;
    }

    @Unique
    private static Style chattweaks$timestampStyle() {
        int rgb = ChatTweaks.config.timestampsColor.getRGB() & 0xFFFFFF;
        //? if > 1.8.9 {
        if (rgb != chattweaks$styleRgb || chattweaks$style == null) {
            chattweaks$styleRgb = rgb;
            chattweaks$style = Style.EMPTY.withColor(TextColor.fromRgb(rgb));
        }
        return chattweaks$style;
        //?} else {
        /*return new Style().setColor(ChatUtils.nearestFormatting(rgb));
        *///?}
    }

    @Unique
    private Component chattweaks$applyCompact(Component component, @Nullable String key) {
        if (key == null) {
            CompactChat.expect(null, null, 1);
            return component;
        }

        long now = System.currentTimeMillis();
        long window = ChatTweaks.config.compactChatTime * 1000L;
        GuiMessage found = CompactChat.touch(key, now, window);
        CompactChat.expect(key, component, 1);

        if (found == null) {
            return component;
        }
        if (ChatTweaks.config.consecutiveCompactChat && (allMessages.isEmpty() || allMessages.getFirst() != found)) {
            return component;
        }
        int dropped = CompactChat.drop(allMessages, found);
        if (dropped < 0) {
            return component;
        }

        int count = CompactChat.count(key) + 1;
        chattweaks$untrim(found, dropped);

        int rgb = ChatTweaks.config.compactChatColor.getRGB() & 0xFFFFFF;
        //? if > 1.8.9 {
        Component stacked = component.copy().append(Component.literal(ChatUtils.formatCount(count))
                .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb))));
        //?} else {
        /*Component stacked = component.copy().append(new LiteralText(ChatUtils.formatCount(count))
                .setStyle(new Style().setColor(ChatUtils.nearestFormatting(rgb))));
        *///?}
        CompactChat.expect(key, stacked, count);
        return stacked;
    }
}
