package org.polyfrost.chattweaks.features;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.polyfrost.chattweaks.features.ChatMentions.MessageSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ChatMentionsTest {

    @BeforeEach
    void reset() {
        ChatMentions.syncConnection(null);
        ChatMentions.resetSession();
    }

    @Test
    void matchesSubstringAndExactMentions() {
        Assertions.assertTrue(ChatMentions.mentions("Steve123 joined the game!", "Steve", false));
        Assertions.assertTrue(ChatMentions.mentions("xSteve was slain", "Steve", false));
        Assertions.assertFalse(ChatMentions.mentions("Alex was killed by steve", "Steve", false));
        Assertions.assertFalse(ChatMentions.mentions("anything", "", false));

        Assertions.assertTrue(ChatMentions.mentions("Steve was slain", "Steve", true));
        Assertions.assertFalse(ChatMentions.mentions("Steve123 was slain", "Steve", true));
        Assertions.assertFalse(ChatMentions.mentions("steve was slain", "Steve", true));

        Assertions.assertTrue(ChatMentions.mentions("§bSteve§r§f: hi", "Steve", true));
        Assertions.assertTrue(ChatMentions.mentions("§bSteve§r§f: hi", "Steve", false));
    }

    @Test
    void suppressesJoinNoticesWithoutMutingPlayerChat() {
        Assertions.assertFalse(ChatMentions.shouldPing("Steve has joined the game", "Steve", false));
        Assertions.assertFalse(ChatMentions.shouldPing("[MVP+] Steve joined the lobby!", "Steve", false));
        Assertions.assertFalse(ChatMentions.shouldPing(">>> [MVP++] Steve spooked into the lobby! <<<", "Steve", false));
        Assertions.assertTrue(ChatMentions.shouldPing("Steve was slain by Alex", "Steve", false));
        Assertions.assertTrue(ChatMentions.shouldPing("Steve has joined the game", "Steve", false, true));

        Assertions.assertTrue(
            ChatMentions.shouldPing("Alex: Steve has joined our party every week", "Steve", false)
        );
        Assertions.assertTrue(
            ChatMentions.shouldPing("<Alex> Steve has joined", "Steve", false)
        );
        Assertions.assertTrue(
            ChatMentions.shouldPing("Alex » Steve has joined our party every week", "Steve", false)
        );
        Assertions.assertTrue(
            ChatMentions.shouldPing("Steve has joined the game", "Steve", "", false, false, MessageSource.PLAYER)
        );
    }

    @Test
    void suppressesOnlyLocalPlayerEchoesWithExpiryAndChatCommands() {
        long t0 = 1_000L;
        ChatMentions.onOutgoing("hi", t0);

        Assertions.assertFalse(ChatMentions.consumeEcho("§7[MVP+] §bAlex§f: hi Steve", "Steve", "", t0 + 100L));
        Assertions.assertFalse(ChatMentions.consumeEcho("<Alex> Steve hi", "Steve", "", t0 + 120L));
        Assertions.assertFalse(ChatMentions.consumeEcho("[MVP+] Alex: Steve hi", "Steve", "", t0 + 140L));
        Assertions.assertFalse(ChatMentions.consumeEcho("Alex: <Steve> hi", "Steve", "", t0 + 160L));
        Assertions.assertFalse(ChatMentions.consumeEcho("Alex » Steve: hi", "Steve", "", t0 + 180L));
        Assertions.assertTrue(ChatMentions.consumeEcho("§7[MVP+] §bSteve§f: hi", "Steve", "", t0 + 200L));
        Assertions.assertFalse(ChatMentions.consumeEcho("§7[MVP+] §bSteve§f: hi", "Steve", "", t0 + 300L));

        ChatMentions.onOutgoing("hi Guild", t0);
        Assertions.assertFalse(ChatMentions.consumeEcho("Guild > Alex: hi Guild", "Guild", "", t0 + 50L));
        Assertions.assertTrue(ChatMentions.consumeEcho("Guild > Guild: hi Guild", "Guild", "", t0 + 60L));

        ChatMentions.onOutgoing("hi MVP", t0);
        Assertions.assertFalse(ChatMentions.consumeEcho("[MVP+] Alex [GM]: hi MVP", "MVP", "", t0 + 50L));
        Assertions.assertTrue(ChatMentions.consumeEcho("[MVP+] MVP: hi MVP", "MVP", "", t0 + 60L));

        ChatMentions.onOutgoing("hi", t0);
        ChatMentions.onOutgoing("hi there", t0 + 10L);
        Assertions.assertTrue(ChatMentions.consumeEcho("[MVP+] Steve: hi there", "Steve", "", t0 + 50L));
        Assertions.assertTrue(ChatMentions.consumeEcho("<Steve> hi", "Steve", "", t0 + 60L));

        ChatMentions.onOutgoing("old message", t0);
        Assertions.assertFalse(ChatMentions.consumeEcho("Steve: old message", "Steve", "", t0 + 10_000L));

        ChatMentions.onOutgoing("/pc hello party", t0);
        ChatMentions.onOutgoing("/gc hello guild", t0 + 10L);
        ChatMentions.onOutgoing("/hub", t0 + 20L);
        Assertions.assertTrue(ChatMentions.consumeEcho("Party > [MVP+] Steve: hello party", "Steve", "", t0 + 50L));
        Assertions.assertTrue(ChatMentions.consumeEcho("Guild > [MVP+] Steve [GM]: hello guild", "Steve", "", t0 + 60L));
        Assertions.assertFalse(ChatMentions.consumeEcho("Steve: /hub", "Steve", "", t0 + 70L));

        ChatMentions.onOutgoing("/r hey Steve", t0);
        Assertions.assertFalse(ChatMentions.consumeEcho("From [VIP] Alex: hey Steve", "Steve", "", t0 + 50L));
        Assertions.assertTrue(ChatMentions.consumeEcho("To [VIP] Alex: hey Steve", "Steve", "", t0 + 60L));

        ChatMentions.onOutgoing("/r hi From", t0);
        Assertions.assertFalse(ChatMentions.consumeEcho("From [VIP] Alex: hi From", "From", "", t0 + 50L));
        Assertions.assertTrue(ChatMentions.consumeEcho("[VIP] From: hi From", "From", "", t0 + 60L));

        ChatMentions.onOutgoing("nicked hello", t0);
        Assertions.assertTrue(ChatMentions.consumeEcho("[VIP] Disguise99: nicked hello", "Steve", "Disguise99", t0 + 50L));
    }

    @Test
    void preservesSendsOnNewConnectionAndResetsAcrossConnections() {
        Object conn1 = new Object();
        Object conn2 = new Object();

        ChatMentions.syncConnection(conn1);
        ChatMentions.updateNick("You are now nicked as FirstNick!");
        ChatMentions.onOutgoing("first hi", 1_000L);

        ChatMentions.syncConnection(conn2);
        Assertions.assertEquals("", ChatMentions.getNick());
        ChatMentions.onOutgoing("second hi", 2_000L);

        ChatMentions.syncConnection(conn2);
        Assertions.assertTrue(ChatMentions.consumeEcho("Steve: second hi", "Steve", "", 2_100L));
    }

    @Test
    void resolvesPresetsAndLegacySoundIds() {
        Assertions.assertEquals("random.orb", ChatMentions.resolveSound(ChatMentions.SOUND_EXPERIENCE_ORB, "", true));
        Assertions.assertEquals("random.levelup", ChatMentions.resolveSound(ChatMentions.SOUND_LEVEL_UP, "", true));
        Assertions.assertEquals("random.successful_hit", ChatMentions.resolveSound(ChatMentions.SOUND_ARROW_HIT, "", true));
        Assertions.assertEquals("random.click", ChatMentions.resolveSound(ChatMentions.SOUND_CLICK, "", true));
        Assertions.assertEquals("note.pling", ChatMentions.resolveSound(ChatMentions.SOUND_PLING, "", true));

        Assertions.assertEquals("minecraft:entity.experience_orb.pickup", ChatMentions.resolveSound(ChatMentions.SOUND_EXPERIENCE_ORB, "", false));
        Assertions.assertEquals("minecraft:entity.player.levelup", ChatMentions.resolveSound(ChatMentions.SOUND_LEVEL_UP, "", false));
        Assertions.assertEquals("minecraft:entity.arrow.hit_player", ChatMentions.resolveSound(ChatMentions.SOUND_ARROW_HIT, "", false));
        Assertions.assertEquals("minecraft:ui.button.click", ChatMentions.resolveSound(ChatMentions.SOUND_CLICK, "", false));
        Assertions.assertEquals("minecraft:block.note_block.pling", ChatMentions.resolveSound(ChatMentions.SOUND_PLING, "", false));

        Assertions.assertEquals("mypack:ping", ChatMentions.resolveSound(ChatMentions.SOUND_CUSTOM, "  mypack:ping  ", true));
        Assertions.assertEquals("random.orb", ChatMentions.resolveSound(ChatMentions.SOUND_CUSTOM, "   ", true));
        Assertions.assertEquals("minecraft:entity.experience_orb.pickup", ChatMentions.resolveSound(ChatMentions.SOUND_CUSTOM, "", false));
        Assertions.assertEquals("note.pling", ChatMentions.resolveSound(ChatMentions.SOUND_PLING, "mypack:ping", true));

        Assertions.assertArrayEquals(new String[] {"a", "ping"}, ChatMentions.splitLegacySoundId("a:ping"));
        Assertions.assertArrayEquals(new String[] {"minecraft", "random.orb"}, ChatMentions.splitLegacySoundId("random.orb"));
        Assertions.assertNull(ChatMentions.splitLegacySoundId(":ping"));
        Assertions.assertNull(ChatMentions.splitLegacySoundId("pack:"));
        Assertions.assertNull(ChatMentions.splitLegacySoundId("a:b:c"));
        Assertions.assertNull(ChatMentions.splitLegacySoundId("bad sound"));
    }

    @Test
    void fallsBackToDefaultWhenCustomSoundIdIsUnregistered() {
        Set<String> registeredLegacy = Set.of("random.orb", "note.pling", "mypack:ping");
        List<String> warned = new ArrayList<>();

        Assertions.assertEquals(
            "mypack:ping",
            ChatMentions.resolvePlayableSound(ChatMentions.SOUND_CUSTOM, "mypack:ping", true, registeredLegacy::contains, warned::add)
        );
        Assertions.assertTrue(warned.isEmpty());

        Assertions.assertEquals(
            "random.orb",
            ChatMentions.resolvePlayableSound(ChatMentions.SOUND_CUSTOM, "bad:sound", true, registeredLegacy::contains, warned::add)
        );
        Assertions.assertEquals(List.of("bad:sound"), warned);

        warned.clear();
        Assertions.assertEquals(
            "note.pling",
            ChatMentions.resolvePlayableSound(ChatMentions.SOUND_PLING, "bad:sound", true, registeredLegacy::contains, warned::add)
        );
        Assertions.assertTrue(warned.isEmpty());
    }

    @Test
    void matchesHypixelNickAndIgnoresPlayerChatSpoofing() {
        ChatMentions.updateNick("You are now nicked as Steve123!");
        Assertions.assertEquals("Steve123", ChatMentions.getNick());
        Assertions.assertTrue(ChatMentions.shouldPing("Steve123 was slain", "Alex", ChatMentions.getNick(), false, false));

        ChatMentions.updateNick("Bob: You are now nicked as FakeNick!");
        Assertions.assertEquals("Steve123", ChatMentions.getNick());
        ChatMentions.updateNick("Bob: Your nick has been reset!");
        Assertions.assertEquals("Steve123", ChatMentions.getNick());
        ChatMentions.updateNick("<Bob> you will be nicked as FakeNick.");
        Assertions.assertEquals("Steve123", ChatMentions.getNick());
        ChatMentions.updateNick("You are now nicked as FakeNick!", MessageSource.PLAYER);
        Assertions.assertEquals("Steve123", ChatMentions.getNick());

        ChatMentions.updateNick("When you join a game, you will be nicked as [MVP+] Disguise_1.");
        Assertions.assertEquals("Disguise_1", ChatMentions.getNick());

        ChatMentions.updateNick("Your nick has been reset!");
        Assertions.assertEquals("", ChatMentions.getNick());
    }

    @Test
    void bedwarsPracticeDeathBlock() {
        Assertions.assertTrue(
            ChatMentions.shouldPing("JuliusNovachrono was hit into the void by ccfr.", "JuliusNovachrono", false)
        );
        Assertions.assertTrue(
            ChatMentions.shouldPing("JuliusNovachrono now has 1 life", "JuliusNovachrono", false)
        );
        Assertions.assertFalse(
            ChatMentions.shouldPing("Respawn in 3 seconds!", "JuliusNovachrono", false)
        );
    }
}
