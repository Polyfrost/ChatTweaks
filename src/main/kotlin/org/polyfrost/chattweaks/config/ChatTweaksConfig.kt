package org.polyfrost.chattweaks.config

import org.polyfrost.chattweaks.ChatTweaks
import org.polyfrost.chattweaks.util.ChatCompat
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.annotations.Color
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.annotations.Text
import java.awt.Color as AwtColor

class ChatTweaksConfig : Config("${ChatTweaks.ID}.json", "/assets/chattweaks/chattweaks_dark.svg", ChatTweaks.NAME, Category.QOL) {
    @JvmField
    @Switch(
        title = "chattweaks.config.mod-enabled",
        description = "chattweaks.config.mod-enabled.description",
    )
    var modEnabled = true

    @JvmField
    @Switch(
        title = "chattweaks.config.remove-blank-messages",
        description = "chattweaks.config.remove-blank-messages.description",
        subcategory = "chattweaks.config.subcategory.cleanup",
    )
    var removeBlankMessages = false

    @JvmField
    @Slider(
        title = "chattweaks.config.increase-chat-history-limit",
        description = "chattweaks.config.increase-chat-history-limit.description",
        subcategory = "chattweaks.config.subcategory.history",
        min = 100f,
        max = 16384f,
    )
    var increaseChatHistoryLimit = 1000

    @JvmField
    @Switch(
        title = "chattweaks.config.dont-clear-chat-history",
        description = "chattweaks.config.dont-clear-chat-history.description",
        subcategory = "chattweaks.config.subcategory.history",
    )
    var dontClearChatHistory = true

    @JvmField
    @Switch(
        title = "chattweaks.config.save-chat-history",
        description = "chattweaks.config.save-chat-history.description",
        subcategory = "chattweaks.config.subcategory.history",
    )
    var saveChatHistory = true

    @JvmField
    @Slider(
        title = "chattweaks.config.save-chat-history-interval",
        description = "chattweaks.config.save-chat-history-interval.description",
        subcategory = "chattweaks.config.subcategory.history",
        min = 5f, max = 60f, step = 1f,
    )
    var saveChatHistoryInterval = 30

    @JvmField
    @Switch(
        title = "chattweaks.config.session-markers",
        description = "chattweaks.config.session-markers.description",
        subcategory = "chattweaks.config.subcategory.history",
    )
    var sessionMarkers = true

    @JvmField
    @Switch(
        title = "chattweaks.config.compact-chat",
        description = "chattweaks.config.compact-chat.description",
        subcategory = "chattweaks.config.subcategory.compact-chat",
    )
    var compactChat = true

    @JvmField
    @Switch(
        title = "chattweaks.config.consecutive-compact-chat",
        description = "chattweaks.config.consecutive-compact-chat.description",
        subcategory = "chattweaks.config.subcategory.compact-chat",
    )
    var consecutiveCompactChat = false

    @JvmField
    @Switch(
        title = "chattweaks.config.dont-compact-screenshots",
        description = "chattweaks.config.dont-compact-screenshots.description",
        subcategory = "chattweaks.config.subcategory.compact-chat",
    )
    var dontCompactScreenshots = true

    @JvmField
    @Slider(
        title = "chattweaks.config.compact-chat-time",
        description = "chattweaks.config.compact-chat-time.description",
        subcategory = "chattweaks.config.subcategory.compact-chat",
        min = 1f, max = 120f,
    )
    var compactChatTime = 60

    @JvmField
    @Dropdown(
        title = "chattweaks.config.compact-chat-format",
        description = "chattweaks.config.compact-chat-format.description",
        options = ["(2)", "[2]", "{2}", "<2>", "(x2)", "[x2]", "{x2}", "<x2>", "x2", "2x"],
        subcategory = "chattweaks.config.subcategory.compact-chat",
    )
    var compactChatFormat = 0

    @JvmField
    @Color(
        title = "chattweaks.config.compact-chat-color",
        description = "chattweaks.config.compact-chat-color.description",
        subcategory = "chattweaks.config.subcategory.compact-chat",
        alpha = false,
    )
    var compactChatColor = AwtColor(0xAAAAAA)

    @JvmField
    @Switch(
        title = "chattweaks.config.timestamps",
        description = "chattweaks.config.timestamps.description",
        subcategory = "chattweaks.config.subcategory.timestamps",
    )
    var timestamps = false

    @JvmField
    @Dropdown(
        title = "chattweaks.config.timestamps-format",
        description = "chattweaks.config.timestamps-format.description",
        options = ["chattweaks.config.timestamps-format.option.12-hour", "chattweaks.config.timestamps-format.option.24-hour"],
        subcategory = "chattweaks.config.subcategory.timestamps",
    )
    var timestampsFormat = 0

    @JvmField
    @Dropdown(
        title = "chattweaks.config.timestamps-style",
        description = "chattweaks.config.timestamps-style.description",
        options = ["chattweaks.config.timestamps-style.option.always-present", "chattweaks.config.timestamps-style.option.message-hover"],
        subcategory = "chattweaks.config.subcategory.timestamps",
    )
    var timestampsStyle = 0

    @JvmField
    @Dropdown(
        title = "chattweaks.config.timestamps-brackets",
        description = "chattweaks.config.timestamps-brackets.description",
        options = ["[12:00]", "(12:00)", "{12:00}", "<12:00>", "12:00", "chattweaks.config.timestamps-brackets.option.custom"],
        subcategory = "chattweaks.config.subcategory.timestamps",
    )
    var timestampsBrackets = 0

