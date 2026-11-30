package org.polyfrost.chattweaks.mixins;

//? if > 1.8.9 {
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.polyfrost.chattweaks.features.ChatMentions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Inject(method = "sendChat", at = @At("HEAD"))
    private void chattweaks$recordOutgoingChat(String message, CallbackInfo ci) {
        ChatMentions.recordOutgoing(message);
    }

    @Inject(method = "sendCommand", at = @At("HEAD"))
    private void chattweaks$recordOutgoingCommand(String command, CallbackInfo ci) {
        if (command != null && !command.isEmpty()) {
            ChatMentions.recordOutgoing("/" + command);
        }
    }
}
//?}
