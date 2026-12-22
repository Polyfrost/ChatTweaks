package org.polyfrost.chattweaks.compat

//? if = 1.8.9 {
/*import java.awt.image.BufferedImage
import java.io.IOException
import java.io.InputStream
import javax.imageio.ImageIO

class NativeImage(val image: BufferedImage) : AutoCloseable {
    val width: Int
        get() = image.width

    val height: Int
        get() = image.height

    override fun close() {
        image.flush()
    }

    companion object {
        fun read(stream: InputStream): NativeImage = NativeImage(ImageIO.read(stream) ?: throw IOException("Unsupported image format"))
    }
}
*///?}
