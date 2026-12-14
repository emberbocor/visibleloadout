package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.EquipmentPanel;
import io.github.emberbocor.visibleloadout.client.GearLayer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryScreen.class)
public abstract class InventoryMixin {
    @Inject(method = "renderEntityInInventory", at = @At("HEAD"))
    private static void visibleloadout$previewStart(CallbackInfo ci) {
        GearLayer.preview = true;
    }

    @Inject(method = "renderEntityInInventory", at = @At("RETURN"))
    private static void visibleloadout$previewEnd(CallbackInfo ci) {
        GearLayer.preview = false;
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$release(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if (((EquipmentPanel.Host) this).visibleloadout$panel().release(button)) cir.setReturnValue(true);
    }

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$inside(double x, double y, int left, int top, int button, CallbackInfoReturnable<Boolean> cir) {
        if (((EquipmentPanel.Host) this).visibleloadout$panel().contains(x, y)) cir.setReturnValue(false);
    }
}
