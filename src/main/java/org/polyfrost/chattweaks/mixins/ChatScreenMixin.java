package org.polyfrost.chattweaks.mixins;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//?} else {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
*///?}
//? if >=26.1
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
//? if <26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.screens.ChatScreen;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.features.ImagePreview;
import org.polyfrost.chattweaks.util.ChatCompat;
import org.polyfrost.chattweaks.util.ChatUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if > 1.8.9
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >=1.21.10 {
import net.minecraft.client.input.KeyEvent;
//?} else {
/*import net.minecraft.client.gui.screens.Screen;
*///?}

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Shadow
    public EditBox input;

    // only written here, vanilla reads it
    @SuppressWarnings("UnusedVariable")
    @Shadow
    private String historyBuffer;

    @Shadow
    public int historyPos;

    //? if >=26.1 {
    @Shadow
    private CommandSuggestions commandSuggestions;
    //?}

    //? if > 1.8.9 {
    @Shadow
    public abstract void handleChatInput(String msg, boolean addToRecent);
    //?}

    //? if = 1.8.9 {
    /*@Inject(method = "render", at = @At("TAIL"))
    private void chattweaks$renderImagePreview(int mouseX, int mouseY, float delta, CallbackInfo ci) {
        GuiGraphics graphics = new GuiGraphics();
    *///?} elif <26.1 {
    /*@Inject(method = "render", at = @At("TAIL"))
    private void chattweaks$renderImagePreview(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
    *///?} elif <26.4 {
    /*@Inject(method = "extractRenderState", at = @At("TAIL"))
    private void chattweaks$renderImagePreview(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
    *///?} else {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void chattweaks$renderImagePreview(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
    //?}
        ImagePreview.render(graphics, mouseX, mouseY);
    }

    //? if > 1.8.9 {
    @ModifyReturnValue(method = "normalizeChatMessage", at = @At("RETURN"))
    private String chattweaks$keepLongCommands(String normalized, String message) {
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.bypassCommandLimit) {
            return normalized;
        }
        String untrimmed = ChatUtils.normalizeUntrimmed(message);
        return ChatUtils.isCommand(untrimmed) && untrimmed.length() > ChatUtils.VANILLA_CHAT_LIMIT ? untrimmed : normalized;
    }
    //?}

    // vanilla only resets the history position when chat opens
    @Unique
    private void chattweaks$resetInput() {
        this.input.setValue("");
        this.historyBuffer = "";
        this.historyPos = ChatCompat.getChat().getRecentChat().size();
    }

    //? if = 1.8.9 {
    /*// vanilla sends the message itself, so other mods' hooks on that still apply
    @WrapWithCondition(method = "keyPressed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private boolean chattweaks$shiftChat(Minecraft minecraft, Screen screen, char chr, int keyCode) {
        if (ChatTweaks.config.modEnabled && ChatTweaks.config.shiftChat && Screen.hasShiftDown() && (keyCode == 28 || keyCode == 156)) {
            chattweaks$resetInput();
            return false;
        }
        return true;
    }
    *///?} elif >=1.21.10 {
    // a later order lets other mods' search boxes take the key first
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true, order = 1100)
    private void chattweaks$shiftChat(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (chattweaks$sendKeepingChat(event.hasShiftDown() && event.isConfirmation())) {
            cir.setReturnValue(true);
        }
    }
    //?} else {
    /*// a later order lets other mods' search boxes take the key first
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true, order = 1100)
    private void chattweaks$shiftChat(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (chattweaks$sendKeepingChat(Screen.hasShiftDown() && (keyCode == 257 || keyCode == 335))) {
            cir.setReturnValue(true);
        }
    }
    *///?}

    //? if > 1.8.9 {
    @Unique
    private boolean chattweaks$sendKeepingChat(boolean shiftEnter) {
        if (!shiftEnter || !ChatTweaks.config.modEnabled || !ChatTweaks.config.shiftChat) {
            return false;
        }
        //? if >=26.1 {
        if (!commandSuggestions.hasAllowedInput()) {
            return false;
        }
        //?}
        handleChatInput(input.getValue(), true);
        chattweaks$resetInput();
        return true;
    }
    //?}
}
