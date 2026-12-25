package org.polyfrost.chattweaks.util

import net.minecraft.network.chat.Component
//? if > 1.8.9 {
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.FormattedCharSink
//?} else
//import net.minecraft.text.LiteralText

/** The first line of a message. [indent] is as wide as [stamp], so hiding the timestamp never changes the wrapping. */
//? if > 1.8.9 {
class StampedLine(
    val stamp: Component,
    private val indent: FormattedCharSequence,
    private val line: FormattedCharSequence,
) : FormattedCharSequence {
    private val visibleStamp = stamp.visualOrderText

    var hideStamp = false

    override fun accept(sink: FormattedCharSink): Boolean =
        (if (hideStamp) indent else visibleStamp).accept(sink) && line.accept(sink)
}
//?} else {
/*class StampedLine(val stamp: Component, private val indent: Component, line: Component) : LiteralText("") {
    init {
        append(stamp)
        append(line)
    }

    var hideStamp = false
        set(value) {
            field = value
            siblings[0] = if (value) indent else stamp
        }
}
*///?}
