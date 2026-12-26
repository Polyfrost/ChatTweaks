package org.polyfrost.chattweaks.features

//? if > 1.8.9 {
import com.mojang.serialization.JsonOps
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
//?} else
//import net.minecraft.text.LiteralText
import net.minecraft.network.chat.Component
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assumptions.assumeFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.polyfrost.chattweaks.ChatTweaks
import org.polyfrost.chattweaks.util.MessageMeta
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.FileTime

class StoredMessageTest {
    @field:TempDir
    var dir: Path = Path.of("")

    @BeforeEach
    fun setup() {
        //? if > 1.8.9 {
        SharedConstants.tryDetectVersion()
        Bootstrap.bootStrap()
        //?}
        ChatTweaks.config.timestamps = false
    }

    @Test
    fun savesTimeAndCountBesideTheMessage() {
        val file = dir.resolve("history.json")
        val entries = listOf(
            ChatHistoryEntry.message(message("Party > Steve: hi", TIME, 1)),
            ChatHistoryEntry.message(message("Steve joined the party.", TIME + 5, 3)),
        )
        write(file, entries)
        // twice because restored messages are saved again
        write(file, read(file))

        val restored = read(file)
        assertEquals(2, restored.size)
        assertMessage(restored[0], "Party > Steve: hi", TIME, 1)
        assertMessage(restored[1], "Steve joined the party.", TIME + 5, 3)
    }

    @Test
    fun skipsTheWriteWhenNothingChanged() {
        val file = dir.resolve("history.json")
        val old = FileTime.fromMillis(TIME)
        val first = message("first", TIME, 1)
        write(file, listOf(ChatHistoryEntry.message(first)))
        Files.setLastModifiedTime(file, old)
        write(file, listOf(ChatHistoryEntry.message(first)))
        assertEquals(old, Files.getLastModifiedTime(file))

        (first as MessageMeta).`chattweaks$setCount`(2)
        write(file, listOf(ChatHistoryEntry.message(first)))
        assertMessage(read(file).first(), "first", TIME, 2)

        // equal by value but a new component, which may differ in fields left out of equals
        Files.setLastModifiedTime(file, old)
        write(file, listOf(ChatHistoryEntry.message(message("first", TIME, 2))))
        assertNotEquals(old, Files.getLastModifiedTime(file))

        write(file, listOf(ChatHistoryEntry.message(first), ChatHistoryEntry.session(TIME)))
        assertEquals(2, read(file).size)

        Files.delete(file)
        write(file, listOf(ChatHistoryEntry.message(first), ChatHistoryEntry.session(TIME)))
        assertEquals(2, read(file).size)
    }

    @Test
    fun drawsOldHistoryAsSaved() {
        val file = dir.resolve("history.json")
        Files.writeString(file, """{"version":1,"entries":[{"message":{"text":"[12:34] Party > Steve: hi (3)"},"count":3}]}""")
        write(file, read(file))

        val restored = read(file)
        assertMessage(restored[0], "[12:34] Party > Steve: hi (3)", 0L, 0)
        val old = checkNotNull(restored[0].message)
        ChatTweaks.config.timestamps = true
        assertSame(old, MessageDecorator.decorate(old, old))
    }

    @Test
    fun backsUpAnUnreadableHistoryBeforeReplacingIt() {
        val file = dir.resolve("history.json")
        // no backup may replace an older one
        val broken = listOf(
            """{"version":1,"entries":[{"mess""",
            """{"version":99,"entries":[]}""",
            "",
            "[]",
            """{"version":1}""",
            """{"version":1,"entries":[{"message":{"unknown":"format"}},{"session":1700000000}]}""",
        )
        for ((index, content) in broken.withIndex()) {
            Files.writeString(file, content)
            assertEquals(0, read(file).size)
            write(file, listOf(ChatHistoryEntry.message(message("new $index", TIME, 1))))
        }
        assertEquals(broken, (1..broken.size).map { Files.readString(dir.resolve("history.broken-$it.json")) })
        assertMessage(read(file).single(), "new ${broken.lastIndex}", TIME, 1)
    }

    @Test
    fun reportsAnUnreadableHistoryThatCantBeBackedUp() {
        val file = dir.resolve("history.json")
        Files.writeString(file, "{")
        dir.toFile().setWritable(false)
        try {
            assumeFalse(Files.isWritable(dir))
            assertNull(readOrNull(file))
            // without access to the folder, the file looks like it doesn't exist
            dir.toFile().setExecutable(false)
            assertNull(readOrNull(file))
        } finally {
            dir.toFile().setExecutable(true)
            dir.toFile().setWritable(true)
        }
        assertEquals("{", Files.readString(file))
    }

    @Test
    fun addsCounterWithoutChangingTheMessage() {
        val message = message("Steve joined the party.", TIME, 3)
        assertEquals("Steve joined the party. (3)", MessageDecorator.decorate(message, message).string)
        assertEquals("Steve joined the party.", message.string)
        assertEquals("restyled (3)", MessageDecorator.decorate(text("restyled"), message).string)
    }

    private fun assertMessage(entry: ChatHistoryEntry, text: String, time: Long, count: Int) {
        val message = checkNotNull(entry.message)
        val meta = message as MessageMeta
        assertEquals(text, message.string)
        assertEquals(time, meta.`chattweaks$getTime`())
        assertEquals(count, meta.`chattweaks$getCount`())
    }

    private fun read(file: Path): List<ChatHistoryEntry> = checkNotNull(readOrNull(file))

    private fun readOrNull(file: Path): List<ChatHistoryEntry>? {
        //~ if =1.8.9 'file, JsonOps.INSTANCE' -> 'file'
        return ChatHistoryStorage.read(file, JsonOps.INSTANCE)
    }

    private fun write(file: Path, entries: List<ChatHistoryEntry>) {
        //~ if =1.8.9 'entries, JsonOps.INSTANCE' -> 'entries'
        ChatHistoryStorage.write(file, entries, JsonOps.INSTANCE)
    }

    private fun message(text: String, time: Long, count: Int): Component {
        val message = text(text)
        (message as MessageMeta).`chattweaks$setTime`(time)
        message.`chattweaks$setCount`(count)
        return message
    }

    private fun text(text: String): Component {
        //~ if =1.8.9 'Component.literal(' -> 'LiteralText('
        return Component.literal(text)
    }

    private companion object {
        const val TIME = 1_700_000_000L
    }
}
