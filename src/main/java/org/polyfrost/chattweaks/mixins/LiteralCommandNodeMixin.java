package org.polyfrost.chattweaks.mixins;

//? if > 1.8.9 {

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.polyfrost.chattweaks.ChatTweaks;
import org.polyfrost.chattweaks.util.ChatUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.concurrent.CompletableFuture;

@Mixin(value = LiteralCommandNode.class, remap = false)
public abstract class LiteralCommandNodeMixin {
    @Shadow
    @Final
    private String literal;

    @Shadow
    @Final
    private String literalLowerCase;

    @WrapMethod(method = "listSuggestions")
    private CompletableFuture<Suggestions> chattweaks$inline$fuzzySuggestions(CommandContext<?> context, SuggestionsBuilder builder, Operation<CompletableFuture<Suggestions>> original) {
        if (chattweaks$fuzzyOnly(builder.getRemainingLowerCase())) {
            return builder.suggest(this.literal).buildFuture();
        }
        return original.call(context, builder);
    }

    @Unique
    private boolean chattweaks$fuzzyOnly(String typed) {
        return ChatTweaks.config != null && ChatTweaks.config.modEnabled && ChatTweaks.config.fuzzyAutocomplete
                && !this.literalLowerCase.startsWith(typed) && ChatUtils.fuzzyMatches(this.literalLowerCase, typed);
    }
}
//?}
