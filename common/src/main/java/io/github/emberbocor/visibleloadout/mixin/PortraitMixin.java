package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPortraitWidget.class)
public abstract class PortraitMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
    private static void visibleloadout$preview(CallbackInfoReturnable<?> ci) {
        if (ci.getReturnValue() instanceof GearLayer.State state) {
            var frame = state.visibleloadout$frame();
            if (frame != null) state.visibleloadout$frame(new GearLayer.Frame(frame.player(), frame.partial(), true));
        }
    }
}
