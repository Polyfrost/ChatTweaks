package org.polyfrost.chattweaks.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.Nullable;

//? if <=1.21.10
//import java.util.Locale;

public final class ChatCompat {
    @Nullable
    public static String safeClickValue(ClickEvent event) {
        //? if >=1.21.5 {
        if (event instanceof ClickEvent.OpenUrl u) return u.uri().toString();
        if (event instanceof ClickEvent.OpenFile f) return f.path();
        if (event instanceof ClickEvent.RunCommand r) return r.command();
        return null;
        //?} else {
        /*ClickEvent.Action action = event.getAction();
        if (action == ClickEvent.Action.OPEN_URL || action == ClickEvent.Action.OPEN_FILE || action == ClickEvent.Action.RUN_COMMAND) {
            return event.getValue();
        }
        return null;
        *///?}
    }

    public static boolean isRunCommand(ClickEvent event) {
        //? if >=1.21.5 {
        return event instanceof ClickEvent.RunCommand;
        //?} else {
        /*return event.getAction() == ClickEvent.Action.RUN_COMMAND;
        *///?}
    }

    public static boolean isOpenFile(ClickEvent event) {
        //? if >=1.21.5 {
        return event instanceof ClickEvent.OpenFile;
        //?} else {
        /*return event.getAction() == ClickEvent.Action.OPEN_FILE;
        *///?}
    }

    public static boolean isOpenUrl(ClickEvent event) {
        //? if >=1.21.5 {
        return event instanceof ClickEvent.OpenUrl;
        //?} else {
        /*return event.getAction() == ClickEvent.Action.OPEN_URL;
        *///?}
    }

    public static HoverEvent showText(Component text) {
        //? if >=1.21.5 {
        return new HoverEvent.ShowText(text);
        //?} else {
        /*return new HoverEvent(HoverEvent.Action.SHOW_TEXT, text);
        *///?}
    }

    @Nullable
    public static Component showTextValue(@Nullable HoverEvent hover) {
        if (hover == null) {
            return null;
        }
        //? if >=1.21.5 {
        return hover instanceof HoverEvent.ShowText st ? st.value() : null;
        //?} else {
        /*//~ if =1.8.9 'getValue(HoverEvent.Action.SHOW_TEXT)' -> 'getValue()'
        return hover.getAction() == HoverEvent.Action.SHOW_TEXT ? hover.getValue(HoverEvent.Action.SHOW_TEXT) : null;
        *///?}
    }

    public static boolean isShiftDown() {
        //? if >=1.21.10 {
        return Minecraft.getInstance().hasShiftDown();
        //?} else {
        /*return Screen.hasShiftDown();
        *///?}
    }

    public static boolean isControlDown() {
        //? if >=1.21.10 {
        return Minecraft.getInstance().hasControlDown();
        //?} elif > 1.8.9 {
        /*return Screen.hasControlDown();
        *///?} else {
        /*return Screen.isControlDown();
        *///?}
    }

    public static String controlKeyName() {
        //? if <=1.21.10 {
        /*if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("mac")) {
            return "Cmd";
        }
        *///?}
        return "Ctrl";
    }

    public static void setScreen(@Nullable Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        //? if >=26.2 {
        mc.gui.setScreen(screen);
        //?} elif > 1.8.9 {
        /*mc.setScreen(screen);
        *///?} else {
        /*mc.openScreen(screen);
        *///?}
    }

    public static ChatComponent getChat() {
        Minecraft mc = Minecraft.getInstance();
        //? if >=26.2 {
        return mc.gui.hud.getChat();
        //?} else {
        /*return mc.gui.getChat();
        *///?}
    }

    public static void rescaleChat() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        mc.execute(() -> {
            if (mc.gui != null) {
                //~ if =1.8.9 'rescaleChat' -> 'refreshTrimmedMessages'
                getChat().rescaleChat();
            }
        });
    }

    public static int getGuiTicks() {
        Minecraft mc = Minecraft.getInstance();
        //? if >=26.2 {
        return mc.gui.hud.getGuiTicks();
        //?} else {
        /*return mc.gui.getGuiTicks();
        *///?}
    }

    @Nullable
    public static Screen getScreen() {
        Minecraft mc = Minecraft.getInstance();
        //? if >=26.2 {
        return mc.gui.screen();
        //?} else {
        /*return mc.screen;
        *///?}
    }

    public static void addRecentChat(String command) {
        getChat().addRecentChat(command);
    }

    @Nullable
    public static Style hoveredChatStyle(double mouseX, double mouseY) {
        //? if >=1.21.11 || =1.8.9 {
        return null;
        //?} else {
        /*return getChat().getClickedComponentStyleAt(mouseX, mouseY);
        *///?}
    }
}
