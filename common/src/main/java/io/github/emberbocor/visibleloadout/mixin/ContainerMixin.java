package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import io.github.emberbocor.visibleloadout.client.EquipmentPanel;
import java.util.BitSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class ContainerMixin implements EquipmentPanel.Host {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow private boolean isQuickCrafting;
    @Shadow @Final protected Set<SlotWidget> quickCraftSlots;
    @Unique private final BitSet visibleloadout$blocked = new BitSet();
    @Unique private final Set<Integer> visibleloadout$blockedKeys = new HashSet<>();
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

    @Inject(method = "extractContents", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractLabels(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void visibleloadout$draw(GuiGraphicsExtractor gui, CallbackInfo ci) {
        if (!visibleloadout$supported()) return;
        gui.pose().pushMatrix();
        gui.pose().translate(-leftPos, -topPos);
        visibleloadout$panel().render((AbstractContainerScreen<?>) (Object) this, gui, gui.mouseX(), gui.mouseY(), leftPos, topPos);
        gui.pose().popMatrix();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$click(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (visibleloadout$supported() && visibleloadout$panel().click(
                (AbstractContainerScreen<?>) (Object) this, event.x(), event.y(), event.button(), event.hasShiftDown(), leftPos, topPos)) {
            cir.setReturnValue(true);
        }
    }

    // Let Screen dispatch buttons, tabs and search fields before vanilla begins a slot gesture.
    @Inject(method = "mouseClicked", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getHoveredSlot()Lnet/minecraft/client/gui/components/inventory/SlotWidget;"),
            cancellable = true)
    private void visibleloadout$press(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        int button = event.button();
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
    }

    @Inject(method = "mouseReleased", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getHoveredSlot()Lnet/minecraft/client/gui/components/inventory/SlotWidget;"),
            cancellable = true)
    private void visibleloadout$end(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        int button = event.button();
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
    private void visibleloadout$hotbar(KeyEvent key, CallbackInfoReturnable<Boolean> cir) {
        if (ClientGear.pending()) cir.setReturnValue(false);
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$drag(MouseButtonEvent event, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        int button = event.button();
        if (ClientGear.pending() || button >= 0 && visibleloadout$blocked.get(button)) {
            if (button >= 0) visibleloadout$blocked.set(button);
            visibleloadout$cancelGesture();
            cir.setReturnValue(true);
        } else if (visibleloadout$supported() && visibleloadout$panel().dragging(button)) cir.setReturnValue(true);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void visibleloadout$key(KeyEvent key, CallbackInfoReturnable<Boolean> cir) {
        if (visibleloadout$supported() && visibleloadout$panel().key(key)) cir.setReturnValue(true);
    }

    // A focused slot can start a keyboard drag on press and commit it on release.
    @Inject(method = "keyPressed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getFocusedSlotWidget()Lnet/minecraft/client/gui/components/inventory/SlotWidget;"),
            cancellable = true)
    private void visibleloadout$selection(KeyEvent key, CallbackInfoReturnable<Boolean> cir) {
        if (!key.isSelection()) return;
        if (!key.repeat()) visibleloadout$blockedKeys.remove(key.key());
        if (ClientGear.pending() || visibleloadout$blockedKeys.contains(key.key())) {
            visibleloadout$blockedKeys.add(key.key());
            visibleloadout$cancelGesture();
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "keyReleased", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getFocusedSlotWidget()Lnet/minecraft/client/gui/components/inventory/SlotWidget;"),
            cancellable = true)
    private void visibleloadout$selectionEnd(KeyEvent key, CallbackInfoReturnable<Boolean> cir) {
        if (visibleloadout$blockedKeys.remove(key.key()) || ClientGear.pending()) {
            visibleloadout$cancelGesture();
            cir.setReturnValue(true);
        }
    }
}
