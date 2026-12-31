package org.polyfrost.chattweaks.features

//? if > 1.8.9 {
import com.google.gson.JsonElement
import com.mojang.serialization.DynamicOps
import com.mojang.serialization.JsonOps
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.minecraft.resources.RegistryOps
import net.minecraft.world.level.storage.LevelResource
//?} else {
/*import net.minecraft.text.LiteralText
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.oneconfig.api.event.v1.events.ServerJoinEvent
import org.polyfrost.oneconfig.api.event.v1.events.ShutdownEvent
import org.polyfrost.oneconfig.api.event.v1.events.TickEvent
*///?}
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.network.Connection
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import org.polyfrost.chattweaks.ChatTweaks
import org.polyfrost.chattweaks.util.ChatCompat
import org.slf4j.LoggerFactory
import java.lang.ref.WeakReference
import java.nio.file.Path
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

object ChatHistory {
    private val LOGGER = LoggerFactory.getLogger(ChatHistory::class.java)
    private val MARKER_TIME = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
    private const val MARKER_RULE_LENGTH = 12
    private const val DEFAULT_PORT_SUFFIX = ":25565"
    private const val SHUTDOWN_TIMEOUT_SECONDS = 5L

    private val IO = Executors.newSingleThreadExecutor { task ->
        Thread(task, "ChatTweaks Chat History").apply { isDaemon = true }
    }
    private val WRITING = AtomicBoolean()

    private var lastConnection: WeakReference<Connection>? = null

    // the file whose messages chat shows, or null until they have loaded
    private var loadedFile: Path? = null
    private var activeFile: Path? = null
    private var pausedFile: Path? = null
    private var clearedAfterSession = false

    //? if > 1.8.9
    private var activeOps: DynamicOps<JsonElement>? = null
    private var lastSave = 0L

    fun init() {
        //? if > 1.8.9 {
        ClientPlayConnectionEvents.JOIN.register { handler, _, client -> onJoin(handler, client) }
        ClientTickEvents.END_CLIENT_TICK.register { onTick() }
        ClientLifecycleEvents.CLIENT_STOPPING.register { onStopping() }
        //?} else {
        /*EventManager.register(ServerJoinEvent::class.java, Runnable { onJoin(Minecraft.getInstance().connection, Minecraft.getInstance()) })
        EventManager.register(TickEvent.End::class.java, Runnable { onTick() })
        EventManager.register(ShutdownEvent::class.java, Runnable { onStopping() })
        *///?}
    }

    @JvmStatic
    fun onDisconnected() {
        pausedFile = null
        if (activeFile == null) {
            return
        }
        save()
        activeFile = null
    }

    @JvmStatic
    fun onCleared() {
        // a player can also clear chat during a session
        if (activeFile == null && pausedFile == null) {
            clearedAfterSession = true
        }
    }

    private fun onJoin(handler: ClientPacketListener, client: Minecraft) {
        val connection = handler.connection
        val reconnected = lastConnection?.refersTo(connection) != true
        lastConnection = null
        pausedFile = null
        // when a proxy switches servers, the game puts the chat it cleared back
        if (reconnected && clearedAfterSession) {
            loadedFile = null
        }
        clearedAfterSession = false

        val key = if (ChatTweaks.config.modEnabled && ChatTweaks.config.saveChatHistory) serverKey(client) else null
        val user = client.user.profileId
        if (key == null || user == null) {
            activeFile = null
            // what arrives from now on belongs to no file, even if chat still shows an older session
            loadedFile = null
            return
        }

        val file = ChatHistoryStorage.fileFor(user, key)
        // proxies can log in again on the same connection before the history has loaded
        val loading = !reconnected && loadedFile == null
        lastConnection = WeakReference(connection)
        activeFile = file
        //? if > 1.8.9 {
        val ops = RegistryOps.create(JsonOps.INSTANCE, handler.registryAccess())
        activeOps = ops
        //?}
        lastSave = System.currentTimeMillis()

        val chat = ChatCompat.getChat()
        val alreadyShown = file == loadedFile && !chat.`chattweaks$isEmpty`()
        if (alreadyShown && !reconnected) {
            return
        }

        val sessionTime = if (reconnected || loading) Instant.now().epochSecond else 0L
        if (alreadyShown) {
            chat.`chattweaks$beginSession`(null, sessionTime)
            return
        }

        loadedFile = null
        if (!loading) {
            chat.`chattweaks$clear`()
        }
        IO.execute {
            //~ if =1.8.9 'read(file, ops)' -> 'read(file)'
            val entries = ChatHistoryStorage.read(file, ops) ?: return@execute
            client.execute {
                // joining again while it loads reads the same history twice
                if (file == activeFile && loadedFile == null) {
                    loadedFile = file
                    ChatCompat.getChat().`chattweaks$beginSession`(entries, sessionTime)
                }
            }
        }
    }

