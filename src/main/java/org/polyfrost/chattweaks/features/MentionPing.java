package org.polyfrost.chattweaks.features;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.ChatUtils;
//? if > 1.8.9 {
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
//?}
//? if >=26.4
import net.minecraft.core.Holder;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MentionPing {
    // the repeated groups are possessive (*+) so a long run of tags or spaces cannot overflow the stack or stall
    private static final Pattern OUTGOING_WHISPER = Pattern.compile("^(?:To (?:\\[[^]]+] )?\\w{1,16}: |\\[me -> )");
    private static final Pattern INCOMING_WHISPER = Pattern.compile("^\\[(?:\\[[^]]+] *)*+[^:]+ -> me] ");
    private static final Pattern ANGLE_SENDER = Pattern.compile("^(?:\\[[^]]+] *)*+<([^>]+)> ");
    // EssentialsX sends /me as plain text
    private static final Pattern EMOTE_SENDER = Pattern.compile("^\\* ((?:\\[[^]]+] *)*+[^\\w\\s\\[]*\\w{1,16}) ");
    // optional "From " or "Guild > ", ranks and symbols, the username, more symbols and tags, then the separator
    private static final Pattern SENDER = Pattern.compile("^(?:From |([\\w-]+) [>»] )?(?:\\[[^]]+] *|[^\\w\\s\\[][^\\w\\s]* )*+[^\\w\\s\\[]*(\\w{1,16})\\s*+[^\\w\\s\\[:»]*(?:\\s*+\\[[^]]*])*+\\s*+(?:: |» )");

    private MentionPing() {
    }

    public static void onMessage(Component message) {
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.mentionPing) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        //~ if =1.8.9 'getUser().getName()' -> 'getSession().getUsername()'
        if (!isMention(message, mc.getUser().getName())) {
            return;
        }
        float volume = ChatTweaks.config.mentionPingVolume / 100F;
        //? if >=26.4 {
        mc.getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.EXPERIENCE_ORB_PICKUP), 1F, volume));
        //?} elif > 1.8.9 {
        /*mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1F, volume));
        *///?} else {
        /*if (mc.player != null) {
            mc.player.playSound("random.orb", volume, 1F);
        }
        *///?}
    }

    static boolean isMention(Component message, String name) {
        //~ if =1.8.9 'message.getContents() instanceof' -> 'message instanceof'
        if (message.getContents() instanceof TranslatableContents translatable) {
            int senderIndex = switch (translatable.getKey()) {
                case "chat.type.text", "chat.type.emote", "chat.type.announcement", "commands.message.display.incoming" -> 0;
                case "chat.type.team.text", "chat.type.team.sent" -> 1;
                default -> -1;
            };
            Object[] args = translatable.getArgs();
            if (senderIndex >= 0 && args.length > senderIndex + 1) {
                return !name.equalsIgnoreCase(sender(args[senderIndex])) && containsName(plain(args[senderIndex + 1]), name);
            }
            if (translatable.getKey().equals("commands.message.display.outgoing")) {
                return false;
            }
        }
        return isMention(plain(message), name);
    }

    private static boolean isMention(String text, String name) {
        if (OUTGOING_WHISPER.matcher(text).find()) {
            return false;
        }
        Matcher whisper = INCOMING_WHISPER.matcher(text);
        if (whisper.find()) {
            return containsName(text.substring(whisper.end()), name);
        }
        String line = ANGLE_SENDER.matcher(text).replaceFirst("$1: ");
        line = EMOTE_SENDER.matcher(line).replaceFirst("$1: ");
        Matcher sender = SENDER.matcher(line);
        // "Steve » note: hi" reads like a channel followed by a sender, so the channel can be you too
        return sender.find() && !name.equalsIgnoreCase(sender.group(1)) && !name.equalsIgnoreCase(sender.group(2))
                && containsName(line.substring(sender.end()), name);
    }

    private static String sender(Object value) {
        // team prefixes and nicknames change the text, but vanilla keeps the username in the insertion
        if (value instanceof Component component && component.getStyle().getInsertion() != null) {
            return component.getStyle().getInsertion();
        }
        Matcher sender = SENDER.matcher(plain(value) + ": ");
        return sender.find() ? sender.group(2) : null;
    }

    private static boolean containsName(String body, String name) {
        return Pattern.compile("(?<!\\w)" + Pattern.quote(name) + "(?!\\w)", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS).matcher(body).find();
    }

    private static String plain(Object value) {
        return ChatUtils.cleanColor(value instanceof Component component ? component.getString() : String.valueOf(value));
    }
}
