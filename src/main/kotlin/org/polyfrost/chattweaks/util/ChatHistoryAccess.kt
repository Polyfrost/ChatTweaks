package org.polyfrost.chattweaks.util

import org.polyfrost.chattweaks.features.ChatHistoryEntry

interface ChatHistoryAccess {
    fun `chattweaks$isEmpty`(): Boolean = throw UnsupportedOperationException("Implemented by ChatHistoryMixin")

    fun `chattweaks$captureHistory`(): List<ChatHistoryEntry> = throw UnsupportedOperationException("Implemented by ChatHistoryMixin")

    fun `chattweaks$clear`(): Unit = throw UnsupportedOperationException("Implemented by ChatHistoryMixin")

    // null means the chat already shows the history, otherwise everything in it arrived while the history loaded
    fun `chattweaks$beginSession`(restored: List<ChatHistoryEntry>?, sessionTime: Long): Unit =
        throw UnsupportedOperationException("Implemented by ChatHistoryMixin")
}
