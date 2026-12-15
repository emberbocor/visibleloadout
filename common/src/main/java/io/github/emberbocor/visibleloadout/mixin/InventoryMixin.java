package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.EquipmentPanel;
import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryScreen.class)
public abstract class InventoryMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
    private static void visibleloadout$preview(CallbackInfoReturnable<?> ci) {
        if (ci.getReturnValue() instanceof GearLayer.State state) {
            var frame = state.visibleloadout$frame();
            if (frame != null) state.visibleloadout$frame(new GearLayer.Frame(frame.player(), frame.partial(), true));
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$release(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (((EquipmentPanel.Host) this).visibleloadout$panel().release(event.button())) cir.setReturnValue(true);
    }
}
