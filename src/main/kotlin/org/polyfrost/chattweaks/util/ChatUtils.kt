package org.polyfrost.chattweaks.util

//? if = 1.8.9 {
/*import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
*///?}
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.contents.TranslatableContents
import org.polyfrost.chattweaks.ChatTweaks
//? if = 1.8.9
//import org.polyfrost.oneconfig.api.hypixel.v1.HypixelUtils
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.regex.Pattern

object ChatUtils {
    //~ if =1.8.9 '256' -> '100'
    const val VANILLA_CHAT_LIMIT = 256

    const val COMMAND_LIMIT = 32500

    //? if = 1.8.9
    //private const val EXTENDED_CHAT_LIMIT = 256

    private val WHITESPACE = Pattern.compile("\\s+")
    private const val MIN_FUZZY_LENGTH = 3
    private val TIMESTAMP = Pattern.compile("(?i)^\\S{0,3}?\\d\\d?:\\d\\d(?::\\d\\d)?(?: ?[AP]M)?\\S{0,3}? ")
    private val COUNTER_BRACKETS = arrayOf("()", "[]", "{}", "<>", "()", "[]", "{}", "<>")
    private val TIMESTAMP_BRACKETS = arrayOf("[]", "()", "{}", "<>")
    private const val COLOR_CHAR = '§'
    private const val SCREENSHOT_KEY = "screenshot"
    private val IMAGE_EXTENSIONS = arrayOf(".png", ".jpg", ".jpeg", ".webp", ".gif")
    private const val MAX_SIGNATURE = 128
    private const val SIGNATURE_SEPARATOR = '\u0000'

    private var timeCache = ""
    private var timeCachePattern: String? = null
    private var timeCacheSecond = Long.MIN_VALUE
    private var formatterPattern: String? = null
    private var formatter: DateTimeFormatter? = null

    @JvmStatic
    fun isCommand(message: String): Boolean = message.isNotEmpty() && message[0] == '/'

    //? if = 1.8.9 {
    /*@JvmStatic
    fun chatLimit(): Int {
        val listener = Minecraft.getInstance().connection
        val extended = ChatTweaks.config.extendedChatLength && listener != null &&
            (listener.connection.isLocal || HypixelUtils.isHypixel())
        return if (extended) EXTENDED_CHAT_LIMIT else VANILLA_CHAT_LIMIT
    }

    *///?}
    // plain trim() would also drop Unicode spaces
    @JvmStatic
    fun normalizeUntrimmed(message: String): String =
        WHITESPACE.matcher(message.trim { it <= ' ' }).replaceAll(" ").trim { it <= ' ' }

    @JvmStatic
    fun fuzzyMatches(candidate: String, typed: String): Boolean {
        if (typed.isEmpty() || candidate.contains(typed)) {
            return true
        }
        if (typed.length < MIN_FUZZY_LENGTH) {
            return false
        }
        var matched = 0
        var i = 0
        while (i < candidate.length && matched < typed.length) {
            if (candidate[i] == typed[matched]) {
                matched++
            }
            i++
        }
        return matched == typed.length
    }

    fun cleanColor(text: String): String {
        val first = text.indexOf(COLOR_CHAR)
        if (first < 0) {
            return text
        }
        val out = StringBuilder(text.length).append(text, 0, first)
        var i = first
        while (i < text.length) {
            if (isFormatting(text, i)) {
                i += 2
                continue
            }
            out.append(text[i])
            i++
        }
        return out.toString()
    }

    private fun isFormatting(text: String, index: Int): Boolean =
        text[index] == COLOR_CHAR && index + 1 < text.length && !isLineTerminator(text[index + 1])

    private fun isLineTerminator(c: Char): Boolean = c == '\n' || c == '\r' || c == '\u0085' || c == '\u2028' || c == '\u2029'

    @JvmStatic
    fun isBlank(text: String): Boolean {
        var i = 0
        while (i < text.length) {
            if (isFormatting(text, i)) {
                i += 2
                continue
            }
            if (text[i] > ' ') {
                return false
            }
            i++
        }
        return true
    }

    @JvmStatic
    fun isScreenshot(component: Component, raw: String): Boolean = hasImagePath(raw) || hasScreenshotMarker(component)

    private fun hasScreenshotMarker(component: Component): Boolean {
        //~ if =1.8.9 'component.contents' -> 'component'
        val contents = component.contents
        if (contents is TranslatableContents && containsIgnoreCase(contents.key, SCREENSHOT_KEY)) {
            return true
        }
        val click = component.style.clickEvent
        if (click != null) {
            val value = ChatCompat.safeClickValue(click)
            if (value != null && (containsIgnoreCase(value, SCREENSHOT_KEY) || isImagePath(value))) {
                return true
            }
        }
        for (sibling in component.siblings) {
            if (hasScreenshotMarker(sibling)) {
                return true
            }
        }
        return false
    }

