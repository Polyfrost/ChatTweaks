package org.polyfrost.chattweaks.util

import net.minecraft.network.chat.Component

interface MessageMeta {
    fun `chattweaks$getStamp`(): Component? = throw UnsupportedOperationException("Implemented by MutableComponentMixin")

    fun `chattweaks$setStamp`(stamp: Component): Unit = throw UnsupportedOperationException("Implemented by MutableComponentMixin")

    // epoch seconds or 0 if the message should be drawn as is
    fun `chattweaks$getTime`(): Long = throw UnsupportedOperationException("Implemented by MutableComponentMixin")

    fun `chattweaks$setTime`(time: Long): Unit = throw UnsupportedOperationException("Implemented by MutableComponentMixin")

    fun `chattweaks$getCount`(): Int = throw UnsupportedOperationException("Implemented by MutableComponentMixin")

    fun `chattweaks$setCount`(count: Int): Unit = throw UnsupportedOperationException("Implemented by MutableComponentMixin")

    fun `chattweaks$getJson`(): String? = throw UnsupportedOperationException("Implemented by MutableComponentMixin")

    fun `chattweaks$setJson`(json: String): Unit = throw UnsupportedOperationException("Implemented by MutableComponentMixin")
}
