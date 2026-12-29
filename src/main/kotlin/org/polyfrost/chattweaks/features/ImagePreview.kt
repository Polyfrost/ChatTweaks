package org.polyfrost.chattweaks.features

import com.google.common.base.Splitter
import com.mojang.blaze3d.platform.NativeImage
//? if > 1.8.9
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
//? if <26.1 {
/*import net.minecraft.client.gui.GuiGraphics
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor
//?}
import net.minecraft.client.gui.screens.ChatScreen
import net.minecraft.client.gui.screens.ConfirmScreen
//? if > 1.8.9
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.texture.ExternalTextureProvider
import net.minecraft.client.renderer.texture.TextureResources
//?} else {
/*//? if >=1.21.8
import net.minecraft.client.renderer.RenderPipelines
//? if > 1.8.9 {
import net.minecraft.client.renderer.texture.DynamicTexture
//?} else
import org.polyfrost.chattweaks.compat.PreviewTexture
*///?}
//? if > 1.8.9
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import org.polyfrost.chattweaks.ChatTweaks
import org.polyfrost.chattweaks.util.ChatCompat
//? if = 1.8.9 {
/*import org.lwjgl.input.Keyboard
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.oneconfig.api.event.v1.events.TickEvent
*///?}
import java.io.ByteArrayInputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URISyntaxException
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.Path
import java.util.concurrent.CompletableFuture
import java.util.regex.Pattern

object ImagePreview {
    private val META_TAG_REGEX = Pattern.compile("<meta\\s[^>]*>", Pattern.CASE_INSENSITIVE)
    private val IMG_TAG_REGEX = Pattern.compile("<img\\s[^>]*>", Pattern.CASE_INSENSITIVE)
    private val OG_IMAGE_PROPERTY_REGEX =
        Pattern.compile("(?:property|name)\\s*=\\s*[\"']?(?:og:image|twitter:image)[\"']?[\\s/>]", Pattern.CASE_INSENSITIVE)
    private val CONTENT_ATTRIBUTE_REGEX = attribute("content")
    private val SRC_ATTRIBUTE_REGEX = attribute("src")
    private val HOST_SPLITTER = Splitter.on(Pattern.compile("[,\\s]+"))

    private const val MAX_HOPS = 5
    private const val MAX_CACHED = 8
    private const val LOCAL_FOLDER = "screenshots"

    private const val STATE_LOADING = 0
    private const val STATE_READY = 1
    private const val STATE_FAILED = 2
    private const val STATE_BLOCKED = 3

    private const val PADDING = 3
    private const val MOUSE_OFFSET = 12
    private const val LINE_HEIGHT = 10
    private const val GAP = 4
    private const val MARGIN = 6
    private const val COMPACT_WIDTH = 160F

    private const val COLOR_TITLE = 0xFFFFFFFF.toInt()
    private const val COLOR_DETAIL = 0xFFAAAAAA.toInt()
    private const val COLOR_HINT = 0xFF808080.toInt()
    private const val COLOR_ERROR = 0xFFFF5555.toInt()
    private const val COLOR_WARNING = 0xFFFFFF55.toInt()

    private const val PROMPT_DELAY_TICKS = 40

    private const val LOAD_FAILED = "Could not load image"

