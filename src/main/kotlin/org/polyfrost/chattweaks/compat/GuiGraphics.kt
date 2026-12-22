package org.polyfrost.chattweaks.compat

//? if = 1.8.9 {
/*import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiElement
import net.minecraft.resources.Identifier

private const val TOOLTIP_BACKGROUND = 0xF0100010.toInt()
private const val TOOLTIP_BORDER_TOP = 0x505000FF
private const val TOOLTIP_BORDER_BOTTOM = 0x5028007F

class GuiGraphics : GuiElement() {
    fun drawString(font: Font, text: String, x: Int, y: Int, color: Int, shadow: Boolean): Int =
        font.draw(text, x.toFloat(), y.toFloat(), color, shadow)

    fun blit(
        texture: Identifier,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        u: Float,
        v: Float,
        regionWidth: Int,
        regionHeight: Int,
        textureWidth: Int,
        textureHeight: Int,
    ) {
        Minecraft.getInstance().textureManager.bind(texture)
        GlStateManager.enableBlend()
        GlStateManager.color4f(1f, 1f, 1f, 1f)
        drawTexture(x, y, u, v, regionWidth, regionHeight, width, height, textureWidth.toFloat(), textureHeight.toFloat())
    }

    fun renderTooltipBackground(x: Int, y: Int, width: Int, height: Int) {
        val right = x + width
        val bottom = y + height
        fillGradient(x - 3, y - 4, right + 3, y - 3, TOOLTIP_BACKGROUND, TOOLTIP_BACKGROUND)
        fillGradient(x - 3, bottom + 3, right + 3, bottom + 4, TOOLTIP_BACKGROUND, TOOLTIP_BACKGROUND)
        fillGradient(x - 3, y - 3, right + 3, bottom + 3, TOOLTIP_BACKGROUND, TOOLTIP_BACKGROUND)
        fillGradient(x - 4, y - 3, x - 3, bottom + 3, TOOLTIP_BACKGROUND, TOOLTIP_BACKGROUND)
        fillGradient(right + 3, y - 3, right + 4, bottom + 3, TOOLTIP_BACKGROUND, TOOLTIP_BACKGROUND)
        fillGradient(x - 3, y - 2, x - 2, bottom + 2, TOOLTIP_BORDER_TOP, TOOLTIP_BORDER_BOTTOM)
        fillGradient(right + 2, y - 2, right + 3, bottom + 2, TOOLTIP_BORDER_TOP, TOOLTIP_BORDER_BOTTOM)
        fillGradient(x - 3, y - 3, right + 3, y - 2, TOOLTIP_BORDER_TOP, TOOLTIP_BORDER_TOP)
        fillGradient(x - 3, bottom + 2, right + 3, bottom + 3, TOOLTIP_BORDER_BOTTOM, TOOLTIP_BORDER_BOTTOM)
    }
}
*///?}
