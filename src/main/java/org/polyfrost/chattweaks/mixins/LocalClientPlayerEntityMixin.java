package org.polyfrost.chattweaks.mixins;

//? if = 1.8.9 {
/*import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import org.polyfrost.chattweaks.features.ChatMentions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalClientPlayerEntity.class)
public class LocalClientPlayerEntityMixin {
    @Inject(method = "sendChat", at = @At("HEAD"))
    private void chattweaks$recordOutgoingChat(String message, CallbackInfo ci) {
        ChatMentions.recordOutgoing(message);
    }
}
*///?}
