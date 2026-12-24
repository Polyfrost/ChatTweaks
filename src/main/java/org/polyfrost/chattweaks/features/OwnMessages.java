package org.polyfrost.chattweaks.features;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.polyfrost.chattweaks.util.ChatUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Chatting's OwnMessages follows the same rules for its highlight, so change both together
public final class OwnMessages {
    // the repeated groups are possessive (*+) so a long run of tags or spaces cannot overflow the stack or stall
    private static final Pattern OUTGOING_WHISPER = Pattern.compile("^(?:To (?:\\[[^]]+] )?\\w{1,16}: |You whisper to |\\[me -> )");
    static final Pattern INCOMING_WHISPER = Pattern.compile("^\\[(?:\\[[^]]+] *)*+[^:]+ -> me] ");
    private static final Pattern ANGLE_SENDER = Pattern.compile("^(?:\\[[^]]+] *)*+<([^>]+)> ");
    private static final Pattern EMOTE_SENDER = Pattern.compile("^\\* ((?:\\[[^]]+] *)*+[^\\w\\s\\[]*\\w{1,16}) ");
    // "Guild > [MVP+] ~Steve ★ [GM]: "
    static final Pattern SENDER = Pattern.compile("^(?:From |[\\w-]+ ?[>»] )?(?:\\[[^]]+] *|[^\\w\\s\\[][^\\w\\s]* )*+[^\\w\\s\\[]*(\\w{1,16})\\s*+[^\\w\\s\\[:»]*(?:\\s*+\\[[^]]*])*+\\s*+: ");
    // the first and last word before the separator, as in "GOLD Steve: " and "Steve BEDFIGHT MASTER: "
    static final Pattern OUTER_WORDS = Pattern.compile("^(?:\\[[^]]*]|[^\\w\\[:».,!?'\\n]|[:»](?! ))*+(\\w*+)(?:\\[[^]]*]|(\\w++)|[^\\w\\[:».,!?'\\n]|[:»](?! ))*+(?:: |» )");

    private OwnMessages() {
    }

    static boolean isOwn(Component message, String name) {
        //~ if =1.8.9 'message.getContents() instanceof' -> 'message instanceof'
        if (message.getContents() instanceof TranslatableContents translatable) {
            if (translatable.getKey().equals("commands.message.display.outgoing")) {
                return true;
            }
            int senderIndex = senderIndex(translatable.getKey());
            Object[] args = translatable.getArgs();
            if (senderIndex >= 0 && args.length > senderIndex) {
                // team prefixes and nicknames change the text, but vanilla keeps the username in the insertion
                if (args[senderIndex] instanceof Component sender && sender.getStyle().getInsertion() != null) {
                    return name.equalsIgnoreCase(sender.getStyle().getInsertion());
                }
                return isOwn(plain(args[senderIndex]) + ": ", name);
            }
        }
        return isOwn(plain(message), name);
    }

    private static boolean isOwn(String text, String name) {
        if (OUTGOING_WHISPER.matcher(text).find()) {
            return true;
        }
        if (INCOMING_WHISPER.matcher(text).find()) {
            return false;
        }
        String line = senderFirst(text);
        Matcher words = OUTER_WORDS.matcher(line);
        if (words.find() && (name.equalsIgnoreCase(words.group(1)) || name.equalsIgnoreCase(words.group(2)))) {
            return true;
        }
        Matcher sender = SENDER.matcher(line);
        return sender.find() && name.equalsIgnoreCase(sender.group(1));
    }

    static int senderIndex(String key) {
        return switch (key) {
            case "chat.type.text", "chat.type.emote", "chat.type.announcement", "commands.message.display.incoming" -> 0;
            case "chat.type.team.text", "chat.type.team.sent" -> 1;
            default -> -1;
        };
    }

    // turns "<Steve> hi" and "* Steve waves" into "Steve: hi" and "Steve: waves"
    static String senderFirst(String text) {
        return EMOTE_SENDER.matcher(ANGLE_SENDER.matcher(text).replaceFirst("$1: ")).replaceFirst("$1: ");
    }

    static String plain(Object value) {
        return ChatUtils.cleanColor(value instanceof Component component ? component.getString() : String.valueOf(value));
    }
}
