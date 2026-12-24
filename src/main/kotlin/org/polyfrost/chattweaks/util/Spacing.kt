package org.polyfrost.chattweaks.util

//? if = 1.8.9 {
/*import net.minecraft.client.Minecraft
import net.minecraft.text.LiteralText
*///?}
import net.minecraft.network.chat.Component
//? if >=1.21.10
import net.minecraft.network.chat.FontDescription
import net.minecraft.network.chat.Style
//? if > 1.8.9
import net.minecraft.resources.Identifier

object Spacing {
    //? if > 1.8.9
    private val FONT: Identifier = Identifier.fromNamespaceAndPath("chattweaks", "space")

    private const val FIRST = '\uE000'
    private const val BITS = 8

    //? if > 1.8.9
    private const val MAX_WIDTH = (1 shl BITS) - 1

    //? if >=1.21.10 {
    private val STYLE: Style = Style.EMPTY.withFont(FontDescription.Resource(FONT))
    //?} elif > 1.8.9 {
    /*private val STYLE: Style = Style.EMPTY.withFont(FONT)
    *///?}

    //? if > 1.8.9 {
    @JvmStatic
    fun style(): Style = STYLE

    @JvmStatic
    fun text(width: Int): String {
        val clamped = minOf(maxOf(width, 0), MAX_WIDTH)
        val builder = StringBuilder(BITS)
        for (bit in 0 until BITS) {
            if ((clamped and (1 shl bit)) != 0) {
                builder.append(FIRST + bit)
            }
        }
        return builder.toString()
    }

    fun of(width: Int): Component = Component.literal(text(width)).withStyle(STYLE)
    //?} else {
    /*@JvmStatic
    fun of(width: Int): Component {
        val space = Minecraft.getInstance().font.width(" ")
        var bold = width % space
        var plain = (width - bold * (space + 1)) / space
        if (plain < 0) {
            plain = Math.round(width / space.toFloat())
            bold = 0
        }
        val spacing: Component = LiteralText(" ".repeat(plain))
        if (bold > 0) {
            spacing.append(LiteralText(" ".repeat(bold)).setStyle(Style().setBold(true)))
        }
        return spacing
    }
    *///?}

    @JvmStatic
    fun strip(text: String): String {
        var builder: StringBuilder? = null
        for (i in text.indices) {
            val c = text[i]
            if (c >= FIRST && c < FIRST + BITS) {
                if (builder == null) {
                    builder = StringBuilder(text.length).append(text, 0, i)
                }
                continue
            }
            builder?.append(c)
        }
        return builder?.toString() ?: text
    }
}
