package org.polyfrost.chattweaks.features

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
//? if > 1.8.9 {
import net.minecraft.network.chat.TextColor
//?} else
//import net.minecraft.text.LiteralText
import org.polyfrost.chattweaks.ChatTweaks
import org.polyfrost.chattweaks.util.ChatCompat
import org.polyfrost.chattweaks.util.ChatUtils
import org.polyfrost.chattweaks.util.MessageMeta
import org.polyfrost.chattweaks.util.StampedLine
import java.awt.Color

//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage
//?} else {
/*import net.minecraft.client.GuiMessage
*///?}

object MessageDecorator {
    // skips messages without a timestamp, such as blank ones
    @JvmStatic
    fun hideRepeatedStamps(lines: List<*>, from: Int, to: Int) {
        val config = ChatTweaks.config
        if (!config.modEnabled || !config.timestamps || config.timestampsStyle != 0 || !config.onlyNewTimestamps) return
        var newer: StampedLine? = null
        for (i in from until lines.size) {
            //~ if =1.8.9 'GuiMessage.Line' -> 'GuiMessage'
            val line = (lines[i] as GuiMessage.Line).content() as? StampedLine ?: continue
            newer?.hideStamp = line.stamp == newer.stamp
            if (i >= to) return
            newer = line
        }
        newer?.hideStamp = false
    }

    @JvmStatic
    fun decorate(text: Component, message: Component): Component {
        val config = ChatTweaks.config
        if (!config.modEnabled || message !is MessageMeta || message.`chattweaks$getTime`() == 0L) {
            return text
        }
        var result = text
        var stamp: Component? = null
        if (config.timestamps) {
            val time = ChatUtils.formatTime(message.`chattweaks$getTime`())
            if (config.timestampsStyle == 0) {
                stamp = colored(ChatUtils.formatTimestamp(time) + " ", config.timestampsColor)
                //~ if =1.8.9 'Component.empty()' -> 'LiteralText("")'
                result = Component.empty().append(text)
            } else {
                var hoverText = colored("Sent at $time", config.timestampsColor)
                val existing = ChatCompat.showTextValue(text.style.hoverEvent)
                if (existing != null) {
                    hoverText = existing.copy().append("\n").append(hoverText)
                }
                //? if > 1.8.9 {
                result = text.copy().withStyle(Style.EMPTY.withHoverEvent(ChatCompat.showText(hoverText)))
                //?} else {
                /*result = text.copy()
                result.style.setHoverEvent(ChatCompat.showText(hoverText))
                *///?}
            }
        }
        if (message.`chattweaks$getCount`() > 1) {
            result = result.copy().append(colored(ChatUtils.formatCount(message.`chattweaks$getCount`()), config.compactChatColor))
        }
        if (stamp != null && result is MessageMeta) {
            result.`chattweaks$setStamp`(stamp)
        }
        return result
    }

    private fun colored(text: String, color: Color): Component {
        val rgb = color.rgb and 0xFFFFFF
        //? if > 1.8.9 {
        return Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)))
        //?} else
        //return LiteralText(text).setStyle(Style().setColor(ChatUtils.nearestFormatting(rgb)))
    }
}
