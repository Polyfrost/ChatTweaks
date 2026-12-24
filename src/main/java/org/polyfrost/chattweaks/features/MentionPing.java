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
    private static final Pattern OUTGOING_WHISPER = Pattern.compile("^(?:To (?:\\[[^]]+] )?\\w{1,16}: |\\[me -> )");
    private static final Pattern INCOMING_WHISPER = Pattern.compile("^\\[[^:]+ -> me] ");
    private static final Pattern ANGLE_SENDER = Pattern.compile("^(?:\\[[^]]+] *)*<([^>]+)> ");
    private static final Pattern TRAILING_TAGS = Pattern.compile("(?:\\s*\\[[^]]*])*\\s*$");
    // optional "From " or "Guild > ", then ranks and symbols, then the username with any symbols around it
    private static final Pattern SENDER = Pattern.compile("^(?:From |[\\w-]+ [>»] )?(?:\\[[^]]+] *|[^\\w\\s\\[][^\\w\\s]* )*[^\\w\\s]*(\\w{1,16})\\s*[^\\w\\s]*$");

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
        String prefix;
        String body;
        Matcher angle = ANGLE_SENDER.matcher(text);
        if (angle.find()) {
            prefix = angle.group(1);
            body = text.substring(angle.end());
        } else {
            String separator = text.contains(": ") ? ": " : " » ";
            int at = text.indexOf(separator);
            if (at < 0) {
                return false;
            }
            prefix = text.substring(0, at);
            body = text.substring(at + separator.length());
        }
        String sender = senderName(prefix);
        return sender != null && !sender.equalsIgnoreCase(name) && containsName(body, name);
    }

    private static String sender(Object value) {
        // team prefixes and nicknames change the text, but vanilla keeps the username in the insertion
        if (value instanceof Component component && component.getStyle().getInsertion() != null) {
            return component.getStyle().getInsertion();
        }
        return senderName(plain(value));
    }

    private static String senderName(String prefix) {
        Matcher matcher = SENDER.matcher(TRAILING_TAGS.matcher(prefix).replaceFirst("").trim());
        return matcher.matches() ? matcher.group(1) : null;
    }

    private static boolean containsName(String body, String name) {
        return Pattern.compile("(?<!\\w)" + Pattern.quote(name) + "(?!\\w)", Pattern.CASE_INSENSITIVE).matcher(body).find();
    }

    private static String plain(Object value) {
        return ChatUtils.cleanColor(value instanceof Component component ? component.getString() : String.valueOf(value));
    }
}
