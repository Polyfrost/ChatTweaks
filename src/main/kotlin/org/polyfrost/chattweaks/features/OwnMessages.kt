package org.polyfrost.chattweaks.features

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.contents.TranslatableContents
import org.polyfrost.chattweaks.util.ChatUtils
import java.util.regex.Pattern

// Chatting's OwnMessages follows the same rules for its highlight, so change both together
internal object OwnMessages {
    // the repeated groups are possessive (*+) so a long run of tags or spaces cannot overflow the stack or stall
    private val OUTGOING_WHISPER = Pattern.compile("^(?:To (?:\\[[^]]+] )?\\w{1,16}: |You whisper to |\\[me -> )")
    val INCOMING_WHISPER: Pattern = Pattern.compile("^\\[(?:\\[[^]]+] *)*+[^:]+ -> me] ")
    private val ANGLE_SENDER = Pattern.compile("^(?:\\[[^]]+] *)*+<([^>]+)> ")
    private val EMOTE_SENDER = Pattern.compile("^\\* ((?:\\[[^]]+] *)*+[^\\w\\s\\[]*\\w{1,16}) ")

    // "Guild > [MVP+] ~Steve ★ [GM]: "
    val SENDER: Pattern = Pattern.compile(
        "^(?:From |[\\w-]+ ?[>»] )?(?:\\[[^]]+] *|[^\\w\\s\\[][^\\w\\s]* )*+[^\\w\\s\\[]*(\\w{1,16})\\s*+[^\\w\\s\\[:»]*(?:\\s*+\\[[^]]*])*+\\s*+: ",
    )

    // the first and last word before the separator, as in "GOLD Steve: " and "Steve BEDFIGHT MASTER: "
    val OUTER_WORDS: Pattern = Pattern.compile(
        "^(?:\\[[^]]*]|[^\\w\\[:».,!?'\\n]|[:»](?! ))*+(\\w*+)(?:\\[[^]]*]|(\\w++)|[^\\w\\[:».,!?'\\n]|[:»](?! ))*+(?:: |» )",
    )

    fun isOwn(message: Component, name: String): Boolean {
        //~ if =1.8.9 'message.contents' -> 'message'
        val contents = message.contents
        if (contents is TranslatableContents) {
            if (contents.key == "commands.message.display.outgoing") {
                return true
            }
            val senderIndex = senderIndex(contents.key)
            val args = contents.args
            if (senderIndex >= 0 && args.size > senderIndex) {
                val sender = args[senderIndex]
                // team prefixes and nicknames change the text, but vanilla keeps the username in the insertion
                val insertion = (sender as? Component)?.style?.insertion
                if (insertion != null) {
                    return name.equals(insertion, ignoreCase = true)
                }
                return isOwn(plain(sender) + ": ", name)
            }
        }
        return isOwn(plain(message), name)
    }

    private fun isOwn(text: String, name: String): Boolean {
        if (OUTGOING_WHISPER.matcher(text).find()) {
            return true
        }
        if (INCOMING_WHISPER.matcher(text).find()) {
            return false
        }
        val line = senderFirst(text)
        val words = OUTER_WORDS.matcher(line)
        if (words.find() && (name.equals(words.group(1), ignoreCase = true) || name.equals(words.group(2), ignoreCase = true))) {
            return true
        }
        val sender = SENDER.matcher(line)
        return sender.find() && name.equals(sender.group(1), ignoreCase = true)
    }

    fun senderIndex(key: String): Int = when (key) {
        "chat.type.text", "chat.type.emote", "chat.type.announcement", "commands.message.display.incoming" -> 0
        "chat.type.team.text", "chat.type.team.sent" -> 1
        else -> -1
    }

    // turns "<Steve> hi" and "* Steve waves" into "Steve: hi" and "Steve: waves"
    fun senderFirst(text: String): String =
        EMOTE_SENDER.matcher(ANGLE_SENDER.matcher(text).replaceFirst("$1: ")).replaceFirst("$1: ")

    fun plain(value: Any?): String = ChatUtils.cleanColor(if (value is Component) value.string else value.toString())
}
