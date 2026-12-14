package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderBuffers;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow @Final private RenderBuffers renderBuffers;

    // World projection, camera rotation and entity depth are active until vanilla flushes this batch.
    @Inject(method = "renderLevel", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endLastBatch()V"))
    private void visibleloadout$floating(DeltaTracker time, boolean outline, Camera camera, GameRenderer renderer,
                                         LightTexture light, Matrix4f view, Matrix4f projection, CallbackInfo ci) {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || camera.getEntity() != player || camera.isDetached()
                || !client.options.getCameraType().isFirstPerson() || GearLayer.preview) return;
        if (client.getEntityRenderDispatcher().getRenderer(player) instanceof GearLayer.FirstPerson layer) {
            float partial = time.getGameTimeDeltaPartialTick(!player.level().tickRateManager().isEntityFrozen(player));
            layer.visibleloadout$renderFloating(player, partial, camera, renderBuffers.bufferSource());
        }
    }
}
