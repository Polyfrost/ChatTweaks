package org.polyfrost.chattweaks.features;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.polyfrost.chattweaks.ChatTweaks;
//? if > 1.8.9 {
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
//?}
//? if >=26.4
import net.minecraft.core.Holder;

import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MentionPing {
    private MentionPing() {
    }

    public static void onMessage(Component message) {
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.mentionPing) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        //~ if =1.8.9 'getUser().getName()' -> 'getSession().getUsername()'
        if (!isMention(message, mc.getUser().getName(), word -> connection != null && connection.getPlayerInfo(word) != null)) {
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

    static boolean isMention(Component message, String name, Predicate<String> isOnline) {
        if (OwnMessages.isOwn(message, name)) {
            return false;
        }
        //~ if =1.8.9 'message.getContents() instanceof' -> 'message instanceof'
        if (message.getContents() instanceof TranslatableContents translatable) {
            int senderIndex = OwnMessages.senderIndex(translatable.getKey());
            Object[] args = translatable.getArgs();
            if (senderIndex >= 0 && args.length > senderIndex + 1) {
                return containsName(OwnMessages.plain(args[senderIndex + 1]), name);
            }
        }
        String text = OwnMessages.plain(message);
        Matcher whisper = OwnMessages.INCOMING_WHISPER.matcher(text);
        if (whisper.find()) {
            return containsName(text.substring(whisper.end()), name);
        }
        String line = OwnMessages.senderFirst(text);
        Matcher sender = OwnMessages.SENDER.matcher(line);
        if (sender.find()) {
            return containsName(line.substring(sender.end()), name);
        }
        // "GOLD Alex: hi" and "Winner: Steve" look alike, so one of the words has to be a player
        Matcher words = OwnMessages.OUTER_WORDS.matcher(line);
        return words.find() && containsName(line.substring(words.end()), name)
                && (isOnline.test(words.group(1)) || words.group(2) != null && isOnline.test(words.group(2)));
    }

    private static boolean containsName(String body, String name) {
        return Pattern.compile("(?<!\\w)" + Pattern.quote(name) + "(?!\\w)", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CHARACTER_CLASS).matcher(body).find();
    }
}
