package org.polyfrost.chattweaks.mixins;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
//? if = 1.8.9 {
/*import net.minecraft.text.LiteralText;
import org.polyfrost.chattweaks.util.ChatUtils;
import org.polyfrost.chattweaks.util.StyleState;
*///?}
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.ChatCompat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if = 1.8.9
//import java.util.Objects;

@Mixin(Style.class)
//? if > 1.8.9 {
public abstract class StyleMixin {
//?} else
//public abstract class StyleMixin implements StyleState {

    @Shadow
    //? if > 1.8.9
    @Final
    ClickEvent clickEvent;

    //? if = 1.8.9 {
    /*@Shadow
    private ChatFormatting color;

    @Shadow
    private Boolean bold;

    @Shadow
    private Boolean italic;

    @Shadow
    private Boolean underlined;

    @Shadow
    private Boolean strikethrough;

    @Shadow
    private Boolean obfuscated;

    @Shadow
    private HoverEvent hoverEvent;

    @Shadow
    private String insertion;

    @Override
    public int chattweaks$fingerprint() {
        int hash = Objects.hash(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, insertion);
        if (hoverEvent == null) {
            return hash;
        }
        return 31 * (31 * hash + hoverEvent.getAction().hashCode()) + ChatUtils.fingerprint(hoverEvent.getValue());
    }
    *///?}

    @Inject(method = "getHoverEvent", at = @At("RETURN"), cancellable = true)
    private void chattweaks$safeChatClicks(CallbackInfoReturnable<HoverEvent> cir) {
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.safeChatClicks) {
            return;
        }
        ClickEvent event = this.clickEvent;
        if (event == null) {
            return;
        }
        String value = ChatCompat.safeClickValue(event);
        if (value == null) {
            return;
        }

        String verb = ChatCompat.isRunCommand(event) ? "Runs " : "Opens ";
        //? if > 1.8.9 {
        MutableComponent hint = Component.literal(verb).withStyle(ChatFormatting.GRAY)
                .append(Component.literal(value).withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(" on click.").withStyle(ChatFormatting.GRAY));
        //?} else {
        /*Component hint = new LiteralText(verb).setStyle(new Style().setColor(ChatFormatting.GRAY))
                .append(new LiteralText(value).setStyle(new Style().setColor(ChatFormatting.YELLOW)))
                .append(new LiteralText(" on click.").setStyle(new Style().setColor(ChatFormatting.GRAY)));
        *///?}

        HoverEvent current = cir.getReturnValue();
        if (current == null) {
            cir.setReturnValue(ChatCompat.showText(hint));
            return;
        }
        Component existing = ChatCompat.showTextValue(current);
        if (existing != null) {
            if (existing.getString().contains(" on click.")) {
                return;
            }
            cir.setReturnValue(ChatCompat.showText(existing.copy().append("\n").append(hint)));
        }
    }
}
