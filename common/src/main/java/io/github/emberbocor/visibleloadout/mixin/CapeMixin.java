package io.github.emberbocor.visibleloadout.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CapeLayer.class)
public abstract class CapeMixin {
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V",
            at = @At("HEAD"), cancellable = true)
    private void visibleloadout$cape(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                    float swing, float amount, float partial, float age, float yaw, float pitch, CallbackInfo ci) {
        if (GearLayer.hideCape(player)) ci.cancel();
    }
}
