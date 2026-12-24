package org.polyfrost.chattweaks.features;

//? if > 1.8.9 {
import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
//?} else
//import net.minecraft.text.LiteralText;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.config.ChatTweaksConfig;
import org.polyfrost.chattweaks.util.MessageMeta;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;

public class StoredMessageTest {
    private static final long TIME = 1_700_000_000L;

    @TempDir
    private Path dir;

    @BeforeAll
    public static void setup() {
        //? if > 1.8.9 {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //?}
    }

    @BeforeEach
    public void resetConfig() {
        ChatTweaks.config = new ChatTweaksConfig();
        ChatTweaks.config.timestamps = false;
    }

    @Test
    public void savesTimeAndCountBesideTheMessage() throws IOException {
        Path file = dir.resolve("history.json");
        List<ChatHistoryEntry> entries = List.of(
                ChatHistoryEntry.message(message("Party > Steve: hi", TIME, 1)),
                ChatHistoryEntry.message(message("Steve joined the party.", TIME + 5, 3))
        );
        write(file, entries);
        // twice because restored messages are saved again
        write(file, read(file));

        List<ChatHistoryEntry> restored = read(file);
        Assertions.assertEquals(2, restored.size());
        assertMessage(restored.get(0), "Party > Steve: hi", TIME, 1);
        assertMessage(restored.get(1), "Steve joined the party.", TIME + 5, 3);
    }

    @Test
    public void skipsTheWriteWhenNothingChanged() throws IOException {
        Path file = dir.resolve("history.json");
        FileTime old = FileTime.fromMillis(TIME);
        Component first = message("first", TIME, 1);
        write(file, List.of(ChatHistoryEntry.message(first)));
        Files.setLastModifiedTime(file, old);
        write(file, List.of(ChatHistoryEntry.message(first)));
        Assertions.assertEquals(old, Files.getLastModifiedTime(file));

        ((MessageMeta) first).chattweaks$setCount(2);
        write(file, List.of(ChatHistoryEntry.message(first)));
        assertMessage(read(file).getFirst(), "first", TIME, 2);

        // equal by value but a new component, which may differ in fields left out of equals
        Files.setLastModifiedTime(file, old);
        write(file, List.of(ChatHistoryEntry.message(message("first", TIME, 2))));
        Assertions.assertNotEquals(old, Files.getLastModifiedTime(file));

        write(file, List.of(ChatHistoryEntry.message(first), ChatHistoryEntry.session(TIME)));
        Assertions.assertEquals(2, read(file).size());

        Files.delete(file);
        write(file, List.of(ChatHistoryEntry.message(first), ChatHistoryEntry.session(TIME)));
        Assertions.assertEquals(2, read(file).size());
    }

    @Test
    public void drawsOldHistoryAsSaved() throws IOException {
        Path file = dir.resolve("history.json");
        Files.writeString(file, "{\"version\":1,\"entries\":[{\"message\":{\"text\":\"[12:34] Party > Steve: hi (3)\"},\"count\":3}]}");
        write(file, read(file));

        List<ChatHistoryEntry> restored = read(file);
        assertMessage(restored.getFirst(), "[12:34] Party > Steve: hi (3)", 0L, 0);
        Component old = restored.getFirst().message();
        ChatTweaks.config.timestamps = true;
        Assertions.assertSame(old, MessageDecorator.decorate(old, old));
    }

    @Test
    public void addsCounterWithoutChangingTheMessage() {
        Component message = message("Steve joined the party.", TIME, 3);
        Assertions.assertEquals("Steve joined the party. (3)", MessageDecorator.decorate(message, message).getString());
        Assertions.assertEquals("Steve joined the party.", message.getString());
        Assertions.assertEquals("restyled (3)", MessageDecorator.decorate(text("restyled"), message).getString());
    }

    private static void assertMessage(ChatHistoryEntry entry, String text, long time, int count) {
        MessageMeta meta = (MessageMeta) entry.message();
        Assertions.assertEquals(text, entry.message().getString());
        Assertions.assertEquals(time, meta.chattweaks$getTime());
        Assertions.assertEquals(count, meta.chattweaks$getCount());
    }

    private static List<ChatHistoryEntry> read(Path file) {
        //~ if =1.8.9 'file, JsonOps.INSTANCE' -> 'file'
        return ChatHistoryStorage.read(file, JsonOps.INSTANCE);
    }

    private static void write(Path file, List<ChatHistoryEntry> entries) throws IOException {
        //~ if =1.8.9 'entries, JsonOps.INSTANCE' -> 'entries'
        ChatHistoryStorage.write(file, entries, JsonOps.INSTANCE);
    }

    private static Component message(String text, long time, int count) {
        Component message = text(text);
        ((MessageMeta) message).chattweaks$setTime(time);
        ((MessageMeta) message).chattweaks$setCount(count);
        return message;
    }

    private static Component text(String text) {
        //~ if =1.8.9 'Component.literal(' -> 'new LiteralText('
        return Component.literal(text);
    }
}
