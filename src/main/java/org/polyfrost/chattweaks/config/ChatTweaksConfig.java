package org.polyfrost.chattweaks.config;

import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.features.ChatMentions;
import org.polyfrost.chattweaks.util.ChatCompat;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.Property;
import org.polyfrost.oneconfig.api.config.v1.annotations.Color;
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown;
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;
import org.polyfrost.oneconfig.api.config.v1.annotations.Text;

public class ChatTweaksConfig extends Config {
    public ChatTweaksConfig() {
        super(ChatTweaks.ID + ".json", "/assets/chattweaks/chattweaks_dark.svg", ChatTweaks.NAME, Category.QOL);

        loadFrom("patcher.toml");
    }

    @Override
    protected void initialize(boolean byConfigManager) {
        super.initialize(byConfigManager);
        if (tree != null) {
            disableAllUnless("modEnabled");
            VanillaChatOptions.attach(tree);
        }
        for (String option : new String[]{"modEnabled", "timestamps", "timestampsFormat", "timestampsStyle", "timestampsBrackets",
                "timestampsLeftBracket", "timestampsRightBracket", "timestampsColor", "onlyNewTimestamps", "secondsOnTimestamps",
                "compactChatFormat", "compactChatColor"}) {
            addCallback(option, ChatCompat::rescaleChat);
        }
        hideIf("timestampsLeftBracket", () -> timestampsBrackets != 5);
        hideIf("timestampsRightBracket", () -> timestampsBrackets != 5);
        hideIf("saveChatHistoryInterval", () -> !saveChatHistory);
        hideIf("sessionMarkers", () -> !saveChatHistory);
        addDependency("chatPingSound", "playSoundOnMention");
        addDependency("chatPingSoundCustom", "playSoundOnMention");
        addDependency("chatPingSoundCustom", "Mention Sound", () ->
                chatPingSound == ChatMentions.SOUND_CUSTOM ? Property.Display.SHOWN : Property.Display.DISABLED);
        addDependency("chatPingExactMatch", "playSoundOnMention");
        addDependency("chatPingJoins", "playSoundOnMention");
        addDependency("chatPingVolume", "playSoundOnMention");
    }

    @Switch(
            title = "Global Mod Toggle",
            description = "Toggle all mod features on or off."
    )
    public boolean modEnabled = true;

    @Switch(
            title = "Remove Blank Messages",
            description = "Stop messages with no content from showing up in chat.",
            subcategory = "Cleanup"
    )
    public boolean removeBlankMessages = false;

    @Slider(
            title = "Increase Chat History Limit",
            description = "Increase the 100 message cap on chat limit history to a custom amount.",
            subcategory = "History",
            min = 100,
            max = 16384
    )
    public int increaseChatHistoryLimit = 1000;

    @Switch(
            title = "Don't Clear Chat History",
            description = "Skip clearing chat history when disconnecting from a world.",
            subcategory = "History"
    )
    public boolean dontClearChatHistory = true;

    @Switch(
            title = "Save Chat History",
            description = "Keep a copy of the chat on disk for each server and restore it when you connect.",
            subcategory = "History"
    )
    public boolean saveChatHistory = true;

    @Slider(
            title = "Save Chat History Interval",
            description = "How often the chat is written to disk. Measured in seconds.",
            subcategory = "History",
            min = 5, max = 60, step = 1
    )
    public int saveChatHistoryInterval = 30;

    @Switch(
            title = "Session Markers",
            description = "Show a divider stamped with the date and time whenever you connect to a server.",
            subcategory = "History"
    )
    public boolean sessionMarkers = true;

    @Switch(
            title = "Compact Chat",
            description = "Clean up the chat by stacking duplicate messages.",
            subcategory = "Compact Chat"
    )
    public boolean compactChat = true;

    @Switch(
            title = "Consecutive Compact Chat",
            description = "Only compact messages if they're consecutive.",
            subcategory = "Compact Chat"
    )
    public boolean consecutiveCompactChat;

