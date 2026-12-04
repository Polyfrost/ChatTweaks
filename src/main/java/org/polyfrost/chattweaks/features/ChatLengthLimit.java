package org.polyfrost.chattweaks.features;

//? if = 1.8.9 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.handler.ClientQueryPacketHandler;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.chat.Component;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.query.ServerStatusC2SPacket;
import net.minecraft.network.packet.s2c.query.PingS2CPacket;
import net.minecraft.network.packet.s2c.query.ServerStatusS2CPacket;
import net.minecraft.server.ServerStatus;
import net.minecraft.text.LiteralText;
import org.polyfrost.oneconfig.api.event.v1.EventManager;
import org.polyfrost.oneconfig.api.event.v1.events.ServerJoinEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.ref.WeakReference;
import java.net.InetAddress;
*///?}
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.ChatUtils;

public final class ChatLengthLimit {
    //? if = 1.8.9 {
    /*private static final Logger LOGGER = LoggerFactory.getLogger(ChatLengthLimit.class);
    private static final int EXTENDED_CHAT_LIMIT = 256;
    private static final int EXTENDED_CHAT_PROTOCOL = 315;
    private static final long PING_TIMEOUT_MS = 5000L;

    private static volatile WeakReference<Connection> checkedFor = new WeakReference<>(null);
    private static volatile WeakReference<Connection> extendedFor = new WeakReference<>(null);
    *///?}

    private ChatLengthLimit() {
    }

    public static void init() {
        //? if = 1.8.9
        //EventManager.register(ServerJoinEvent.class, ChatLengthLimit::onJoin);
    }

    public static int get(boolean command) {
        boolean bypass = ChatTweaks.config.modEnabled && ChatTweaks.config.bypassCommandLimit;
        //? if = 1.8.9 {
        /*ClientPacketListener listener = Minecraft.getInstance().getConnection();
        if (listener == null || !ChatTweaks.config.modEnabled) {
            return ChatUtils.VANILLA_CHAT_LIMIT;
        }
        Connection connection = listener.getConnection();
        if (connection.isLocal()) {
            if (command && bypass) {
                return ChatUtils.COMMAND_LIMIT;
            }
            return ChatTweaks.config.extendedChatLength ? EXTENDED_CHAT_LIMIT : ChatUtils.VANILLA_CHAT_LIMIT;
        }
        if (!ChatTweaks.config.extendedChatLength) {
            return ChatUtils.VANILLA_CHAT_LIMIT;
        }
        // ServerJoinEvent is only a head start; older OneConfig builds or a missed join still get checked here
        if (checkedFor.get() != connection) {
            startCheck(connection);
        }
        return extendedFor.get() == connection ? EXTENDED_CHAT_LIMIT : ChatUtils.VANILLA_CHAT_LIMIT;
        *///?} else
        return command && bypass ? ChatUtils.COMMAND_LIMIT : ChatUtils.VANILLA_CHAT_LIMIT;
    }

    //? if = 1.8.9 {
    /*private static void onJoin() {
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        if (listener != null && !listener.getConnection().isLocal()) {
            startCheck(listener.getConnection());
        }
    }

    private static synchronized void startCheck(Connection connection) {
        if (checkedFor.get() == connection) {
            return;
        }
        checkedFor = new WeakReference<>(connection);
        extendedFor = new WeakReference<>(null);
        ServerData server = Minecraft.getInstance().getCurrentServer();
        if (server == null || server.ip == null) {
            return;
        }
        String ip = server.ip;
        Thread thread = new Thread(() -> {
            if (supportsExtendedChat(ip)) {
                extendedFor = new WeakReference<>(connection);
            }
        }, "ChatTweaks Chat Length Check");
        thread.setDaemon(true);
        thread.start();
    }

    private static boolean supportsExtendedChat(String ip) {
        ServerAddress address = ServerAddress.parse(ip);
        Connection connection = null;
        try {
            connection = Connection.connect(InetAddress.getByName(address.getAddress()), address.getPort(), false);
            StatusListener listener = new StatusListener();
            connection.setListener(listener);
            connection.send(new HandshakeC2SPacket(EXTENDED_CHAT_PROTOCOL, address.getAddress(), address.getPort(), NetworkProtocol.STATUS));
            connection.send(new ServerStatusC2SPacket());
            long deadline = System.currentTimeMillis() + PING_TIMEOUT_MS;
            while (listener.protocol == StatusListener.WAITING && System.currentTimeMillis() < deadline) {
                if (connection.isConnected()) {
                    connection.tick();
                } else {
                    connection.handleDisconnection();
                }
                Thread.sleep(50L);
            }
            return listener.protocol >= EXTENDED_CHAT_PROTOCOL;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            LOGGER.debug("Could not check chat length support for {}", ip, e);
            return false;
        } finally {
            if (connection != null && connection.isConnected()) {
                connection.disconnect(new LiteralText("Done"));
            }
        }
    }

    private static final class StatusListener implements ClientQueryPacketHandler {
        private static final int WAITING = Integer.MIN_VALUE;
        private static final int FAILED = -1;

        private volatile int protocol = WAITING;

        @Override
        public void handleServerStatus(ServerStatusS2CPacket packet) {
            ServerStatus.Version version = packet.getServerStatus().getVersion();
            protocol = version == null ? FAILED : version.getProtocol();
        }

        @Override
        public void handlePing(PingS2CPacket packet) {
        }

        @Override
        public void onDisconnect(Component reason) {
            if (protocol == WAITING) {
                protocol = FAILED;
            }
        }
    }
    *///?}
}
