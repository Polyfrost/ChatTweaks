package org.polyfrost.chattweaks.config

import org.polyfrost.chattweaks.ChatTweaks
import org.polyfrost.chattweaks.util.ChatCompat
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.annotations.Color
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import java.awt.Color as AwtColor

class ChatTweaksConfig : Config("${ChatTweaks.ID}.json", "/assets/chattweaks/chattweaks_dark.svg", ChatTweaks.NAME, Category.QOL) {
    @JvmField
    @Switch(
        title = "Global Mod Toggle",
        description = "Toggle all mod features on or off.",
    )
    var modEnabled = true

    @JvmField
    @Switch(
        title = "Remove Blank Messages",
        description = "Stop messages with no content from showing up in chat.",
        subcategory = "Cleanup",
    )
    var removeBlankMessages = false

    @JvmField
    @Slider(
        title = "Increase Chat History Limit",
        description = "Increase the 100 message cap on chat limit history to a custom amount.",
        subcategory = "History",
        min = 100f,
        max = 16384f,
    )
    var increaseChatHistoryLimit = 1000

    @JvmField
    @Switch(
        title = "Don't Clear Chat History",
        description = "Skip clearing chat history when disconnecting from a world.",
        subcategory = "History",
    )
    var dontClearChatHistory = true

    @JvmField
    @Switch(
        title = "Save Chat History",
        description = "Keep a copy of the chat on disk for each server and restore it when you connect.",
        subcategory = "History",
    )
    var saveChatHistory = true

    @JvmField
    @Slider(
        title = "Save Chat History Interval",
        description = "How often the chat is written to disk. Measured in seconds.",
        subcategory = "History",
        min = 5f, max = 60f, step = 1f,
    )
    var saveChatHistoryInterval = 30

    @JvmField
    @Switch(
        title = "Session Markers",
        description = "Show a divider stamped with the date and time whenever you connect to a server.",
        subcategory = "History",
    )
    var sessionMarkers = true

    @JvmField
    @Switch(
        title = "Compact Chat",
        description = "Clean up the chat by stacking duplicate messages.",
        subcategory = "Compact Chat",
    )
    var compactChat = true

    @JvmField
    @Switch(
        title = "Consecutive Compact Chat",
        description = "Only compact messages if they're consecutive.",
        subcategory = "Compact Chat",
    )
    var consecutiveCompactChat = false

    @JvmField
    @Switch(
        title = "Don't Compact Screenshots",
        description = "Leave screenshot messages alone so each one keeps its own file link.",
        subcategory = "Compact Chat",
    )
    var dontCompactScreenshots = true

    @JvmField
    @Slider(
        title = "Compact Chat Time",
        description = "Change the amount of time old messages take to stop being compacted. Measured in seconds.",
        subcategory = "Compact Chat",
        min = 1f, max = 120f,
    )
    var compactChatTime = 60

    @JvmField
    @Dropdown(
        title = "Compact Chat Format",
        description = "Change how the counter appended to compacted messages is formatted.",
        options = ["(2)", "[2]", "{2}", "<2>", "(x2)", "[x2]", "{x2}", "<x2>", "x2", "2x"],
        subcategory = "Compact Chat",
    )
    var compactChatFormat = 0

    @JvmField
    @Color(
        title = "Compact Chat Color",
        description = "Change the color of the counter appended to compacted messages.",
        subcategory = "Compact Chat",
        alpha = false,
    )
    var compactChatColor = AwtColor(0xAAAAAA)

    @JvmField
    @Switch(
        title = "Chat Timestamps",
        description = "Add timestamps before a message.",
        subcategory = "Timestamps",
    )
    var timestamps = false

    @JvmField
    @Dropdown(
        title = "Chat Timestamps Format",
        description = "Change the time format of Chat Timestamps.",
        options = ["12 Hour", "24 Hour"],
        subcategory = "Timestamps",
    )
    var timestampsFormat = 0

    @JvmField
    @Dropdown(
        title = "Chat Timestamps Style",
        description = "Choose how Chat Timestamps should appear.",
        options = ["Always Present", "Message Hover"],
        subcategory = "Timestamps",
    )
    var timestampsStyle = 0

    @JvmField
    @Dropdown(
        title = "Chat Timestamps Brackets",
        description = "Change the brackets that surround Chat Timestamps.",
        options = ["[12:00]", "(12:00)", "{12:00}", "<12:00>", "12:00", "Custom"],
        subcategory = "Timestamps",
    )
    var timestampsBrackets = 0

    @JvmField
    @Text(
        title = "Custom Left Bracket",
        description = "The text placed before the time. Only used when Chat Timestamps Brackets is set to Custom.",
        subcategory = "Timestamps",
        placeholder = "[",
    )
    var timestampsLeftBracket = "["

    @JvmField
    @Text(
        title = "Custom Right Bracket",
        description = "The text placed after the time. Only used when Chat Timestamps Brackets is set to Custom.",
        subcategory = "Timestamps",
        placeholder = "]",
    )
    var timestampsRightBracket = "]"

    @JvmField
    @Color(
        title = "Chat Timestamps Color",
        description = "Change the color of Chat Timestamps.",
        subcategory = "Timestamps",
        alpha = false,
    )
    var timestampsColor = AwtColor(0xAAAAAA)

    @JvmField
    @Switch(
        title = "Only Show New Timestamps",
        description = "Only timestamp the first message of each new time, and align the rest below it. Has no effect when the style is Message Hover.",
        subcategory = "Timestamps",
    )
    var onlyNewTimestamps = false

