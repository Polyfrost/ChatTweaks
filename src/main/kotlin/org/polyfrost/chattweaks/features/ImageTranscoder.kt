package org.polyfrost.chattweaks.features

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

internal object ImageTranscoder {
    fun toPng(bytes: ByteArray): ByteArray? = try {
        ImageIO.read(ByteArrayInputStream(bytes))?.let { image ->
            val out = ByteArrayOutputStream()
            if (ImageIO.write(image, "png", out)) out.toByteArray() else null
        }
    } catch (_: Throwable) {
        null
    }
}
