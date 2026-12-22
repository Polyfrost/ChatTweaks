package org.polyfrost.chattweaks.features;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
//? if > 1.8.9 {
import net.minecraft.network.chat.TextColor;
//?} else
//import net.minecraft.text.LiteralText;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.ChatCompat;
import org.polyfrost.chattweaks.util.ChatUtils;
import org.polyfrost.chattweaks.util.MessageMeta;
import org.polyfrost.chattweaks.util.Spacing;

import java.awt.Color;

public final class MessageDecorator {
    private static String lastStamp = "";

    private static String widthStamp;
    private static int widthValue;

    private MessageDecorator() {
    }

    public static void restart() {
        lastStamp = "";
    }

    public static Component decorate(Component text, Component message) {
        if (!ChatTweaks.config.modEnabled || !(message instanceof MessageMeta meta) || meta.chattweaks$getTime() == 0L) {
            return text;
        }
        Component result = text;
        int stampWidth = 0;
        if (ChatTweaks.config.timestamps) {
            String time = ChatUtils.formatTime(meta.chattweaks$getTime());
            if (ChatTweaks.config.timestampsStyle == 0) {
                String stamp = ChatUtils.formatTimestamp(time) + " ";
                if (!stamp.equals(widthStamp)) {
                    widthStamp = stamp;
                    widthValue = Minecraft.getInstance().font.width(stamp);
                }
                stampWidth = widthValue;
                boolean repeated = ChatTweaks.config.onlyNewTimestamps && stamp.equals(lastStamp);
                lastStamp = stamp;
                //~ if =1.8.9 'Component.empty()' -> 'new LiteralText("")'
                result = Component.empty()
                        .append(repeated ? Spacing.of(stampWidth) : colored(stamp, ChatTweaks.config.timestampsColor))
                        .append(text);
            } else {
                Component hoverText = colored("Sent at " + time, ChatTweaks.config.timestampsColor);
                Component existing = ChatCompat.showTextValue(text.getStyle().getHoverEvent());
                if (existing != null) {
                    hoverText = existing.copy().append("\n").append(hoverText);
                }
                //? if > 1.8.9 {
                result = text.copy().withStyle(Style.EMPTY.withHoverEvent(ChatCompat.showText(hoverText)));
                //?} else {
                /*result = text.copy();
                result.getStyle().setHoverEvent(ChatCompat.showText(hoverText));
                *///?}
            }
        }
        if (meta.chattweaks$getCount() > 1) {
            result = result.copy().append(colored(ChatUtils.formatCount(meta.chattweaks$getCount()), ChatTweaks.config.compactChatColor));
        }
        if (stampWidth > 0 && result instanceof MessageMeta display) {
            display.chattweaks$setStampWidth(stampWidth);
        }
        return result;
    }

    private static Component colored(String text, Color color) {
        int rgb = color.getRGB() & 0xFFFFFF;
        //? if > 1.8.9 {
        return Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
        //?} else
        //return new LiteralText(text).setStyle(new Style().setColor(ChatUtils.nearestFormatting(rgb)));
    }
}