    @JvmField
    @Switch(
        title = "Show Seconds on Timestamps",
        description = "Show the seconds on a timestamped message.",
        subcategory = "Timestamps",
    )
    var secondsOnTimestamps = false

    @JvmField
    @Switch(
        title = "Shift Chat",
        description = "Keep chat open while sending a message if Shift is held while pressing Enter.",
        subcategory = "QOL",
    )
    var shiftChat = false

    //? if > 1.8.9 {
    @JvmField
    @Switch(
        title = "Bypass Command Length Limit",
        description = "Let commands go past the 256 character limit vanilla puts on chat.",
        subcategory = "Commands",
    )
    var bypassCommandLimit = true
    //?}

    //? if = 1.8.9 {
    /*@JvmField
    @Switch(
        title = "Extended Chat Length",
        description = "Raise the chat and command limit from 100 to 256 characters in singleplayer and on Hypixel.",
        subcategory = "QOL",
    )
    var extendedChatLength = true
    *///?}

    //? if > 1.8.9 {
    @JvmField
    @Switch(
        title = "Fuzzy Autocomplete",
        description = "Suggest commands that contain what you typed instead of only the ones starting with it.",
        subcategory = "Commands",
    )
    var fuzzyAutocomplete = false
    //?}

    @JvmField
    @Switch(
        title = "Safe Chat Clicks",
        description = "Show the command or link that is run/opened on click. ",
        subcategory = "Safe Chat Clicks",
    )
    var safeChatClicks = false

    @JvmField
    @Switch(
        title = "Safe Chat Clicks History",
        description = "Adds commands sent from clicking chat messages to the chat history.",
        subcategory = "Safe Chat Clicks",
    )
    var safeChatClicksHistory = false

    @JvmField
    @Switch(
        title = "Image Preview",
        description = "Preview image links when hovering over a supported URL." +
            "\nLinks to sites outside the trusted list only load after you hold the key shown in the preview, so senders cannot see your IP address just because you hovered." +
            "\nHold Shift to fit the preview to the window.",
        subcategory = "Image Preview",
    )
    var imagePreview = true

    @JvmField
    @Text(
        title = "Image Preview Trusted Sites",
        description = "Comma separated sites that load previews on hover without asking first. Subdomains are included. Every redirect must also stay on these sites.",
        subcategory = "Image Preview",
        placeholder = "imgur.com, cdn.discordapp.com",
    )
    var imagePreviewTrustedHosts: String? = "imgur.com, cdn.discordapp.com, media.discordapp.net"

    @JvmField
    @Switch(
        title = "Image Preview IP Warning Accepted",
        description = "Turns on once you agree to the warning that loading images from sites outside the trusted list shares your IP address with them. Turn it off to see the warning again.",
        subcategory = "Image Preview",
    )
    var imagePreviewWarningAccepted = false

    @JvmField
    @Slider(
        title = "Image Preview Width",
        description = "The % of screen width the small preview uses. Hold Shift to fit the image to the window instead.",
        subcategory = "Image Preview",
        min = 5f, max = 50f, step = 1f,
    )
    var imagePreviewWidth = 25F

    @JvmField
    @Switch(
        title = "Mention Ping",
        description = "Play a sound when another player says your username in chat.",
        subcategory = "Mention Ping",
    )
    var mentionPing = false

    @JvmField
    @Slider(
        title = "Mention Ping Volume",
        description = "How loud the ping is, in %.",
        subcategory = "Mention Ping",
        min = 0f,
        max = 100f,
        step = 1f,
    )
    var mentionPingVolume = 50F

    // stays below the options so their defaults are set first
    init {
        loadFrom("patcher.toml")
    }

    override fun initialize(byConfigManager: Boolean) {
        super.initialize(byConfigManager)
        val tree = tree
        if (tree != null) {
            disableAllUnless("modEnabled")
            VanillaChatOptions.attach(tree)
        }
        for (
        option in arrayOf(
            "modEnabled", "timestamps", "timestampsFormat", "timestampsStyle", "timestampsBrackets",
            "timestampsLeftBracket", "timestampsRightBracket", "timestampsColor", "onlyNewTimestamps", "secondsOnTimestamps",
            "compactChatFormat", "compactChatColor",
        )
        ) {
            addCallback(option, Runnable { ChatCompat.rescaleChat() })
        }
        for (option in arrayOf("consecutiveCompactChat", "dontCompactScreenshots", "compactChatTime", "compactChatFormat", "compactChatColor")) {
            addDependency(option, "compactChat")
        }
        for (
        option in arrayOf(
            "timestampsFormat", "timestampsStyle", "timestampsBrackets", "timestampsLeftBracket", "timestampsRightBracket",
            "timestampsColor", "onlyNewTimestamps", "secondsOnTimestamps",
        )
        ) {
            addDependency(option, "timestamps")
        }
        for (option in arrayOf("timestampsBrackets", "timestampsLeftBracket", "timestampsRightBracket", "onlyNewTimestamps")) {
            addDependency(option, "Chat Timestamps Style") {
                if (timestampsStyle == 0) Property.Display.SHOWN else Property.Display.DISABLED
            }
        }
        for (option in arrayOf("imagePreviewTrustedHosts", "imagePreviewWarningAccepted", "imagePreviewWidth")) {
            addDependency(option, "imagePreview")
        }
        hideIf("timestampsLeftBracket") { timestampsBrackets != 5 }
        hideIf("timestampsRightBracket") { timestampsBrackets != 5 }
        hideIf("saveChatHistoryInterval") { !saveChatHistory }
        hideIf("sessionMarkers") { !saveChatHistory }
        hideIf("mentionPingVolume") { !mentionPing }
    }
}
