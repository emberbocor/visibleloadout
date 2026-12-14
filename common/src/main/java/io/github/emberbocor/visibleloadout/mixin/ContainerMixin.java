package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import io.github.emberbocor.visibleloadout.client.EquipmentPanel;
import java.util.BitSet;
import java.util.Set;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class ContainerMixin implements EquipmentPanel.Host {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected boolean isQuickCrafting;
    @Shadow @Final protected Set<Slot> quickCraftSlots;
    @Shadow public abstract void clearDraggingState();
    @Unique private final BitSet visibleloadout$blocked = new BitSet();
    @Unique private EquipmentPanel visibleloadout$equipment;

    @Override
    public EquipmentPanel visibleloadout$panel() {
        if (visibleloadout$equipment == null) visibleloadout$equipment = new EquipmentPanel();
        visibleloadout$equipment.layout((AbstractContainerScreen<?>) (Object) this, leftPos, topPos);
        return visibleloadout$equipment;
    }

    @Unique
    private boolean visibleloadout$supported() {
        return (Object) this instanceof InventoryScreen || (Object) this instanceof CreativeModeInventoryScreen;
    }

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V"))
    private void visibleloadout$draw(GuiGraphics gui, int mx, int my, float delta, CallbackInfo ci) {
        if (!visibleloadout$supported()) return;
        gui.pose().pushPose();
        gui.pose().translate(-leftPos, -topPos, 0);
        visibleloadout$panel().render((AbstractContainerScreen<?>) (Object) this, gui, mx, my, leftPos, topPos);
        gui.pose().popPose();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$click(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        if (visibleloadout$supported() && visibleloadout$panel().click(
                (AbstractContainerScreen<?>) (Object) this, x, y, button, leftPos, topPos)) {
            cir.setReturnValue(true);
        }
    }

    // Let Screen dispatch buttons, tabs and search fields before vanilla begins a slot gesture.
    @Inject(method = "mouseClicked", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;findSlot(DD)Lnet/minecraft/world/inventory/Slot;"),
            cancellable = true)
    private void visibleloadout$press(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        boolean pending = ClientGear.pending();
        if (button >= 0) visibleloadout$blocked.set(button, pending);
        if (pending) {
            visibleloadout$cancelGesture();
            cir.setReturnValue(true);
        }
    }

    @Unique
    private void visibleloadout$cancelGesture() {
        isQuickCrafting = false;
        quickCraftSlots.clear();
        clearDraggingState();
    }

    @Inject(method = "mouseReleased", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;findSlot(DD)Lnet/minecraft/world/inventory/Slot;"),
            cancellable = true)
    private void visibleloadout$end(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        boolean blocked = button >= 0 && visibleloadout$blocked.get(button);
        if (blocked) visibleloadout$blocked.clear(button);
        if (blocked || ClientGear.pending()) {
            visibleloadout$cancelGesture();
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$slot(CallbackInfo ci) {
        if (ClientGear.pending()) ci.cancel();
    }

    @Inject(method = "checkHotbarKeyPressed", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$hotbar(int key, int scan, CallbackInfoReturnable<Boolean> cir) {
        if (ClientGear.pending()) cir.setReturnValue(false);
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$drag(double x, double y, int button, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        if (ClientGear.pending() || button >= 0 && visibleloadout$blocked.get(button)) {
            if (button >= 0) visibleloadout$blocked.set(button);
            visibleloadout$cancelGesture();
            cir.setReturnValue(true);
        } else if (visibleloadout$supported() && visibleloadout$panel().dragging(button)) cir.setReturnValue(true);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$key(int key, int scan, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (visibleloadout$supported() && visibleloadout$panel().key(key, scan)) cir.setReturnValue(true);
    }
}
