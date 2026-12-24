package org.polyfrost.chattweaks.compat

//? if = 1.8.9 {
/*import net.minecraft.client.Options
import net.minecraft.world.entity.player.ChatVisiblity

object OptionsCompat {
    fun chatVisibility(options: Options): OptionInstance<ChatVisiblity> =
        OptionInstance({ options.chatVisibility }, { options.chatVisibility = it })

    fun chatColors(options: Options): OptionInstance<Boolean> = OptionInstance({ options.chatColors }, { options.chatColors = it })

    fun chatLinks(options: Options): OptionInstance<Boolean> = OptionInstance({ options.chatLinks }, { options.chatLinks = it })

    fun chatLinksPrompt(options: Options): OptionInstance<Boolean> =
        OptionInstance({ options.chatLinksPrompt }, { options.chatLinksPrompt = it })
}
*///?}
