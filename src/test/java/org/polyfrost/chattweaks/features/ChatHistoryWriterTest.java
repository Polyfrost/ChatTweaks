package org.polyfrost.chattweaks.features;

import net.minecraft.ChatFormatting;
//? if > 1.8.9 {
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
//? if >= 1.21.11
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
//?} else {
/*import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.text.LiteralText;
import net.minecraft.text.ScoreText;
*///?}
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
import java.util.ArrayList;
import java.util.List;

public class ChatHistoryWriterTest {
    private static final long TIME = 1_700_000_000L;
    private static final FileTime OLD = FileTime.fromMillis(1_000_000_000_000L);

    @TempDir
    private Path dir;
    private Path file;
    private ChatHistoryWriter writer;

    @BeforeAll
    public static void setup() {
        //? if > 1.8.9 {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //?}
    }

    @BeforeEach
    public void reset() {
        ChatTweaks.config = new ChatTweaksConfig();
        file = dir.resolve("history.json");
        writer = new ChatHistoryWriter();
    }

    @Test
    public void skipsTheWriteWhenNothingChanged() throws IOException {
        List<ChatHistoryEntry> entries = List.of(entry("a"), ChatHistoryEntry.session(TIME), entry("b"));
        write(file, entries);
        Files.setLastModifiedTime(file, OLD);
        write(file, new ArrayList<>(entries));
        Assertions.assertEquals(OLD, Files.getLastModifiedTime(file));
    }

    @Test
    public void keepsTheFormat() throws IOException {
        write(file, List.of(entry("a <\u272a>"), ChatHistoryEntry.session(TIME)));
        String text = Files.readString(file);
        Assertions.assertTrue(text.startsWith("{\"version\":1,\"entries\":[{\"message\":"), text);
        Assertions.assertTrue(text.endsWith(",\"time\":1700000000},{\"session\":1700000000}]}"), text);
        List<ChatHistoryEntry> restored = read(file);
        Assertions.assertEquals("a <\u272a>", restored.getFirst().message().getString());
        Assertions.assertEquals(TIME, restored.get(1).sessionTime());
    }

    @Test
    public void savesAddedAndRemovedEntries() throws IOException {
        ChatHistoryEntry a = entry("a");
        ChatHistoryEntry b = entry("b");
        ChatHistoryEntry c = entry("c");
        assertSaved(List.of(a, b));
        assertSaved(List.of(a, b, c));
        assertSaved(List.of(a, c));
        assertSaved(List.of(c, a));
        assertSaved(List.of(c, ChatHistoryEntry.session(TIME), a));
        assertSaved(List.of(c, ChatHistoryEntry.session(TIME + 1), a));
        assertSaved(List.of());
        assertSaved(List.of(a));
    }

    @Test
    public void savesChangedTimeAndCount() throws IOException {
        ChatHistoryEntry entry = entry("a");
        assertSaved(List.of(entry));
        ((MessageMeta) entry.message()).chattweaks$setCount(3);
        assertSaved(List.of(entry));
        ((MessageMeta) entry.message()).chattweaks$setTime(TIME + 9);
        assertSaved(List.of(entry));
    }

    @Test
    public void savesMessagesEditedInPlace() throws IOException {
        //? if > 1.8.9 {
        MutableComponent message = Component.literal("a").append(Component.literal("b"));
        MutableComponent child = (MutableComponent) message.getSiblings().getFirst();
        MutableComponent arg = Component.literal("arg");
        List<Runnable> edits = List.of(
                () -> child.append("c"),
                () -> child.withStyle(ChatFormatting.RED),
                () -> child.withStyle(ChatHistoryWriterTest::uniformFont),
                () -> message.append(Component.translatable("%s", arg)),
                () -> arg.withStyle(ChatHistoryWriterTest::uniformFont),
                () -> message.getSiblings().set(0, Component.literal("d")));
        //?} else {
        /*Component message = new LiteralText("a").append(new LiteralText("b"));
        Component child = message.getSiblings().getFirst();
        Component arg = new LiteralText("arg");
        Component hover = new LiteralText("hover");
        ScoreText score = new ScoreText("Steve", "kills");
        List<Runnable> edits = List.of(
                () -> child.append(score),
                () -> score.setValue("7"),
                () -> child.append(new LiteralText("c")),
                () -> child.getStyle().setColor(ChatFormatting.RED),
                () -> child.getStyle().setBold(false),
                () -> message.append(new TranslatableContents("%s", arg)),
                () -> arg.getStyle().setItalic(true),
                () -> child.setStyle(new Style().setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover))),
                () -> hover.append(new LiteralText("more")),
                () -> message.getSiblings().set(0, new LiteralText("d")));
        *///?}
        List<ChatHistoryEntry> entries = List.of(ChatHistoryEntry.message(message));
        assertSaved(entries);
        for (Runnable edit : edits) {
            String before = Files.readString(file);
            edit.run();
            assertSaved(entries);
            Assertions.assertNotEquals(before, Files.readString(file));
        }
    }

