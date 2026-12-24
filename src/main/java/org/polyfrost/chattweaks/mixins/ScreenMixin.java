package org.polyfrost.chattweaks.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
//? if = 1.8.9
//import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.jspecify.annotations.Nullable;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.ChatCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Screen.class)
public abstract class ScreenMixin {

    //? if >=1.21.11 {
    @Inject(method = "defaultHandleGameClickEvent", at = @At("HEAD"))
    private static void chattweaks$safeChatClicksHistory(@Nullable ClickEvent clickEvent, Minecraft minecraft, @Nullable Screen screen, CallbackInfo ci) {
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.safeChatClicksHistory || !(screen instanceof ChatScreen) || clickEvent == null) {
            return;
        }
        String command = ChatCompat.isRunCommand(clickEvent) ? ChatCompat.safeClickValue(clickEvent) : null;
        if (command != null) {
            ChatCompat.addRecentChat(command);
        }
    }
    //?} elif > 1.8.9 {
    /*@Inject(method = "handleComponentClicked", at = @At("HEAD"))
    private void chattweaks$safeChatClicksHistory(@Nullable Style style, CallbackInfoReturnable<Boolean> cir) {
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.safeChatClicksHistory || style == null || !((Object) this instanceof ChatScreen)) {
            return;
        }
        ClickEvent clickEvent = style.getClickEvent();
        String command = clickEvent != null && ChatCompat.isRunCommand(clickEvent) ? ChatCompat.safeClickValue(clickEvent) : null;
        if (command != null) {
            ChatCompat.addRecentChat(command);
        }
    }
    *///?} else {
    /*@Inject(method = "handleClickEvent", at = @At("HEAD"))
    private void chattweaks$safeChatClicksHistory(@Nullable Component component, CallbackInfoReturnable<Boolean> cir) {
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.safeChatClicksHistory || component == null || !((Object) this instanceof ChatScreen)) {
            return;
        }
        ClickEvent clickEvent = component.getStyle().getClickEvent();
        String command = clickEvent != null && ChatCompat.isRunCommand(clickEvent) ? ChatCompat.safeClickValue(clickEvent) : null;
        if (command != null) {
            ChatCompat.addRecentChat(command);
        }
    }
    *///?}
}