    @JvmField
    @Text(
        title = "chattweaks.config.timestamps-left-bracket",
        description = "chattweaks.config.timestamps-left-bracket.description",
        subcategory = "chattweaks.config.subcategory.timestamps",
        placeholder = "[",
    )
    var timestampsLeftBracket = "["

    @JvmField
    @Text(
        title = "chattweaks.config.timestamps-right-bracket",
        description = "chattweaks.config.timestamps-right-bracket.description",
        subcategory = "chattweaks.config.subcategory.timestamps",
        placeholder = "]",
    )
    var timestampsRightBracket = "]"

    @JvmField
    @Color(
        title = "chattweaks.config.timestamps-color",
        description = "chattweaks.config.timestamps-color.description",
        subcategory = "chattweaks.config.subcategory.timestamps",
        alpha = false,
    )
    var timestampsColor = AwtColor(0xAAAAAA)

    @JvmField
    @Switch(
        title = "chattweaks.config.only-new-timestamps",
        description = "chattweaks.config.only-new-timestamps.description",
        subcategory = "chattweaks.config.subcategory.timestamps",
    )
    var onlyNewTimestamps = false

    @JvmField
    @Switch(
        title = "chattweaks.config.seconds-on-timestamps",
        description = "chattweaks.config.seconds-on-timestamps.description",
        subcategory = "chattweaks.config.subcategory.timestamps",
    )
    var secondsOnTimestamps = false

    @JvmField
    @Switch(
        title = "chattweaks.config.shift-chat",
        description = "chattweaks.config.shift-chat.description",
        subcategory = "chattweaks.config.subcategory.qol",
    )
    var shiftChat = false

    //? if > 1.8.9 {
    @JvmField
    @Switch(
        title = "chattweaks.config.bypass-command-limit",
        description = "chattweaks.config.bypass-command-limit.description",
        subcategory = "chattweaks.config.subcategory.commands",
    )
    var bypassCommandLimit = true
    //?}

    //? if = 1.8.9 {
    /*@JvmField
    @Switch(
        title = "chattweaks.config.extended-chat-length",
        description = "chattweaks.config.extended-chat-length.description",
        subcategory = "chattweaks.config.subcategory.qol",
    )
    var extendedChatLength = true
    *///?}

    //? if > 1.8.9 {
    @JvmField
    @Switch(
        title = "chattweaks.config.fuzzy-autocomplete",
        description = "chattweaks.config.fuzzy-autocomplete.description",
        subcategory = "chattweaks.config.subcategory.commands",
    )
    var fuzzyAutocomplete = false
    //?}

    @JvmField
    @Switch(
        title = "chattweaks.config.safe-chat-clicks",
        description = "chattweaks.config.safe-chat-clicks.description",
        subcategory = "chattweaks.config.subcategory.safe-chat-clicks",
    )
    var safeChatClicks = false

    @JvmField
    @Switch(
        title = "chattweaks.config.safe-chat-clicks-history",
        description = "chattweaks.config.safe-chat-clicks-history.description",
        subcategory = "chattweaks.config.subcategory.safe-chat-clicks",
    )
    var safeChatClicksHistory = false

    @JvmField
    @Switch(
        title = "chattweaks.config.image-preview",
        description = "chattweaks.config.image-preview.description",
        subcategory = "chattweaks.config.subcategory.image-preview",
    )
    var imagePreview = true

    @JvmField
    @Text(
        title = "chattweaks.config.image-preview-trusted-hosts",
        description = "chattweaks.config.image-preview-trusted-hosts.description",
        subcategory = "chattweaks.config.subcategory.image-preview",
        placeholder = "imgur.com, cdn.discordapp.com",
    )
    var imagePreviewTrustedHosts: String? = "imgur.com, cdn.discordapp.com, media.discordapp.net"

    @JvmField
    @Switch(
        title = "chattweaks.config.image-preview-warning-accepted",
        description = "chattweaks.config.image-preview-warning-accepted.description",
        subcategory = "chattweaks.config.subcategory.image-preview",
    )
    var imagePreviewWarningAccepted = false

    @JvmField
    @Slider(
        title = "chattweaks.config.image-preview-width",
        description = "chattweaks.config.image-preview-width.description",
        subcategory = "chattweaks.config.subcategory.image-preview",
        min = 5f, max = 50f, step = 1f,
    )
    var imagePreviewWidth = 25F

    @JvmField
    @Switch(
        title = "chattweaks.config.mention-ping",
        description = "chattweaks.config.mention-ping.description",
        subcategory = "chattweaks.config.subcategory.mention-ping",
    )
    var mentionPing = false

    @JvmField
    @Slider(
        title = "chattweaks.config.mention-ping-volume",
        description = "chattweaks.config.mention-ping-volume.description",
        subcategory = "chattweaks.config.subcategory.mention-ping",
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
        hideIf("timestampsLeftBracket") { timestampsBrackets != 5 }
        hideIf("timestampsRightBracket") { timestampsBrackets != 5 }
        hideIf("saveChatHistoryInterval") { !saveChatHistory }
        hideIf("sessionMarkers") { !saveChatHistory }
        hideIf("mentionPingVolume") { !mentionPing }
    }
}
