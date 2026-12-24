package org.polyfrost.chattweaks.features;

import net.minecraft.network.chat.Component;
//? if = 1.8.9 {
/*import net.minecraft.text.LiteralText;
import net.minecraft.network.chat.contents.TranslatableContents;
*///?}
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.config.ChatTweaksConfig;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MentionPingTest {
    @BeforeEach
    public void resetConfig() {
        ChatTweaks.config = new ChatTweaksConfig();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "§7[MVP+] Alex§f: hey steve!",
            "<Alex> @Steve hi",
            "§2Guild > §a[VIP] Alex §e[GM]§f: Steve gg",
            "§6[12✫] §b[MVP§c+§b] Alex§f: gg Steve",
            "§dFrom §b[MVP§c+§b] Alex§7: hi Steve",
            "[Alex -> me] Steve: hi",
            "Alex: Steve has joined our party",
            "~Alex: hi Steve",
            "[VIP] Alex ★: hi Steve",
            "Alex » hi Steve",
            "Party » Alex: hi Steve",
            "Alex » hey team: tell Steve",
            "[Rank: VIP] Alex: hi Steve",
            "<Alex> note: hi Steve",
            "Alex: [Steve]: hi",
            "<Alex> [Steve]: hi",
            "Alex » [Steve]: hi",
            "[[Rank: VIP] Alex -> me] hi Steve",
            "* Alex waves at Steve",
            "* [VIP] ~Alex waves at Steve",
            "P» Alex: hi Steve",
            "[SPEC] GOLD Alex: yoo Steve",
            "✯ Alex BEDFIGHT MASTER: hi Steve"
    })
    void pingsWhenSomeoneElseSaysTheName(String message) {
        assertTrue(mention(message));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "§b[MVP§c+§b] Steve§f: I am Steve",
            "<Steve> Steve here",
            "Party > [MVP+] Steve: Steve here",
            "~Steve ★: Steve here",
            "Steve » Steve here",
            "Party » Steve: Steve here",
            "Party Leader: Steve",
            "Steve » Reminder: ask Steve",
            "[Rank: VIP] Steve: Steve here",
            "<Steve> note: Steve here",
            "[Server: Teleported Steve to Alex]",
            "§dTo §b[MVP§c+§b] Alex§7: hi from Steve",
            "[me -> Alex] hi from Steve",
            "Alex: hey Steve123",
            "Alex: hey Steveñ",
            "* Steve waves at Steve",
            "Alex: hello",
            "§b[MVP+] Steve joined the lobby!",
            "Steve was slain by Alex",
            "There are 2 of a max of 20 players online: Steve, Alex",
            " Winner: Steve  ▏  Loser: Alex",
            "[NPC] Doorman Dave: Hey Steve, the hotel is open!",
            "Party » Steve disbanded the party."
    })
    void staysQuietOtherwise(String message) {
        assertFalse(mention(message));
    }

    @Test
    void survivesLongRunsOfTags() {
        assertTrue(mention("[a]".repeat(5000) + "Alex: hi Steve"));
        assertFalse(mention("Alex" + "[a]".repeat(5000)));
    }

    @Test
    void readsTheSenderOfVanillaMessages() {
        assertTrue(vanilla("chat.type.text", player("Alex", "[Steve] Alex"), "hi Steve"));
        assertTrue(vanilla("chat.type.emote", player("Alex", "Alex"), "waves at Steve"));
        assertTrue(vanilla("commands.message.display.incoming", player("Alex", "Alex"), "hi Steve"));
        assertTrue(vanilla("chat.type.team.text", "[Red]", player("Alex", "Alex"), "hi Steve"));
        assertFalse(vanilla("chat.type.text", player("Steve", "[VIP] Steve★"), "Steve here"));
        assertFalse(vanilla("chat.type.emote", player("Steve", "Steve"), "is Steve"));
        assertFalse(vanilla("chat.type.team.sent", "[Red]", player("Steve", "Steve"), "Steve here"));
        assertFalse(vanilla("commands.message.display.outgoing", player("Alex", "Alex"), "hi from Steve"));
        assertFalse(vanilla("death.attack.player", player("Steve", "Steve"), player("Alex", "Alex")));
    }

    private static boolean mention(String text) {
        //~ if =1.8.9 'Component.literal(' -> 'new LiteralText('
        return MentionPing.isMention(Component.literal(text), "Steve", "Alex"::equals);
    }

    private static boolean vanilla(String key, Object... args) {
        //~ if =1.8.9 'Component.translatable(' -> 'new TranslatableContents('
        return MentionPing.isMention(Component.translatable(key, args), "Steve", "Alex"::equals);
    }

    private static Component player(String name, String display) {
        //? if > 1.8.9 {
        return Component.literal(display).withStyle(style -> style.withInsertion(name));
        //?} else {
        /*Component component = new LiteralText(display);
        component.getStyle().setInsertion(name);
        return component;
        *///?}
    }
}
