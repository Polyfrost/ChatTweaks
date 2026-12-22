package org.polyfrost.chattweaks.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
//? if = 1.8.9
//import net.minecraft.text.LiteralText;
import org.jspecify.annotations.Nullable;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.ChatCompat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Style.class)
public abstract class StyleMixin {

    @Shadow
    //? if > 1.8.9
    @Final
    ClickEvent clickEvent;

    @ModifyReturnValue(method = "getHoverEvent", at = @At("RETURN"))
    @Nullable
    private HoverEvent chattweaks$safeChatClicks(@Nullable HoverEvent current) {
        if (!ChatTweaks.config.modEnabled || !ChatTweaks.config.safeChatClicks) {
            return current;
        }
        ClickEvent event = this.clickEvent;
        if (event == null) {
            return current;
        }
        String value = ChatCompat.safeClickValue(event);
        if (value == null) {
            return current;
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

        if (current == null) {
            return ChatCompat.showText(hint);
        }
        Component existing = ChatCompat.showTextValue(current);
        if (existing == null || existing.getString().contains(" on click.")) {
            return current;
        }
        return ChatCompat.showText(existing.copy().append("\n").append(hint));
    }
}
