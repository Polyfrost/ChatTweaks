package org.polyfrost.chattweaks.mixins;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.ChatCompat;
import org.polyfrost.chattweaks.util.ChatUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {

    // Error Prone can't see that writes to a shadow field reach EditBox, which reads it
    @SuppressWarnings("UnusedVariable")
    @Shadow
    private int maxLength;

    @Shadow
    public abstract String getValue();

    @Inject(method = "insertText", at = @At("HEAD"))
    private void chattweaks$raiseLimitForInsert(String text, CallbackInfo ci) {
        String value = getValue();
        //? if > 1.8.9 {
        chattweaks$updateChatLimit(ChatUtils.isCommand(value) || (value.isEmpty() && ChatUtils.isCommand(text)));
        //?} else {
        /*chattweaks$updateChatLimit();
        this.maxLength = Math.max(this.maxLength, value.length());
        *///?}
    }

    @Inject(method = "setValue", at = @At("HEAD"))
    private void chattweaks$raiseLimitForValue(String value, CallbackInfo ci) {
        //~ if =1.8.9 'chattweaks$updateChatLimit(ChatUtils.isCommand(value))' -> 'chattweaks$updateChatLimit()'
        chattweaks$updateChatLimit(ChatUtils.isCommand(value));
    }

    // only the chat screen's own input box gets the command limit
    @SuppressWarnings("ReferenceEquality")
    @Unique
    //? if > 1.8.9 {
    private void chattweaks$updateChatLimit(boolean command) {
    //?} else
    //private void chattweaks$updateChatLimit() {
        if (ChatTweaks.config == null || !ChatTweaks.config.modEnabled) {
            return;
        }
        if (!(ChatCompat.getScreen() instanceof ChatScreen screen)) {
            return;
        }
        if (screen.input != (Object) this) {
            return;
        }
        //? if = 1.8.9 {
        /*this.maxLength = ChatUtils.chatLimit();
        *///?} else {
        if (ChatTweaks.config.bypassCommandLimit) {
            this.maxLength = command ? ChatUtils.COMMAND_LIMIT : ChatUtils.VANILLA_CHAT_LIMIT;
        }
        //?}
    }
}
