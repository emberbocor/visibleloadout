package io.github.emberbocor.visibleloadout.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "submitEntities", at = @At("TAIL"))
    private void visibleloadout$submit(PoseStack pose, LevelRenderState level, SubmitNodeCollector collector, CallbackInfo ci) {
        var client = Minecraft.getInstance();
        AvatarRenderState state = ((GearLayer.FirstPersonFrame) client.levelExtractor).visibleloadout$takeLocal();
        if (state != null && client.getEntityRenderDispatcher().getRenderer(state) instanceof GearLayer.FirstPerson layer) {
            layer.visibleloadout$renderFloating(state, client.gameRenderer.mainCamera(), collector);
        }
    }
}
