package org.polyfrost.chattweaks

import net.fabricmc.api.ClientModInitializer
import org.polyfrost.chattweaks.config.ChatTweaksConfig
import org.polyfrost.chattweaks.features.ChatHistory
import org.polyfrost.chattweaks.features.ImagePreview

object ChatTweaks : ClientModInitializer {
    const val ID = "chattweaks"
    const val NAME = "ChatTweaks"

    @JvmField
    val config = ChatTweaksConfig()

    override fun onInitializeClient() {
        ChatHistory.init()
        ImagePreview.init()
    }
}
