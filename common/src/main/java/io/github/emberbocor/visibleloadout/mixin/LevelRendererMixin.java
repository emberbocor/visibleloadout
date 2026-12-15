package io.github.emberbocor.visibleloadout.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Unique private AvatarRenderState visibleloadout$local;

    @Inject(method = "extractVisibleEntities", at = @At("TAIL"))
    private void visibleloadout$extract(Camera camera, Frustum frustum, DeltaTracker time, LevelRenderState level, CallbackInfo ci) {
        visibleloadout$local = null;
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || camera.entity() != player || camera.isDetached()
                || !client.options.getCameraType().isFirstPerson()) return;
        float partial = time.getGameTimeDeltaPartialTick(!player.level().tickRateManager().isEntityFrozen(player));
        if (client.getEntityRenderDispatcher().extractEntity(player, partial) instanceof AvatarRenderState state) {
            visibleloadout$local = state;
        }
    }

    @Inject(method = "submitEntities", at = @At("TAIL"))
    private void visibleloadout$submit(PoseStack pose, LevelRenderState level, SubmitNodeCollector collector, CallbackInfo ci) {
        AvatarRenderState state = visibleloadout$local;
        visibleloadout$local = null;
        var client = Minecraft.getInstance();
        if (state != null && client.getEntityRenderDispatcher().getRenderer(state) instanceof GearLayer.FirstPerson layer) {
            layer.visibleloadout$renderFloating(state, client.gameRenderer.getMainCamera(), collector);
        }
    }
}
