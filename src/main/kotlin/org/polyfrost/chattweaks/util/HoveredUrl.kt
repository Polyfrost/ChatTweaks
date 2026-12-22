package org.polyfrost.chattweaks.util

interface HoveredUrl {
    fun `chattweaks$hoveredUrl`(mouseX: Double, mouseY: Double): String? =
        throw UnsupportedOperationException("Implemented by ChatHoverMixin")
}
