package org.polyfrost.chattweaks.features

import net.minecraft.client.Minecraft
//? if > 1.8.9
import net.minecraft.client.resources.sounds.SimpleSoundInstance
//? if >=26.4
import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.contents.TranslatableContents
//? if > 1.8.9
import net.minecraft.sounds.SoundEvents
import org.polyfrost.chattweaks.ChatTweaks
import java.util.regex.Pattern

object MentionPing {
    @JvmStatic
    fun onMessage(message: Component) {
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.mentionPing) {
            return
        }
        val mc = Minecraft.getInstance()
        val connection = mc.connection
        if (!isMention(message, mc.user.name) { word -> connection?.getPlayerInfo(word) != null }) {
            return
        }
        val volume = ChatTweaks.config.mentionPingVolume / 100f
        //? if >=26.4 {
        mc.soundManager.play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.EXPERIENCE_ORB_PICKUP), 1f, volume))
        //?} elif > 1.8.9 {
        /*mc.soundManager.play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1f, volume))
        *///?} else
        //mc.player?.playSound("random.orb", volume, 1f)
    }

    internal fun isMention(message: Component, name: String, isOnline: (String) -> Boolean): Boolean {
        if (OwnMessages.isOwn(message, name)) {
            return false
        }
        //~ if =1.8.9 'message.contents' -> 'message'
        val contents = message.contents
        if (contents is TranslatableContents) {
            val senderIndex = OwnMessages.senderIndex(contents.key)
            val args = contents.args
            if (senderIndex >= 0 && args.size > senderIndex + 1) {
                return containsName(OwnMessages.plain(args[senderIndex + 1]), name)
            }
        }
        val text = OwnMessages.plain(message)
        val whisper = OwnMessages.INCOMING_WHISPER.matcher(text)
        if (whisper.find()) {
            return containsName(text.substring(whisper.end()), name)
        }
        val line = OwnMessages.senderFirst(text)
        val sender = OwnMessages.SENDER.matcher(line)
        if (sender.find()) {
            return containsName(line.substring(sender.end()), name)
        }
        // "GOLD Alex: hi" and "Winner: Steve" look alike, so one of the words has to be a player
        val words = OwnMessages.OUTER_WORDS.matcher(line)
        if (!words.find() || !containsName(line.substring(words.end()), name)) {
            return false
        }
        val last: String? = words.group(2)
        return isOnline(words.group(1)) || last != null && isOnline(last)
    }

    private fun containsName(body: String, name: String): Boolean =
        Pattern.compile("(?<!\\w)${Pattern.quote(name)}(?!\\w)", Pattern.CASE_INSENSITIVE or Pattern.UNICODE_CHARACTER_CLASS)
            .matcher(body)
            .find()
}
