package org.polyfrost.chattweaks.compat

//? if = 1.8.9 {
/*import net.minecraft.client.render.texture.AbstractTexture
import net.minecraft.client.render.texture.TextureUtil
import net.minecraft.client.resource.manager.ResourceManager
import java.awt.image.BufferedImage
import java.io.IOException
import java.io.InputStream
import javax.imageio.ImageIO

// converts the pixels right away because that is slow and images are read off the render thread
class NativeImage(image: BufferedImage) : AutoCloseable {
    val width = image.width
    val height = image.height
    val pixels: IntArray = image.getRGB(0, 0, width, height, null, 0, width)

    override fun close() {}

    companion object {
        fun read(stream: InputStream): NativeImage = NativeImage(ImageIO.read(stream) ?: throw IOException("Unsupported image format"))
    }
}

// vanilla's DynamicTexture keeps its pixels, and the texture manager never lets go of released textures
class PreviewTexture(image: NativeImage) : AbstractTexture() {
    init {
        // the glId property is the raw field, which stays -1 until this creates the texture
        val id = getGlId()
        TextureUtil.prepare(id, image.width, image.height)
        TextureUtil.uploadTexture(id, image.pixels, image.width, image.height)
    }

    override fun load(resourceManager: ResourceManager) {}
}
*///?}
