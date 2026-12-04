package org.polyfrost.chattweaks.features;

//? if = 1.8.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;

import java.util.Locale;
*///?}
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.ChatUtils;

public final class ChatLengthLimit {
    //? if = 1.8.9 {
    /*private static final int EXTENDED_CHAT_LIMIT = 256;
    *///?}

    private ChatLengthLimit() {
    }

    public static boolean isActive() {
        //? if = 1.8.9 {
        /*return ChatTweaks.config.bypassCommandLimit || ChatTweaks.config.extendedChatLength;
        *///?} else
        return ChatTweaks.config.bypassCommandLimit;
    }

    public static int get(boolean command) {
        boolean bypass = ChatTweaks.config.modEnabled && ChatTweaks.config.bypassCommandLimit;
        //? if = 1.8.9 {
        /*ClientPacketListener listener = Minecraft.getInstance().getConnection();
        if (listener == null || !ChatTweaks.config.modEnabled) {
            return ChatUtils.VANILLA_CHAT_LIMIT;
        }
        if (listener.getConnection().isLocal()) {
            if (command && bypass) {
                return ChatUtils.COMMAND_LIMIT;
            }
            return ChatTweaks.config.extendedChatLength ? EXTENDED_CHAT_LIMIT : ChatUtils.VANILLA_CHAT_LIMIT;
        }
        return ChatTweaks.config.extendedChatLength && acceptsExtendedChat(Minecraft.getInstance().getCurrentServer())
                ? EXTENDED_CHAT_LIMIT : ChatUtils.VANILLA_CHAT_LIMIT;
        *///?} else
        return command && bypass ? ChatUtils.COMMAND_LIMIT : ChatUtils.VANILLA_CHAT_LIMIT;
    }

    //? if = 1.8.9 {
    /*private static boolean acceptsExtendedChat(ServerData server) {
        if (server == null || server.ip == null) {
            return false;
        }
        String host = server.ip.trim().toLowerCase(Locale.ROOT);
        if (host.startsWith("[")) {
            int end = host.indexOf(']');
            host = end < 0 ? host.substring(1) : host.substring(1, end);
        } else if (host.indexOf(':') == host.lastIndexOf(':') && host.indexOf(':') >= 0) {
            host = host.substring(0, host.indexOf(':'));
        }
        if (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        return host.equals("hypixel.net") || host.endsWith(".hypixel.net");
    }
    *///?}
}
