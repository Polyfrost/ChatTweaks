package org.polyfrost.chattweaks.features

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.util.Base64
import javax.imageio.ImageIO

class ImageTranscoderTest {
    @Test
    fun transcodesWebpAndIco() {
        assertPng(WEBP, 2, 3, 0xFFFF0000.toInt())
        assertPng(ANIMATED_WEBP, 3, 2, 0xFF00FF00.toInt())
        assertPng(ICO, 2, 2, 0xFF0000FF.toInt())
    }

    private fun assertPng(base64: String, width: Int, height: Int, argb: Int) {
        val png = ImageTranscoder.toPng(Base64.getDecoder().decode(base64))
        assertNotNull(png)
        val image = ImageIO.read(ByteArrayInputStream(png))
        assertEquals(width, image.width)
        assertEquals(height, image.height)
        assertEquals(argb, image.getRGB(0, 0))
    }

    private companion object {
        const val WEBP = "UklGRhwAAABXRUJQVlA4TA8AAAAvAYAAAAcQ/Y/+ByKi/wEA"
        const val ANIMATED_WEBP = "UklGRoQAAABXRUJQVlA4WAoAAAACAAAAAgAAAQAAQU5JTQYAAAAAAAAAAABBTk1GKAAAAAAAAAAAAAIAAAEAAGQAAAJWUDhMDwAAAC8CQAAAB9D/iP4HIqL/AQBBTk1GKAAAAAAAAAAAAAIAAAEAAGQAAABWUDhMDwAAAC8CQAAABxDR//4HIqL/AQA="
        const val ICO = "AAABAAEAAgIAAAAAIABOAAAAFgAAAIlQTkcNChoKAAAADUlIRFIAAAACAAAAAggGAAAAcrYNJAAAABVJREFUeJxjZGD4/5+BgYGBCUSAMAAdGQICsWeR9gAAAABJRU5ErkJggg=="
    }
}