    private fun onTick() {
        val saving = ChatTweaks.config.modEnabled && ChatTweaks.config.saveChatHistory
        if (activeFile == null) {
            if (pausedFile == null || !saving) {
                return
            }
            activeFile = pausedFile
            pausedFile = null
            lastSave = System.currentTimeMillis()
        }
        if (!saving) {
            save()
            pausedFile = activeFile
            activeFile = null
            return
        }
        val interval = maxOf(5, minOf(60, ChatTweaks.config.saveChatHistoryInterval)) * 1000L
        val now = System.currentTimeMillis()
        if (now - lastSave < interval || WRITING.get()) {
            return
        }
        lastSave = now
        save()
    }

    private fun onStopping() {
        pausedFile = null
        if (activeFile != null) {
            save()
            activeFile = null
        }
        IO.shutdown()
        try {
            if (!IO.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                LOGGER.warn("Timed out waiting for the chat history to be written")
            }
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }

    private fun save() {
        val file = activeFile ?: return
        // chat doesn't have the saved messages yet, so writing it would drop them
        if (file != loadedFile) return
        //? if > 1.8.9
        val ops = activeOps ?: return
        val entries = ChatCompat.getChat().`chattweaks$captureHistory`()
        WRITING.set(true)
        IO.execute {
            try {
                //~ if =1.8.9 'write(file, entries, ops)' -> 'write(file, entries)'
                ChatHistoryStorage.write(file, entries, ops)
            } catch (e: Exception) {
                LOGGER.error("Failed to write chat history to {}", file, e)
            } finally {
                WRITING.set(false)
            }
        }
    }

    private fun serverKey(client: Minecraft): String? {
        val address: String? = client.currentServer?.ip
        if (!address.isNullOrBlank()) {
            return address.trim { it <= ' ' }.lowercase().removeSuffix(DEFAULT_PORT_SUFFIX)
        }
        val singleplayer = client.singleplayerServer ?: return null
        //? if > 1.8.9 {
        val world = singleplayer.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().fileName ?: return null
        //?} else
        //val world = Path.of(singleplayer.worldSaveName ?: return null)
        return "singleplayer/$world"
    }

    @JvmStatic
    fun sessionMarker(sessionTime: Long): Component {
        val stamp = MARKER_TIME
            .withLocale(Locale.getDefault(Locale.Category.FORMAT))
            .withZone(ZoneId.systemDefault())
            .format(Instant.ofEpochSecond(sessionTime))
        val spaces = " ".repeat(MARKER_RULE_LENGTH)
        //? if > 1.8.9 {
        val rule = Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withStrikethrough(true)
        return Component.empty()
            .append(Component.literal(spaces).withStyle(rule))
            .append(Component.literal(" $stamp ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(spaces).withStyle(rule))
        //?} else {
        /*return LiteralText("")
            .append(LiteralText(spaces).setStyle(Style().setColor(ChatFormatting.DARK_GRAY).setStrikethrough(true)))
            .append(LiteralText(" $stamp ").setStyle(Style().setColor(ChatFormatting.GRAY)))
            .append(LiteralText(spaces).setStyle(Style().setColor(ChatFormatting.DARK_GRAY).setStrikethrough(true)))
        *///?}
    }
}
