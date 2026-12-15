package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin implements GearLayer.FirstPersonFrame {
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

    @Override
    public AvatarRenderState visibleloadout$takeLocal() {
        AvatarRenderState state = visibleloadout$local;
        visibleloadout$local = null;
        return state;
    }
}
