package io.github.emberbocor.visibleloadout.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CapeLayer.class)
public abstract class CapeMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
            at = @At("HEAD"), cancellable = true)
    private void visibleloadout$cape(PoseStack pose, SubmitNodeCollector buffers, int light, AvatarRenderState player,
                                    float yaw, float pitch, CallbackInfo ci) {
        if (GearLayer.hideCape(player)) ci.cancel();
    }
}
