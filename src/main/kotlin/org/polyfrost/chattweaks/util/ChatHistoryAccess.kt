package org.polyfrost.chattweaks.util

import org.polyfrost.chattweaks.features.ChatHistoryEntry

interface ChatHistoryAccess {
    fun `chattweaks$isEmpty`(): Boolean = throw UnsupportedOperationException("Implemented by ChatHistoryMixin")

    fun `chattweaks$captureHistory`(): List<ChatHistoryEntry> = throw UnsupportedOperationException("Implemented by ChatHistoryMixin")

    fun `chattweaks$beginSession`(restored: List<ChatHistoryEntry>, clear: Boolean, sessionTime: Long): Unit =
        throw UnsupportedOperationException("Implemented by ChatHistoryMixin")
}
