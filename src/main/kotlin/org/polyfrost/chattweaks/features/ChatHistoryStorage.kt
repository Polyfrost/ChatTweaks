package org.polyfrost.chattweaks.features

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.stream.JsonWriter
//? if > 1.8.9 {
import com.mojang.serialization.DynamicOps
import net.minecraft.network.chat.ComponentSerialization
//?} else
//import com.google.gson.JsonParseException
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.network.chat.Component
import org.polyfrost.chattweaks.ChatTweaks
import org.polyfrost.chattweaks.util.MessageMeta
import org.slf4j.LoggerFactory
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.HexFormat
import java.util.UUID
import java.util.regex.Pattern

object ChatHistoryStorage {
    private val LOGGER = LoggerFactory.getLogger(ChatHistoryStorage::class.java)
    private val GSON = Gson()
    private const val FORMAT = 1
    private const val MAX_NAME_LENGTH = 48
    private val UNSAFE = Pattern.compile("[^a-z0-9._-]+")

    private var writtenFile: Path? = null
    private var written = emptyList<ChatHistoryEntry>()

    fun fileFor(user: UUID, serverKey: String): Path {
        val name = UNSAFE.matcher(serverKey.lowercase()).replaceAll("_").take(MAX_NAME_LENGTH)
        return FabricLoader.getInstance().gameDir
            .resolve(ChatTweaks.ID)
            .resolve("chat-history")
            .resolve(user.toString())
            .resolve("$name-${digest(serverKey)}.json")
    }

    private fun digest(serverKey: String): String =
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(serverKey.toByteArray()), 0, 4)

    //? if > 1.8.9 {
    fun read(file: Path, ops: DynamicOps<JsonElement>): List<ChatHistoryEntry> {
    //?} else
    //fun read(file: Path): List<ChatHistoryEntry> {
        if (!Files.isRegularFile(file)) {
            return emptyList()
        }
        try {
            val root = Files.newBufferedReader(file).use { JsonParser.parseReader(it) }
            if (!root.isJsonObject) {
                return emptyList()
            }
            val content = root.asJsonObject
            if (!content.has("version") || content.get("version").asInt > FORMAT) {
                LOGGER.warn("Ignoring chat history {} written by a newer version of ChatTweaks", file)
                return emptyList()
            }
            val entries = content.get("entries")
            if (entries == null || !entries.isJsonArray) {
                return emptyList()
            }

            val out = ArrayList<ChatHistoryEntry>()
            for (element in entries.asJsonArray) {
                if (!element.isJsonObject) {
                    continue
                }
                val entry = element.asJsonObject
                val session = entry.get("session")
                if (session != null && session.isJsonPrimitive) {
                    out.add(ChatHistoryEntry.session(session.asLong))
                    continue
                }
                val message = entry.get("message") ?: continue
                //? if > 1.8.9 {
                val component = ComponentSerialization.CODEC.parse(ops, message).result().orElse(null)
                //?} else {
                /*val component = try {
                    Component.Serializer.fromJson(message.toString())
                } catch (_: JsonParseException) {
                    // skip entries that are no longer valid components
                    null
                }
                *///?}
                if (component != null) {
                    out.add(restored(component, entry))
                }
            }
            return out
        } catch (e: Exception) {
            LOGGER.error("Failed to read chat history from {}", file, e)
            return emptyList()
        }
    }

    //? if > 1.8.9 {
    fun write(file: Path, entries: List<ChatHistoryEntry>, ops: DynamicOps<JsonElement>) {
    //?} else
    //fun write(file: Path, entries: List<ChatHistoryEntry>) {
        if (file == writtenFile && unchanged(entries) && Files.isRegularFile(file)) {
            return
        }
        Files.createDirectories(file.parent)
        val temp = file.resolveSibling("${file.fileName}.tmp")

        JsonWriter(Files.newBufferedWriter(temp)).use { writer ->
            writer.beginObject()
            writer.name("version").value(FORMAT.toLong())
            writer.name("entries").beginArray()
            for (entry in entries) {
                val component = entry.message
                if (component == null) {
                    writer.beginObject().name("session").value(entry.sessionTime).endObject()
                    continue
                }
                val meta = component as? MessageMeta
                var json = meta?.`chattweaks$getJson`()
                if (json == null) {
                    //? if > 1.8.9 {
                    json = ComponentSerialization.CODEC.encodeStart(ops, component).result().map(GSON::toJson).orElse(null) ?: continue
                    //?} else
                    //json = Component.Serializer.toJson(component)
                    meta?.`chattweaks$setJson`(json)
                }
                writer.beginObject().name("message").jsonValue(json)
                if (entry.time != 0L) {
                    writer.name("time").value(entry.time)
                    if (entry.count > 1) {
                        writer.name("count").value(entry.count.toLong())
                    }
                }
                writer.endObject()
            }
            writer.endArray()
            writer.endObject()
        }

        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING)
        }
        writtenFile = file
        written = entries
    }

    private fun unchanged(entries: List<ChatHistoryEntry>): Boolean {
        if (entries.size != written.size) {
            return false
        }
        for (i in entries.indices) {
            val entry = entries[i]
            val old = written[i]
            if (entry.message !== old.message || entry != old) {
                return false
            }
        }
        return true
    }

    // entries without a time were saved with the timestamp and counter already in the message
    private fun restored(message: Component, entry: JsonObject): ChatHistoryEntry {
        if (message is MessageMeta) {
            message.`chattweaks$setJson`(GSON.toJson(entry.get("message")))
            if (entry.has("time")) {
                message.`chattweaks$setTime`(entry.get("time").asLong)
                message.`chattweaks$setCount`(if (entry.has("count")) entry.get("count").asInt else 1)
            }
        }
        return ChatHistoryEntry.message(message)
    }
}
