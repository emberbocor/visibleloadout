package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class InventoryActionMixin {
    // Recipe selection and Creative listener updates can bypass screen slotClicked,
    // including a broadcast when the Creative inventory is opened again.
    @Inject(method = {"handlePlaceRecipe", "handleInventoryMouseClick", "handleCreativeModeItemAdd", "handleCreativeModeItemDrop"},
            at = @At("HEAD"), cancellable = true)
    private void visibleloadout$inventoryAction(CallbackInfo ci) {
        if (ClientGear.pending()) ci.cancel();
    }
}
