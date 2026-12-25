package org.polyfrost.chattweaks.features

import net.minecraft.network.chat.Component
import org.polyfrost.chattweaks.ChatTweaks

//? if >=26.1 {
import net.minecraft.client.multiplayer.chat.GuiMessage
//?} else {
/*import net.minecraft.client.GuiMessage
*///?}

object CompactChat {
    private const val MIN_TRACKED = 1024

    private class Tracked {
        @JvmField
        var time = 0L

        @JvmField
        var message: GuiMessage? = null
    }

    private val INDEX: LinkedHashMap<String, Tracked> = object : LinkedHashMap<String, Tracked>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Tracked>): Boolean =
            size > maxOf(MIN_TRACKED, ChatTweaks.config.increaseChatHistoryLimit)
    }

    private var pendingKey: String? = null
    private var pendingContent: Component? = null

    @JvmStatic
    fun touch(key: String, now: Long, window: Long): GuiMessage? {
        var entry = INDEX[key]
        if (entry == null) {
            entry = Tracked()
            INDEX[key] = entry
        }
        val previous = if (now - entry.time <= window) entry.message else null
        entry.time = now
        return previous
    }

    @JvmStatic
    fun expect(key: String?, content: Component?) {
        pendingKey = key
        pendingContent = content
    }

    // the message vanilla just added counts only if it holds the very component this mod decorated
    @JvmStatic
    fun settle(allMessages: List<GuiMessage>) {
        val key = pendingKey
        val content = pendingContent
        pendingKey = null
        pendingContent = null
        if (key == null || allMessages.isEmpty()) {
            return
        }
        val added = allMessages[0]
        if (added.content() === content) {
            INDEX[key]?.message = added
        }
    }

    @JvmStatic
    fun clear() {
        INDEX.clear()
        pendingKey = null
        pendingContent = null
    }

    // GuiMessage is a record, so only identity tells apart two equal messages
    @JvmStatic
    fun drop(allMessages: MutableList<GuiMessage>, message: GuiMessage): Boolean {
        for (i in allMessages.indices) {
            if (allMessages[i] === message) {
                allMessages.removeAt(i)
                return true
            }
        }
        return false
    }
}
