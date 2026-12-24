package org.polyfrost.chattweaks.features;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonWriter;
import net.fabricmc.loader.api.FabricLoader;
//? if > 1.8.9 {
import com.mojang.serialization.DynamicOps;
import net.minecraft.network.chat.ComponentSerialization;
//?} else
//import com.google.gson.JsonParseException;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.MessageMeta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

public final class ChatHistoryStorage {
    private static final Logger LOGGER = LoggerFactory.getLogger(ChatHistoryStorage.class);
    private static final Gson GSON = new Gson();
    private static final int FORMAT = 1;
    private static final int MAX_NAME_LENGTH = 48;
    private static final Pattern UNSAFE = Pattern.compile("[^a-z0-9._-]+");

    @Nullable
    private static Path writtenFile;
    private static List<ChatHistoryEntry> written = List.of();

    private ChatHistoryStorage() {
    }

    public static Path fileFor(UUID user, String serverKey) {
        String name = UNSAFE.matcher(serverKey.toLowerCase(Locale.ROOT)).replaceAll("_");
        if (name.length() > MAX_NAME_LENGTH) {
            name = name.substring(0, MAX_NAME_LENGTH);
        }
        return FabricLoader.getInstance().getGameDir()
                .resolve(ChatTweaks.ID)
                .resolve("chat-history")
                .resolve(user.toString())
                .resolve(name + "-" + digest(serverKey) + ".json");
    }

    private static String digest(String serverKey) {
        byte[] hash;
        try {
            hash = MessageDigest.getInstance("SHA-1").digest(serverKey.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 is required of every Java platform", e);
        }
        StringBuilder out = new StringBuilder(8);
        for (int i = 0; i < 4; i++) {
            out.append(String.format("%02x", hash[i]));
        }
        return out.toString();
    }

    //? if > 1.8.9 {
    public static List<ChatHistoryEntry> read(Path file, DynamicOps<JsonElement> ops) {
    //?} else
    //public static List<ChatHistoryEntry> read(Path file) {
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonObject()) {
                return List.of();
            }
            JsonObject object = root.getAsJsonObject();
            if (!object.has("version") || object.get("version").getAsInt() > FORMAT) {
                LOGGER.warn("Ignoring chat history {} written by a newer version of ChatTweaks", file);
                return List.of();
            }
            JsonElement entries = object.get("entries");
            if (entries == null || !entries.isJsonArray()) {
                return List.of();
            }

            List<ChatHistoryEntry> out = new ArrayList<>();
            for (JsonElement element : entries.getAsJsonArray()) {
                if (!element.isJsonObject()) {
                    continue;
                }
                JsonObject entry = element.getAsJsonObject();
                JsonElement session = entry.get("session");
                if (session != null && session.isJsonPrimitive()) {
                    out.add(ChatHistoryEntry.session(session.getAsLong()));
                    continue;
                }
                JsonElement message = entry.get("message");
                if (message == null) {
                    continue;
                }
                //? if > 1.8.9 {
                ComponentSerialization.CODEC.parse(ops, message)
                        .result()
                        .ifPresent(component -> out.add(restored(component, entry)));
                //?} else {
                /*try {
                    Component component = Component.Serializer.fromJson(message.toString());
                    if (component != null) {
                        out.add(restored(component, entry));
                    }
                } catch (JsonParseException ignored) {
                }
                *///?}
            }
            return out;
        } catch (Exception e) {
            LOGGER.error("Failed to read chat history from {}", file, e);
            return List.of();
        }
    }

    //? if > 1.8.9 {
    public static void write(Path file, List<ChatHistoryEntry> entries, DynamicOps<JsonElement> ops) throws IOException {
    //?} else
    //public static void write(Path file, List<ChatHistoryEntry> entries) throws IOException {
        if (file.equals(writtenFile) && unchanged(entries) && Files.isRegularFile(file)) {
            return;
        }
        Files.createDirectories(file.getParent());
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");

        try (JsonWriter writer = new JsonWriter(Files.newBufferedWriter(temp, StandardCharsets.UTF_8))) {
            writer.beginObject();
            writer.name("version").value(FORMAT);
            writer.name("entries").beginArray();
            for (ChatHistoryEntry entry : entries) {
                if (entry.isSession()) {
                    writer.beginObject().name("session").value(entry.sessionTime()).endObject();
                    continue;
                }
                //? if > 1.8.9 {
                JsonElement message = ComponentSerialization.CODEC.encodeStart(ops, entry.message())
                        .result()
                        .orElse(null);
                //?} else
                //JsonElement message = JsonParser.parseString(Component.Serializer.toJson(entry.message()));
                if (message == null) {
                    continue;
                }
                writer.beginObject().name("message");
                GSON.toJson(message, writer);
                if (entry.time() != 0L) {
                    writer.name("time").value(entry.time());
                    if (entry.count() > 1) {
                        writer.name("count").value(entry.count());
                    }
                }
                writer.endObject();
            }
            writer.endArray();
            writer.endObject();
        }

        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
        writtenFile = file;
        written = entries;
    }

    // by reference too: some components leave saved fields out of equals, like the 1.8.9 score value
    private static boolean unchanged(List<ChatHistoryEntry> entries) {
        if (entries.size() != written.size()) {
            return false;
        }
        for (int i = 0; i < entries.size(); i++) {
            ChatHistoryEntry entry = entries.get(i);
            ChatHistoryEntry old = written.get(i);
            if (entry.message() != old.message() || !entry.equals(old)) {
                return false;
            }
        }
        return true;
    }

    // entries without a time were saved with the timestamp and counter already in the message
    private static ChatHistoryEntry restored(Component message, JsonObject entry) {
        if (message instanceof MessageMeta meta && entry.has("time")) {
            meta.chattweaks$setTime(entry.get("time").getAsLong());
            meta.chattweaks$setCount(entry.has("count") ? entry.get("count").getAsInt() : 1);
        }
        return ChatHistoryEntry.message(message);
    }
}