    private fun isImagePath(value: String): Boolean {
        var end = value.length
        for (i in 0 until end) {
            val c = value[i]
            if (c == '?' || c == '#') {
                end = i
                break
            }
        }
        for (extension in IMAGE_EXTENSIONS) {
            val start = end - extension.length
            if (start > 0 && value.regionMatches(start, extension, 0, extension.length, ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    private fun hasImagePath(raw: String): Boolean {
        for (extension in IMAGE_EXTENSIONS) {
            var at = indexOfIgnoreCase(raw, extension, 0)
            while (at >= 0) {
                val after = at + extension.length
                if (at > 0 && (after == raw.length || !Character.isLetterOrDigit(raw[after]))) {
                    return true
                }
                at = indexOfIgnoreCase(raw, extension, at + 1)
            }
        }
        return false
    }

    private fun containsIgnoreCase(value: String, needle: String): Boolean = indexOfIgnoreCase(value, needle, 0) >= 0

    private fun indexOfIgnoreCase(value: String, needle: String, from: Int): Int {
        for (i in from..value.length - needle.length) {
            if (value.regionMatches(i, needle, 0, needle.length, ignoreCase = true)) {
                return i
            }
        }
        return -1
    }

    @JvmStatic
    fun compactKey(component: Component, raw: String): String {
        val key = compactKey(raw)
        if (key.isEmpty()) {
            return key
        }
        val events = StringBuilder()
        appendEvents(component, events)
        if (events.isEmpty()) {
            return key
        }
        val signature = if (events.length > MAX_SIGNATURE) Integer.toHexString(events.toString().hashCode()) else events.toString()
        return key + SIGNATURE_SEPARATOR + signature
    }

    private fun appendEvents(component: Component, out: StringBuilder) {
        val style = component.style
        val click = style.clickEvent
        if (click != null) {
            out.append(SIGNATURE_SEPARATOR).append(click)
        }
        val hover = style.hoverEvent
        if (hover != null) {
            out.append(SIGNATURE_SEPARATOR).append(hover)
        }
        val insertion = style.insertion
        if (insertion != null) {
            out.append(SIGNATURE_SEPARATOR).append(insertion)
        }
        for (sibling in component.siblings) {
            appendEvents(sibling, out)
        }
    }

    private fun compactKey(raw: String): String = TIMESTAMP.matcher(cleanColor(raw)).replaceAll("").trim { it <= ' ' }

    fun formatCount(count: Int): String {
        val format = ChatTweaks.config.compactChatFormat
        if (format == 8) {
            return " x$count"
        }
        if (format == 9) {
            return " ${count}x"
        }
        val brackets = COUNTER_BRACKETS[maxOf(0, minOf(format, COUNTER_BRACKETS.size - 1))]
        val body = if (format >= 4) "x$count" else count.toString()
        return " ${brackets[0]}$body${brackets[1]}"
    }

    @JvmStatic
    fun isDivider(raw: String): Boolean {
        val clean = compactKey(raw)
        if (clean.length < 5) {
            return false
        }
        for (i in clean.indices) {
            val c = clean[i]
            if (c != '-' && c != '=' && c != '▬') {
                return false
            }
        }
        return true
    }

    //? if = 1.8.9 {
    /*private val FORMATTING_RGB = intArrayOf(
        0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
        0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF,
    )

    fun nearestFormatting(rgb: Int): ChatFormatting {
        var best = 0
        var bestDistance = Long.MAX_VALUE
        for (i in FORMATTING_RGB.indices) {
            val candidate = FORMATTING_RGB[i]
            val dr = ((rgb shr 16 and 0xFF) - (candidate shr 16 and 0xFF)).toLong()
            val dg = ((rgb shr 8 and 0xFF) - (candidate shr 8 and 0xFF)).toLong()
            val db = ((rgb and 0xFF) - (candidate and 0xFF)).toLong()
            val distance = dr * dr + dg * dg + db * db
            if (distance < bestDistance) {
                bestDistance = distance
                best = i
            }
        }
        return ChatFormatting.byId(best)
    }

    *///?}
    fun formatTime(second: Long): String {
        val config = ChatTweaks.config
        val pattern = if (config.secondsOnTimestamps) {
            if (config.timestampsFormat == 1) "HH:mm:ss" else "hh:mm:ss a"
        } else {
            if (config.timestampsFormat == 1) "HH:mm" else "hh:mm a"
        }

        if (second == timeCacheSecond && pattern == timeCachePattern) {
            return timeCache
        }
        var current = formatter
        if (current == null || pattern != formatterPattern) {
            current = DateTimeFormatter.ofPattern(pattern)
            formatterPattern = pattern
            formatter = current
        }

        timeCacheSecond = second
        timeCachePattern = pattern
        timeCache = LocalTime.ofInstant(Instant.ofEpochSecond(second), ZoneId.systemDefault()).format(current)
        return timeCache
    }

    fun formatTimestamp(time: String): String {
        val config = ChatTweaks.config
        val format = config.timestampsBrackets
        if (format == 4) {
            return time
        }
        if (format == 5) {
            return config.timestampsLeftBracket + time + config.timestampsRightBracket
        }
        val brackets = TIMESTAMP_BRACKETS[maxOf(0, minOf(format, TIMESTAMP_BRACKETS.size - 1))]
        return "${brackets[0]}$time${brackets[1]}"
    }
}
