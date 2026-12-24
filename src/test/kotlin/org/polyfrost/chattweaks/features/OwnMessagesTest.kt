package org.polyfrost.chattweaks.features

import net.minecraft.network.chat.Component
//? if = 1.8.9
//import net.minecraft.text.LiteralText
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

// the same lines are in Chatting's OwnMessagesTest
class OwnMessagesTest {
    @ParameterizedTest
    @ValueSource(
        strings = [
            "GOLD Steve: hi",
            "P» Steve: hi",
            "Party » Steve: hi",
            "Officer > [MVP+] Steve [Staff]: hi",
            "[GAME] ❚==❚ Bridge Godlike V [MVP+] Steve: gg",
            "Steve BEDFIGHT MASTER: hi",
            "[Rank: VIP] Steve: hi",
            "~Steve ★: hi",
            "\ue04d\ue040\u2064Steve: hi",
            "19\ue635 Steve: hi",
            "Steve » hi",
            "Steve » note: hi",
            "<Steve> note: hi",
            "* Steve waves",
            "To [VIP] Alex: hi",
            "You whisper to Alex: hi",
            "[me -> Alex] hi",
        ],
    )
    fun findsYourOwnLines(message: String) {
        assertTrue(isOwn(message))
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "GOLD Alex: hi Steve",
            "P» Alex: Steve: hi",
            "Alex BEDFIGHT MASTER: hi Steve",
            "Alex: [Steve]: hi",
            "<Alex> Steve: hi",
            "[Alex -> me] Steve: hi",
            "[Steve: Set the time to 1000]",
            " Winner: Steve  ▏  Loser: Alex",
            "Party » Steve disbanded the party.",
            "Steve joined. Tip: say hi",
            "Welcome Steve! Rules: be nice",
            "Steve's Stats: 12 wins",
            "GOLD Steve2: hi",
            "Steve was slain by Alex",
        ],
    )
    fun ignoresOtherLines(message: String) {
        assertFalse(isOwn(message))
    }

    private fun isOwn(text: String): Boolean {
        //~ if =1.8.9 'Component.literal(' -> 'LiteralText('
        return OwnMessages.isOwn(Component.literal(text), "Steve")
    }
}