    private val CACHE: LinkedHashMap<String, Preview> = object : LinkedHashMap<String, Preview>(16, 0.75F, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Preview>): Boolean {
            if (size <= MAX_CACHED) {
                return false
            }
            discard(eldest.value)
            return true
        }
    }

    private var textureCounter = 0
    private var controlWasDown = false
    private var promptFor: Preview? = null

    private class Preview(@JvmField val url: String) {
        @Volatile
        @JvmField
        var state = STATE_LOADING

        @Volatile
        @JvmField
        var failure: String? = null

        @JvmField
        var pending: NativeImage? = null

        @Volatile
        @JvmField
        var blockedUrl = ""

        @Volatile
        @JvmField
        var blockedHost = ""

        @Volatile
        @JvmField
        var blockedHop = 0

        @JvmField
        var texture: Identifier? = null

        //? if >=26.4 {
        // ExternalTextureProvider never closes the texture it serves, so discard() does
        @JvmField
        var resources: TextureResources? = null
        //?}

        @JvmField
        var imageWidth = 100

        @JvmField
        var imageHeight = 100

        @JvmField
        var host = "link"

        @JvmField
        var title = ""
    }

    @JvmStatic
    //? if <26.1 {
    /*fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int) {
    *///?} else {
    fun render(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
    //?}
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.imagePreview) {
            return
        }
        val controlDown = ChatCompat.isControlDown()
        val controlPressed = controlDown && !controlWasDown
        controlWasDown = controlDown
        val mc = Minecraft.getInstance()
        val url = ChatCompat.getChat().`chattweaks$hoveredUrl`(mouseX.toDouble(), mouseY.toDouble()) ?: return
        val entry = lookup(mc, url, controlDown, controlPressed) ?: return
        consumePending(mc, entry)
        draw(mc, graphics, entry, mouseX, mouseY)
    }

    fun init() {
        //? if > 1.8.9 {
        ClientTickEvents.END_CLIENT_TICK.register { openPrompt() }
        //?} else
        //EventManager.register(TickEvent.End::class.java, Runnable { openPrompt() })
    }

    private fun lookup(mc: Minecraft, value: String, controlDown: Boolean, controlPressed: Boolean): Preview? {
        val remote = value.startsWith("http")
        val key = if (remote) resolveImgur(value) else resolveLocal(mc, value)?.toString() ?: return null

        val cached = CACHE[key]
        if (cached == null) {
            val entry = Preview(key)
            if (remote) {
                describe(entry, key)
            } else {
                entry.host = "local"
                entry.title = Path.of(key).fileName.toString()
            }
            CACHE[key] = entry
            if (remote) {
                request(entry, key, 0, null)
            } else {
                CompletableFuture.runAsync { loadFile(entry) }
            }
            return entry
        }
        if (cached.state == STATE_BLOCKED) {
            if (isTrusted(cached.blockedUrl)) {
                request(cached, cached.blockedUrl, cached.blockedHop, null)
            } else if (!ChatTweaks.config.imagePreviewWarningAccepted) {
                if (controlPressed) {
                    promptFor = cached
                }
            } else if (controlDown) {
                request(cached, cached.blockedUrl, cached.blockedHop, cached.blockedHost)
            }
        }
        return cached
    }

    private fun openPrompt() {
        val entry = promptFor ?: return
        promptFor = null
        val previous = ChatCompat.getScreen() as? ChatScreen ?: return
        val draft = previous.input.value
        val title = "Load image from ${entry.blockedHost}?"
        val message = "This site is not on your trusted list. Loading the image sends your IP address to it, and whoever sent the link may run it." +
            " If you agree, untrusted images load while you hold ${ChatCompat.CONTROL_KEY_NAME}. You will not be asked again."
        //? if > 1.8.9 {
        val screen = ConfirmScreen(
            { agreed -> answerPrompt(entry, agreed, previous, draft) },
            Component.literal(title),
            Component.literal(message),
            Component.literal("Agree and load"),
            Component.literal("Cancel"),
        )
        //?} else {
        /*val screen = object : ConfirmScreen(
            { agreed, _ -> answerPrompt(entry, agreed, previous, draft) },
            title,
            message,
            "Agree and load",
            "Cancel",
            0,
        ) {
            override fun keyPressed(typedChar: Char, keyCode: Int) {
                if (keyCode == Keyboard.KEY_ESCAPE) {
                    answerPrompt(entry, false, previous, draft)
                }
            }
        }
        *///?}
        ChatCompat.setScreen(screen)
        screen.setDelay(PROMPT_DELAY_TICKS)
    }

    private fun answerPrompt(entry: Preview, agreed: Boolean, previous: ChatScreen, draft: String) {
        if (agreed) {
            ChatTweaks.config.imagePreviewWarningAccepted = true
            ChatTweaks.config.save()
            if (entry.state == STATE_BLOCKED) {
                request(entry, entry.blockedUrl, entry.blockedHop, entry.blockedHost)
            }
        }
        ChatCompat.setScreen(previous)
        val input = previous.input
        input.value = draft
        //? if >=26.3
        previous.focused = input
    }

    private fun consumePending(mc: Minecraft, entry: Preview) {
        val image = entry.pending ?: return
        entry.pending = null

        //? if >=26.4 {
        val resources = TextureResources.from2dImage({ "chattweaks/preview" }, image)
        entry.resources = resources
        //?} elif >=1.21.5 {
        /*val dynamicTexture = DynamicTexture({ "chattweaks/preview" }, image)
        *///?} elif > 1.8.9 {
        /*val dynamicTexture = DynamicTexture(image)
        *///?} else {
        /*val dynamicTexture = PreviewTexture(image)
        *///?}
        //~ if =1.8.9 '.fromNamespaceAndPath(' -> '('
        val texture = Identifier.fromNamespaceAndPath("chattweaks", "preview_${textureCounter++}")
        entry.texture = texture
        //? if >=26.4 {
        mc.textureManager.registerProvider(texture, ExternalTextureProvider(resources))
        //?} else
        //mc.textureManager.register(texture, dynamicTexture)
        entry.imageWidth = image.width
        entry.imageHeight = image.height
        //? if >=26.4 {
        image.close()
        //?} elif > 1.8.9 {
        /*// closes the image, which the texture would otherwise keep in memory next to the copy on the GPU
        dynamicTexture.setPixels(NativeImage(1, 1, true))
        *///?}
    }

    private fun decode(bytes: ByteArray): NativeImage? = try {
        ByteArrayInputStream(bytes).use { NativeImage.read(it) }
    } catch (_: IOException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun resolveLocal(mc: Minecraft, name: String): Path? {
        val directory = mc.gameDirectory.toPath().toAbsolutePath().normalize().resolve(LOCAL_FOLDER)
        val file = try {
            directory.resolve(name).normalize()
        } catch (_: InvalidPathException) {
            return null
        }
        return if (file.startsWith(directory) && Files.isRegularFile(file)) file else null
    }

    private fun loadFile(entry: Preview) {
        val image = try {
            decode(Files.readAllBytes(Path.of(entry.url)))
        } catch (_: IOException) {
            return fail(entry, LOAD_FAILED)
        } catch (_: InvalidPathException) {
            return fail(entry, LOAD_FAILED)
        } catch (_: OutOfMemoryError) {
            return fail(entry, LOAD_FAILED)
        }
        if (image == null) {
            return fail(entry, "Unsupported image format")
        }
        finish(entry, image)
    }

    // the preview can drop out of the cache while its image loads, and nothing would close the image then
    private fun finish(entry: Preview, image: NativeImage) {
        Minecraft.getInstance().execute {
            if (CACHE.containsValue(entry)) {
                entry.pending = image
                entry.state = STATE_READY
            } else {
                image.close()
            }
        }
    }

    private fun resolveImgur(url: String): String {
        var cut = url.indexOf('?')
        if (cut < 0) {
            cut = url.indexOf('#')
        }
        val trimmed = if (cut < 0) url else url.substring(0, cut)
        if (!trimmed.contains("imgur.com/") || trimmed.contains("i.imgur.com/")) {
            return url
        }
        if (trimmed.contains("/a/") || trimmed.contains("/gallery/") || trimmed.contains("/t/")) {
            return url
        }
        val id = trimmed.substring(trimmed.lastIndexOf('/') + 1)
        if (id.isEmpty() || id.indexOf('.') >= 0) {
            return url
        }
        return "https://i.imgur.com/$id.png"
    }

    //? if <26.1 {
    /*private fun draw(mc: Minecraft, graphics: GuiGraphics, entry: Preview, mouseX: Int, mouseY: Int) {
    *///?} else {
    private fun draw(mc: Minecraft, graphics: GuiGraphicsExtractor, entry: Preview, mouseX: Int, mouseY: Int) {
    //?}
        val font = mc.font
        val window = mc.window
        val guiWidth = window.guiScaledWidth
        val guiHeight = window.guiScaledHeight
        val expanded = ChatCompat.isShiftDown()

        val maxContentWidth = maxOf(48, guiWidth - (MARGIN + PADDING) * 2)

        var drawWidth = 0
        var drawHeight = 0
        val texture = entry.texture
        val ready = texture != null && entry.state == STATE_READY
        if (ready) {
            val aspectRatio = entry.imageWidth / entry.imageHeight.toFloat()
            var width = if (expanded) guiWidth.toFloat() else minOf(guiWidth * (ChatTweaks.config.imagePreviewWidth / 100F), COMPACT_WIDTH)
            width = minOf(width, maxContentWidth.toFloat())
            var height = width / aspectRatio
            val maxImageHeight = maxOf(16, guiHeight - (MARGIN + PADDING) * 2 - LINE_HEIGHT * 2 - GAP)
            if (height > maxImageHeight) {
                height = maxImageHeight.toFloat()
                width = height * aspectRatio
            }
            drawWidth = maxOf(1, width.toInt())
            drawHeight = maxOf(1, height.toInt())
        }

        val spaceWidth = font.width(" ")
        val name = fit(font, entry.title, maxContentWidth)
        val source = fit(font, entry.host, maxOf(0, maxContentWidth - font.width(name) - spaceWidth))
        val sourceX = font.width(name) + spaceWidth
        val headerWidth = if (source.isEmpty()) font.width(name) else sourceX + font.width(source)

        var warning: String? = null
        var footer: String
        val footerColor: Int
        if (entry.state == STATE_FAILED) {
            footer = entry.failure ?: LOAD_FAILED
            footerColor = COLOR_ERROR
        } else if (entry.state == STATE_BLOCKED) {
            val prefix = "Loading shares your IP with "
            warning = prefix + fitStart(font, entry.blockedHost, maxContentWidth - font.width(prefix))
            footer = if (ChatTweaks.config.imagePreviewWarningAccepted) {
                "Hold ${ChatCompat.CONTROL_KEY_NAME} to load"
            } else {
                "Press ${ChatCompat.CONTROL_KEY_NAME} to review and load"
            }
            footerColor = COLOR_HINT
        } else if (ready) {
            footer = if (expanded) "Release Shift to shrink" else "Press Shift to enlarge"
            footerColor = COLOR_HINT
        } else {
            footer = "Loading…"
            footerColor = COLOR_DETAIL
        }
        footer = fit(font, footer, maxContentWidth)

        var contentWidth = maxOf(drawWidth, maxOf(headerWidth, font.width(footer)))
        if (warning != null) {
            contentWidth = maxOf(contentWidth, font.width(warning))
        }
        val contentHeight = LINE_HEIGHT * 2 - 2 + (if (drawHeight > 0) drawHeight + GAP else 0) + (if (warning != null) LINE_HEIGHT else 0)

        var x = mouseX + MOUSE_OFFSET
        if (x + contentWidth + PADDING > guiWidth - MARGIN) {
            x = mouseX - MOUSE_OFFSET - contentWidth
        }
        x = clamp(x, MARGIN + PADDING, guiWidth - MARGIN - PADDING - contentWidth)

        var y = mouseY - MOUSE_OFFSET - contentHeight
        if (y < MARGIN + PADDING) {
            y = mouseY + MOUSE_OFFSET
        }
        y = clamp(y, MARGIN + PADDING, guiHeight - MARGIN - PADDING - contentHeight)

        //? if >=26.1 {
        graphics.nextStratum()
        //?} elif = 1.21.1 {
        /*// above hover tooltips and the items in them, below toasts
        graphics.pose().pushPose()
        graphics.pose().translate(0F, 0F, 700F)
        *///?}

        background(graphics, x, y, contentWidth, contentHeight)

        text(graphics, font, name, x, y, COLOR_TITLE)
        if (source.isNotEmpty()) {
            text(graphics, font, source, x + sourceX, y, COLOR_DETAIL)
        }

        var footerY = y + LINE_HEIGHT
        if (texture != null && drawHeight > 0) {
            val imageY = y + LINE_HEIGHT
            //? if >=1.21.8 {
            //~ if >=26.4 'RenderPipelines.GUI_TEXTURED' -> 'GuiPipeline.TEXTURED'
            graphics.blit(GuiPipeline.TEXTURED, texture, x, imageY, 0F, 0F, drawWidth, drawHeight, entry.imageWidth, entry.imageHeight, entry.imageWidth, entry.imageHeight)
            //?} else {
            /*graphics.blit(texture, x, imageY, drawWidth, drawHeight, 0F, 0F, entry.imageWidth, entry.imageHeight, entry.imageWidth, entry.imageHeight)
            *///?}
            footerY = imageY + drawHeight + GAP
        }

        if (warning != null) {
            text(graphics, font, warning, x, footerY, COLOR_WARNING)
            footerY += LINE_HEIGHT
        }
        text(graphics, font, footer, x, footerY, footerColor)
        //? if = 1.21.1
        //graphics.pose().popPose()
    }

    private fun describe(entry: Preview, url: String) {
        var path = url
        try {
            val uri = URI(url)
            entry.host = uri.host ?: "link"
            if (!uri.path.isNullOrEmpty()) {
                path = uri.path
            }
        } catch (_: URISyntaxException) {
            entry.host = "link"
        }
        val slash = path.lastIndexOf('/')
        var name = if (slash >= 0 && slash + 1 < path.length) path.substring(slash + 1) else path
        try {
            name = URLDecoder.decode(name, StandardCharsets.UTF_8)
        } catch (_: IllegalArgumentException) {
            // keep the raw name when it isn't valid percent-encoding
        }
        entry.title = name.ifEmpty { url }
    }

    private fun fit(font: Font, value: String, maxWidth: Int): String {
        if (font.width(value) <= maxWidth) {
            return value
        }
        val builder = StringBuilder(value)
        while (builder.length > 1 && font.width("$builder…") > maxWidth) {
            builder.deleteCharAt(builder.length - 1)
        }
        return "$builder…"
    }

    private fun fitStart(font: Font, value: String, maxWidth: Int): String {
        if (font.width(value) <= maxWidth) {
            return value
        }
        val builder = StringBuilder(value)
        while (builder.length > 1 && font.width("…$builder") > maxWidth) {
            builder.deleteCharAt(0)
        }
        return "…$builder"
    }

    private fun clamp(value: Int, min: Int, max: Int): Int = maxOf(min, minOf(max, value))

    //? if <26.1 {
    /*private fun text(graphics: GuiGraphics, font: Font, value: String, x: Int, y: Int, color: Int) {
        graphics.drawString(font, value, x, y, color, true)
    }

    private fun background(graphics: GuiGraphics, x: Int, y: Int, width: Int, height: Int) {
    *///?} else {
    private fun text(graphics: GuiGraphicsExtractor, font: Font, value: String, x: Int, y: Int, color: Int) {
        graphics.text(font, value, x, y, color, true)
    }

    private fun background(graphics: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int) {
    //?}
        //? if >=26.1 {
        TooltipRenderUtil.extractTooltipBackground(graphics, x, y, width, height, null)
        //?} elif >=1.21.8 {
        /*TooltipRenderUtil.renderTooltipBackground(graphics, x, y, width, height, null)
        *///?} elif > 1.8.9 {
        /*TooltipRenderUtil.renderTooltipBackground(graphics, x, y, width, height, 0)
        *///?} else {
        /*graphics.renderTooltipBackground(x, y, width, height)
        *///?}
    }

    private fun discard(entry: Preview) {
        val pending = entry.pending
        entry.pending = null
        pending?.close()
        val texture = entry.texture
        if (texture != null) {
            Minecraft.getInstance().textureManager.release(texture)
            entry.texture = null
        }
        //? if >=26.4 {
        entry.resources?.close()
        entry.resources = null
        //?}
    }

    private fun request(entry: Preview, url: String, hop: Int, approvedHost: String?) {
        if (!allowed(url, approvedHost)) {
            block(entry, url, hop)
            return
        }
        entry.state = STATE_LOADING
        CompletableFuture.runAsync { loadUrl(entry, url, hop, approvedHost) }
    }

    private fun allowed(url: String, approvedHost: String?): Boolean =
        isTrusted(url) || (approvedHost != null && approvedHost == host(url))

    private fun host(url: String): String? = try {
        URI(url).host?.ifEmpty { null }?.lowercase()
    } catch (_: URISyntaxException) {
        null
    }

    private fun isTrusted(url: String): Boolean {
        val host = host(url) ?: return false
        val sites = ChatTweaks.config.imagePreviewTrustedHosts ?: return false
        for (site in HOST_SPLITTER.split(sites.lowercase())) {
            val trusted = site.trimStart { it == '*' || it == '.' }
            if (trusted.isNotEmpty() && (host == trusted || host.endsWith(".$trusted"))) {
                return true
            }
        }
        return false
    }

    private fun block(entry: Preview, url: String, hop: Int) {
        val host = host(url) ?: return fail(entry, LOAD_FAILED)
        entry.blockedUrl = url
        entry.blockedHop = hop
        entry.blockedHost = host
        entry.state = STATE_BLOCKED
    }

    private fun loadUrl(entry: Preview, url: String, hop: Int, approvedHost: String?) {
        if (hop > MAX_HOPS) {
            return fail(entry, "Too many redirects")
        }

        var connection: HttpURLConnection? = null
        try {
            val uri = URI(url)
            val scheme = uri.scheme
            if (!"http".equals(scheme, ignoreCase = true) && !"https".equals(scheme, ignoreCase = true)) {
                return fail(entry, LOAD_FAILED)
            }
            if (!allowed(url, approvedHost)) {
                return if (approvedHost != null) fail(entry, LOAD_FAILED) else block(entry, url, hop)
            }
            connection = uri.toURL().openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.useCaches = true
            connection.instanceFollowRedirects = false
            connection.addRequestProperty("User-Agent", "ChatTweaks Image Previewer")
            connection.addRequestProperty("Accept", "image/*,text/html;q=0.8,*/*;q=0.5")
            if (url.contains("imgur")) {
                connection.addRequestProperty("Referer", "https://imgur.com/")
            }
            connection.readTimeout = 15000
            connection.connectTimeout = 15000

            val code = connection.responseCode
            if (code in 300..<400) {
                val location = connection.getHeaderField("Location")
                if (location.isNullOrEmpty()) {
                    return fail(entry, LOAD_FAILED)
                }
                val target = uri.resolve(location).toString()
                connection.disconnect()
                return loadUrl(entry, target, hop + 1, approvedHost)
            }
            if (code >= 400) {
                return fail(entry, "Server returned $code")
            }

            connection.inputStream.use { stream ->
                val contentType: String? = connection.getHeaderField("Content-Type")
                if (contentType != null && contentType.contains("text/html")) {
                    val imageUrl = findImage(String(stream.readAllBytes(), StandardCharsets.UTF_8))
                        ?: return fail(entry, "No image on that page")
                    val target = uri.resolve(imageUrl).toString()
                    connection.disconnect()
                    return loadUrl(entry, target, hop + 1, approvedHost)
                }

                val body = stream.readAllBytes()
                val image = decode(body)
                    ?: ImageTranscoder.toPng(body)?.let { decode(it) }
                    ?: return fail(entry, "Unsupported image format")
                finish(entry, image)
            }
        } catch (_: IOException) {
            fail(entry, LOAD_FAILED)
        } catch (_: URISyntaxException) {
            fail(entry, LOAD_FAILED)
        } catch (_: IllegalArgumentException) {
            fail(entry, LOAD_FAILED)
        } finally {
            connection?.disconnect()
        }
    }

    private fun findImage(body: String): String? {
        val metaTags = META_TAG_REGEX.matcher(body)
        while (metaTags.find()) {
            val tag = metaTags.group()
            if (!OG_IMAGE_PROPERTY_REGEX.matcher(tag).find()) {
                continue
            }
            val content = value(CONTENT_ATTRIBUTE_REGEX, tag)
            if (content != null) {
                return content
            }
        }
        val imageTags = IMG_TAG_REGEX.matcher(body)
        while (imageTags.find()) {
            val src = value(SRC_ATTRIBUTE_REGEX, imageTags.group())
            if (src != null && !src.startsWith("data:")) {
                return src
            }
        }
        return null
    }

    private fun attribute(name: String): Pattern =
        Pattern.compile("$name\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s\"'>]+))", Pattern.CASE_INSENSITIVE)

    private fun value(pattern: Pattern, tag: String): String? {
        val matcher = pattern.matcher(tag)
        if (!matcher.find()) {
            return null
        }
        for (group in 1..3) {
            val found = matcher.group(group)
            if (!found.isNullOrEmpty()) {
                return found
            }
        }
        return null
    }

    private fun fail(entry: Preview, message: String) {
        entry.failure = message
        entry.state = STATE_FAILED
    }
}
