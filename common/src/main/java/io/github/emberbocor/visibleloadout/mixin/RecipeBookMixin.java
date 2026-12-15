package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.EquipmentPanel;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractRecipeBookScreen.class)
public abstract class RecipeBookMixin implements EquipmentPanel.RecipeHost {
    @Shadow @Final private RecipeBookComponent<?> recipeBookComponent;

    @Override
    public boolean visibleloadout$bookOpen() {
        return recipeBookComponent.isVisible();
    }

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$inside(double x, double y, int left, int top, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen && ((EquipmentPanel.Host) this).visibleloadout$panel().contains(x, y)) cir.setReturnValue(false);
    }
}