    @Switch(
            title = "Don't Compact Screenshots",
            description = "Leave screenshot messages alone so each one keeps its own file link.",
            subcategory = "Compact Chat"
    )
    public boolean dontCompactScreenshots = true;

    @Slider(
            title = "Compact Chat Time",
            description = "Change the amount of time old messages take to stop being compacted. Measured in seconds.",
            subcategory = "Compact Chat",
            min = 1, max = 120
    )
    public int compactChatTime = 60;

    @Dropdown(
            title = "Compact Chat Format",
            description = "Change how the counter appended to compacted messages is formatted.",
            options = {"(2)", "[2]", "{2}", "<2>", "(x2)", "[x2]", "{x2}", "<x2>", "x2", "2x"},
            subcategory = "Compact Chat"
    )
    public int compactChatFormat = 0;

    @Color(
            title = "Compact Chat Color",
            description = "Change the color of the counter appended to compacted messages.",
            subcategory = "Compact Chat",
            alpha = false
    )
    public java.awt.Color compactChatColor = new java.awt.Color(0xAAAAAA);


    @Switch(
            title = "Chat Timestamps",
            description = "Add timestamps before a message.",
            subcategory = "Timestamps"
    )
    public boolean timestamps;

    @Dropdown(
            title = "Chat Timestamps Format",
            description = "Change the time format of Chat Timestamps.",
            options = {"12 Hour", "24 Hour"},
            subcategory = "Timestamps"
    )
    public int timestampsFormat = 0;

    @Dropdown(
            title = "Chat Timestamps Style",
            description = "Choose how Chat Timestamps should appear.",
            options = {"Always Present", "Message Hover"},
            subcategory = "Timestamps"
    )
    public int timestampsStyle = 0;

    @Dropdown(
            title = "Chat Timestamps Brackets",
            description = "Change the brackets that surround Chat Timestamps.",
            options = {"[12:00]", "(12:00)", "{12:00}", "<12:00>", "12:00", "Custom"},
            subcategory = "Timestamps"
    )
    public int timestampsBrackets = 0;

    @Text(
            title = "Custom Left Bracket",
            description = "The text placed before the time. Only used when Chat Timestamps Brackets is set to Custom.",
            subcategory = "Timestamps",
            placeholder = "["
    )
    public String timestampsLeftBracket = "[";

    @Text(
            title = "Custom Right Bracket",
            description = "The text placed after the time. Only used when Chat Timestamps Brackets is set to Custom.",
            subcategory = "Timestamps",
            placeholder = "]"
    )
    public String timestampsRightBracket = "]";

    @Color(
            title = "Chat Timestamps Color",
            description = "Change the color of Chat Timestamps.",
            subcategory = "Timestamps",
            alpha = false
    )
    public java.awt.Color timestampsColor = new java.awt.Color(0xAAAAAA);

    @Switch(
            title = "Only Show New Timestamps",
            description = "Only timestamp the first message of each new time, and align the rest below it. Has no effect when the style is Message Hover.",
            subcategory = "Timestamps"
    )
    public boolean onlyNewTimestamps;

    @Switch(
            title = "Show Seconds on Timestamps",
            description = "Show the seconds on a timestamped message.",
            subcategory = "Timestamps"
    )
    public boolean secondsOnTimestamps;


    @Switch(
            title = "Shift Chat",
            description = "Keep chat open while sending a message if Shift is held while pressing Enter.",
            subcategory = "QOL"
    )
    public boolean shiftChat;

    //? if > 1.8.9 {
    @Switch(
            title = "Bypass Command Length Limit",
            description = "Let commands go past the 256 character limit vanilla puts on chat.",
            subcategory = "Commands"
    )
    public boolean bypassCommandLimit = true;
    //?}

