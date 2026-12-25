package org.polyfrost.chattweaks.util

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.ChatComponent
import net.minecraft.client.gui.screens.ChatScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent

object ChatCompat {
    @JvmStatic
    fun safeClickValue(event: ClickEvent): String? {
        //? if >=1.21.5 {
        if (event is ClickEvent.OpenUrl) return event.uri().toString()
        if (event is ClickEvent.OpenFile) return event.path()
        if (event is ClickEvent.RunCommand) return event.command()
        return null
        //?} else {
        /*val action = event.action
        if (action == ClickEvent.Action.OPEN_URL || action == ClickEvent.Action.OPEN_FILE || action == ClickEvent.Action.RUN_COMMAND) {
            return event.value
        }
        return null
        *///?}
    }

    @JvmStatic
    fun isRunCommand(event: ClickEvent): Boolean {
        //? if >=1.21.5 {
        return event is ClickEvent.RunCommand
        //?} else
        //return event.action == ClickEvent.Action.RUN_COMMAND
    }

    @JvmStatic
    fun showText(text: Component): HoverEvent {
        //? if >=1.21.5 {
        return HoverEvent.ShowText(text)
        //?} else
        //return HoverEvent(HoverEvent.Action.SHOW_TEXT, text)
    }

    @JvmStatic
    fun showTextValue(hover: HoverEvent?): Component? {
        if (hover == null) {
            return null
        }
        //? if >=1.21.5 {
        return if (hover is HoverEvent.ShowText) hover.value() else null
        //?} else {
        /*//~ if =1.8.9 'getValue(HoverEvent.Action.SHOW_TEXT)' -> 'value'
        return if (HoverEvent.Action.SHOW_TEXT == hover.action) hover.getValue(HoverEvent.Action.SHOW_TEXT) else null
        *///?}
    }

    fun isShiftDown(): Boolean {
        //? if >=1.21.10 {
        return Minecraft.getInstance().hasShiftDown()
        //?} else
        //return Screen.hasShiftDown()
    }

    fun isControlDown(): Boolean {
        //? if >=1.21.10 {
        return Minecraft.getInstance().hasControlDown()
        //?} else
        //return Screen.hasControlDown()
    }

    //? if <=1.21.10 {
    /*val CONTROL_KEY_NAME = if (System.getProperty("os.name", "").lowercase().contains("mac")) "Cmd" else "Ctrl"
    *///?} else
    const val CONTROL_KEY_NAME = "Ctrl"

    fun setScreen(screen: Screen?) {
        val mc = Minecraft.getInstance()
        //? if >=26.2 {
        mc.gui.setScreen(screen)
        //?} else
        //mc.setScreen(screen)
    }

    @JvmStatic
    fun getChat(): ChatComponent {
        val mc = Minecraft.getInstance()
        //? if >=26.2 {
        return mc.gui.hud.chat
        //?} else
        //return mc.gui.chat
    }

    fun rescaleChat() {
        val mc: Minecraft = Minecraft.getInstance() ?: return
        mc.execute {
            if (mc.gui != null) {
                getChat().rescaleChat()
            }
        }
    }

    @JvmStatic
    fun getGuiTicks(): Int {
        val mc = Minecraft.getInstance()
        //? if >=26.2 {
        return mc.gui.hud.guiTicks
        //?} else
        //return mc.gui.guiTicks
    }

    @JvmStatic
    fun getScreen(): Screen? {
        val mc = Minecraft.getInstance()
        //? if >=26.2 {
        return mc.gui.screen()
        //?} else
        //return mc.screen
    }

    @JvmStatic
    fun addRecentChat(command: String) {
        val recentChat = getChat().recentChat
        // don't lose the player's place if they are browsing older messages
        val screen = (getScreen() as? ChatScreen)?.takeIf { it.historyPos == recentChat.size }
        getChat().addRecentChat(command)
        screen?.historyPos = recentChat.size
    }
}
