package org.polyfrost.chattweaks.features

import net.minecraft.network.chat.Component
import org.polyfrost.chattweaks.util.MessageMeta

@JvmRecord
data class ChatHistoryEntry(val message: Component?, val time: Long, val count: Int, val sessionTime: Long) {
    companion object {
        @JvmStatic
        fun message(message: Component): ChatHistoryEntry = if (message is MessageMeta) {
            ChatHistoryEntry(message, message.`chattweaks$getTime`(), message.`chattweaks$getCount`(), 0L)
        } else {
            ChatHistoryEntry(message, 0L, 0, 0L)
        }

        @JvmStatic
        fun session(sessionTime: Long): ChatHistoryEntry = ChatHistoryEntry(null, 0L, 0, sessionTime)
    }
}