    //? if = 1.8.9 {
    /*@Switch(
            title = "Extended Chat Length",
            description = "Raise the chat and command limit from 100 to 256 characters in singleplayer and on Hypixel.",
            subcategory = "QOL"
    )
    public boolean extendedChatLength = true;
    *///?}

    //? if > 1.8.9 {
    @Switch(
            title = "Fuzzy Autocomplete",
            description = "Suggest commands that contain what you typed instead of only the ones starting with it.",
            subcategory = "Commands"
    )
    public boolean fuzzyAutocomplete = false;
    //?}

    @Switch(
            title = "Safe Chat Clicks",
            description = "Show the command or link that is run/opened on click. ",
            subcategory = "Safe Chat Clicks"
    )
    public boolean safeChatClicks;

    @Switch(
            title = "Safe Chat Clicks History",
            description = "Adds commands sent from clicking chat messages to the chat history.",
            subcategory = "Safe Chat Clicks"
    )
    public boolean safeChatClicksHistory;

    @Switch(
            title = "Image Preview",
            description = "Preview image links when hovering over a supported URL." +
                    "\nLinks to sites outside the trusted list only load after you hold the key shown in the preview, so senders cannot see your IP address just because you hovered." +
                    "\nHold Shift to fit the preview to the window.",
            subcategory = "Image Preview"
    )
    public boolean imagePreview = true;

    @Text(
            title = "Image Preview Trusted Sites",
            description = "Comma separated sites that load previews on hover without asking first. Subdomains are included. Every redirect must also stay on these sites.",
            subcategory = "Image Preview",
            placeholder = "imgur.com, cdn.discordapp.com"
    )
    public String imagePreviewTrustedHosts = "imgur.com, cdn.discordapp.com, media.discordapp.net";

    @Switch(
            title = "Image Preview IP Warning Accepted",
            description = "Turns on once you agree to the warning that loading images from sites outside the trusted list shares your IP address with them. Turn it off to see the warning again.",
            subcategory = "Image Preview"
    )
    public boolean imagePreviewWarningAccepted = false;

    @Slider(
            title = "Image Preview Width",
            description = "The % of screen width the small preview uses. Hold Shift to fit the image to the window instead.",
            subcategory = "Image Preview",
            min = 5, max = 50, step = 1
    )
    public float imagePreviewWidth = 25F;

    @Switch(
            title = "Mention Ping",
            description = "Play a sound when your username (or Hypixel nick) appears in chat.",
            subcategory = "Mention Ping"
    )
    public boolean playSoundOnMention = false;

    @Dropdown(
            title = "Mention Sound",
            description = "Sound played for a mention. Choose Custom to enter any sound ID.",
            options = {"Experience Orb", "Level Up", "Arrow Hit", "Click", "Pling", "Custom"},
            subcategory = "Mention Ping"
    )
    public int chatPingSound = ChatMentions.SOUND_EXPERIENCE_ORB;

    @Text(
            title = "Custom Sound ID",
            description = "Any registered sound ID, including resource-pack sounds. Falls back to Experience Orb if empty or unregistered.",
            subcategory = "Mention Ping",
            placeholder = "e.g. note.pling or minecraft:block.note_block.pling"
    )
    public String chatPingSoundCustom = "";

    @Switch(
            title = "Ping Exact Match",
            description = "Only ping when your name appears as a whole word instead of a substring.",
            subcategory = "Mention Ping"
    )
    public boolean chatPingExactMatch = false;

    @Switch(
            title = "Ping on Join Messages",
            description = "Also ping on lobby and game join lines containing your name.",
            subcategory = "Mention Ping"
    )
    public boolean chatPingJoins = false;

    @Slider(
            title = "Ping Volume",
            description = "Volume of the mention ping sound (scaled by Minecraft's sound volume settings).",
            subcategory = "Mention Ping",
            min = 0, max = 100, step = 1
    )
    public float chatPingVolume = 25F;
}
