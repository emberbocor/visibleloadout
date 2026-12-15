package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.FloatingMotion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class TeleportMixin {
    @Inject(method = "handleMovePlayer", at = @At("RETURN"))
    private void visibleloadout$local(CallbackInfo ci) {
        var player = Minecraft.getInstance().player;
        if (player != null) FloatingMotion.of(player).reset();
    }

    @Inject(method = "handleMoveEntity", at = @At("RETURN"))
    private void visibleloadout$relative(ClientboundMoveEntityPacket packet, CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        if (level != null && packet.hasPosition() && packet.getEntity(level) instanceof AbstractClientPlayer player) {
            FloatingMotion.of(player).remotePosition(player);
        }
    }

    @Inject(method = "handleEntityPositionSync", at = @At("RETURN"))
    private void visibleloadout$sync(ClientboundEntityPositionSyncPacket packet, CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(packet.id()) instanceof AbstractClientPlayer player) {
            FloatingMotion.of(player).remotePosition(player);
        }
    }

    @Inject(method = "handleTeleportEntity", at = @At("RETURN"))
    private void visibleloadout$remote(ClientboundTeleportEntityPacket packet, CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(packet.id()) instanceof AbstractClientPlayer player) {
            FloatingMotion.of(player).reset();
        }
    }
}
