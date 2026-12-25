package org.polyfrost.chattweaks.features

import net.minecraft.client.Minecraft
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
import org.polyfrost.chattweaks.util.Spacing
import java.awt.Color

//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage
//?} else {
/*import net.minecraft.client.GuiMessage
*///?}

object MessageDecorator {
    @JvmStatic
    var lastStamp = ""

    private var widthStamp: String? = null
    private var widthValue = 0

    @JvmStatic
    fun restart() {
        lastStamp = ""
    }

    // messages with the same timestamp are wrapped together so only the first one is shown
    @JvmStatic
    fun endOfStamp(history: List<*>, end: Int): Int {
        val config = ChatTweaks.config
        if (!config.timestamps || config.timestampsStyle != 0 || !config.onlyNewTimestamps) return end
        fun stamp(index: Int): String? {
            val time = ((history[index] as GuiMessage).content() as? MessageMeta)?.`chattweaks$getTime`() ?: 0L
            return if (time == 0L) null else ChatUtils.formatTime(time)
        }
        val last = (end - 1 downTo 0).firstNotNullOfOrNull(::stamp) ?: return end
        var to = end
        for (i in end until history.size) {
            val next = stamp(i) ?: continue
            if (next != last) break
            to = i + 1
        }
        return to
    }

    @JvmStatic
    fun decorate(text: Component, message: Component): Component {
        val config = ChatTweaks.config
        if (!config.modEnabled || message !is MessageMeta || message.`chattweaks$getTime`() == 0L) {
            return text
        }
        var result = text
        var stampWidth = 0
        if (config.timestamps) {
            val time = ChatUtils.formatTime(message.`chattweaks$getTime`())
            if (config.timestampsStyle == 0) {
                val stamp = ChatUtils.formatTimestamp(time) + " "
                if (stamp != widthStamp) {
                    widthStamp = stamp
                    widthValue = Minecraft.getInstance().font.width(stamp)
                }
                stampWidth = widthValue
                val repeated = config.onlyNewTimestamps && stamp == lastStamp
                lastStamp = stamp
                //~ if =1.8.9 'Component.empty()' -> 'LiteralText("")'
                result = Component.empty()
                    .append(if (repeated) Spacing.of(stampWidth) else colored(stamp, config.timestampsColor))
                    .append(text)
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
        if (stampWidth > 0 && result is MessageMeta) {
            result.`chattweaks$setStampWidth`(stampWidth)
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
