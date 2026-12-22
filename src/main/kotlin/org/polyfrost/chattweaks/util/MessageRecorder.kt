package org.polyfrost.chattweaks.util

import net.minecraft.network.chat.Component

interface MessageRecorder {
    fun `chattweaks$record`(component: Component): Component = throw UnsupportedOperationException("Implemented by ChatComponentMixin")
}