    @Test
    public void writesEachFileAfterSwitching() throws IOException {
        List<ChatHistoryEntry> entries = List.of(entry("a"));
        Path other = dir.resolve("other").resolve("history.json");
        write(file, entries);
        write(other, entries);
        Assertions.assertEquals(Files.readString(file), Files.readString(other));
        write(file, List.of());
        Assertions.assertNotEquals(Files.readString(file), Files.readString(other));
    }

    @Test
    public void writesAgainWhenTheFileIsGone() throws IOException {
        List<ChatHistoryEntry> entries = List.of(entry("a"));
        write(file, entries);
        Files.delete(file);
        write(file, entries);
        Assertions.assertEquals(1, read(file).size());
    }

    @Test
    public void retriesAfterAFailedWrite() throws IOException {
        List<ChatHistoryEntry> entries = List.of(entry("a"));
        Path temp = dir.resolve("history.json.tmp");
        Files.createDirectory(temp);
        Assertions.assertThrows(IOException.class, () -> write(file, entries));
        Files.delete(temp);
        write(file, entries);
        Assertions.assertEquals(1, read(file).size());
    }

    //? if > 1.8.9 {
    @Test
    public void encodesAgainWithOtherRegistries() throws IOException {
        List<ChatHistoryEntry> entries = List.of(entry("a"));
        CountingOps first = new CountingOps();
        CountingOps second = new CountingOps();
        writer.write(file, entries, first);
        int once = first.strings;
        Assertions.assertTrue(once > 0);
        writer.write(file, entries, first);
        Assertions.assertEquals(once, first.strings);
        writer.write(file, entries, second);
        Assertions.assertEquals(once, second.strings);
    }

    private static Style uniformFont(Style style) {
        Identifier font = Identifier.withDefaultNamespace("uniform");
        //~ if <1.21.11 'new FontDescription.Resource(font)' -> 'font'
        return style.withFont(new FontDescription.Resource(font));
    }

    private static final class CountingOps extends JsonOps {
        private int strings;

        private CountingOps() {
            super(false);
        }

        @Override
        public JsonElement createString(String value) {
            strings++;
            return super.createString(value);
        }
    }
    //?}

    private void assertSaved(List<ChatHistoryEntry> entries) throws IOException {
        write(file, entries);
        Path fresh = dir.resolve("fresh.json");
        //~ if =1.8.9 'entries, JsonOps.INSTANCE' -> 'entries'
        new ChatHistoryWriter().write(fresh, entries, JsonOps.INSTANCE);
        Assertions.assertEquals(Files.readString(fresh), Files.readString(file));
    }

    private void write(Path target, List<ChatHistoryEntry> entries) throws IOException {
        //~ if =1.8.9 'entries, JsonOps.INSTANCE' -> 'entries'
        writer.write(target, entries, JsonOps.INSTANCE);
    }

    private static List<ChatHistoryEntry> read(Path source) {
        //~ if =1.8.9 'source, JsonOps.INSTANCE' -> 'source'
        return ChatHistoryStorage.read(source, JsonOps.INSTANCE);
    }

    private static ChatHistoryEntry entry(String text) {
        //~ if =1.8.9 'Component.literal(' -> 'new LiteralText('
        Component message = Component.literal(text);
        ((MessageMeta) message).chattweaks$setTime(TIME);
        ((MessageMeta) message).chattweaks$setCount(1);
        return ChatHistoryEntry.message(message);
    }
}
