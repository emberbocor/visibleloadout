package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.EquipmentPanel;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryScreen.class)
public abstract class InventoryMixin {
    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$release(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (((EquipmentPanel.Host) this).visibleloadout$panel().release(event.button())) cir.setReturnValue(true);
    }
}
