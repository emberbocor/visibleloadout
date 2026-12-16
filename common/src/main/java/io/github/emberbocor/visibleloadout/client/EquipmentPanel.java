package io.github.emberbocor.visibleloadout.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import io.github.emberbocor.visibleloadout.Gear;
import io.github.emberbocor.visibleloadout.Loadout;
import io.github.emberbocor.visibleloadout.Request.Action;
import io.github.emberbocor.visibleloadout.VisibleLoadout;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class EquipmentPanel {
    public interface RecipeHost {
        boolean visibleloadout$bookOpen();
    }

    public interface Host {
        EquipmentPanel visibleloadout$panel();
    }

    private final ItemStack buttonIcon = new ItemStack(Items.IRON_SWORD);
    private final Minecraft client = Minecraft.getInstance();
    private final ClientConfig config = ClientConfig.INSTANCE;
    private int x;
    private int y;
    private int selected = -1;
    private int hover = -1;
    private int pressed = -1;
    private long start;
    private float from;
    private boolean creative;
    private boolean visible;

    public void layout(AbstractContainerScreen<?> screen, int left, int top) {
        creative = screen instanceof CreativeModeInventoryScreen;
        visible = client.player != null && !client.player.isSpectator()
                && (screen instanceof InventoryScreen inventory && !((RecipeHost) inventory).visibleloadout$bookOpen()
                || screen instanceof CreativeModeInventoryScreen tabs && tabs.isInventoryOpen());
        x = Math.max(0, left - 28);
        y = top + (creative ? 4 : 6);
        if (!visible) {
            selected = -1;
            hover = -1;
            start = 0;
        }
    }

    private float progress() {
        float target = config.panelOpen ? 1 : 0;
        if (start == 0) return target;
        float elapsed = Math.min(1, (Util.getMillis() - start) / 150F);
        return from + (target - from) * elapsed;
    }

    private boolean active() {
        return visible && config.panelOpen && progress() == 1;
    }

    public boolean contains(double mx, double my) {
        return visible && mx >= x && mx < x + 24 && my >= y
                && my < y + (config.panelOpen || progress() > 0 ? 116 : 20);
    }

    private int slotAt(double mx, double my) {
        if (!active() || mx < x + 3 || mx >= x + 21 || my < y + 23 || my >= y + 113) return -1;
        return (int) (my - y - 23) / 18;
    }

    public boolean click(AbstractContainerScreen<?> screen, double mx, double my, int button, boolean shift, int left, int top) {
        if (!visible) return false;
        if (contains(mx, my)) {
            pressed = button;
            if (button == InputConstants.MOUSE_BUTTON_LEFT && my < y + 20) {
                from = progress();
                start = Util.getMillis();
                config.panelOpen = !config.panelOpen;
                config.save();
                selected = -1;
                client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
                return true;
            }
            if (ClientGear.pending()) return true;
            int index = slotAt(mx, my);
            if (index >= 0 && (button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT)) {
                if (shift) {
                    ClientGear.send(index, Action.RETURN, -1);
                } else if (!creative) {
                    ClientGear.send(index, Action.CURSOR, -1);
                } else if (screen.getMenu().getCarried().isEmpty()) {
                    if (selected >= 0) ClientGear.send(index, Action.CREATIVE, selected);
                    else ClientGear.send(index, Action.RETURN, -1);
                }
                selected = -1;
            }
            return true;
        }
        if (ClientGear.pending()) return false;
        if (creative && active() && screen.getMenu().getCarried().isEmpty() && !shift) {
            if (selected >= 0 && button == InputConstants.MOUSE_BUTTON_RIGHT) {
                selected = -1;
                pressed = button;
                return true;
            }
            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                for (int id = 9; id <= 45 && id < screen.getMenu().slots.size(); id++) {
                    Slot slot = screen.getMenu().getSlot(id);
                    if (slot.isActive()
                            && mx >= left + slot.x - 1 && mx < left + slot.x + 17
                            && my >= top + slot.y - 1 && my < top + slot.y + 17) {
                        selected = selected == id ? -1 : id;
                        pressed = button;
                        return true;
                    }
                }
            }
        }
        selected = -1;
        return false;
    }

    public boolean release(int button) {
        if (pressed != button) return false;
        pressed = -1;
        return true;
    }

    public boolean dragging(int button) {
        return pressed == button;
    }

    public boolean key(KeyEvent key) {
        if (ClientGear.pending()) return false;
        if (!active() || hover < 0 || !client.player.inventoryMenu.getCarried().isEmpty()) return false;
        if (client.options.keyDrop.matches(key)) ClientGear.send(hover, Action.THROW, -1);
        else if (client.options.keySwapOffhand.matches(key)) ClientGear.send(hover, Action.HOTBAR, 40);
        else {
            for (int i = 0; i < 9; i++) {
                if (client.options.keyHotbarSlots[i].matches(key)) {
                    ClientGear.send(hover, Action.HOTBAR, i);
                    return true;
                }
            }
            return false;
        }
        return true;
    }

    public void render(AbstractContainerScreen<?> screen, GuiGraphicsExtractor gui, int mx, int my, int left, int top) {
        hover = slotAt(mx, my);
        if (!visible) return;
        boolean over = contains(mx, my) && my < y + 20;
        if (over) gui.requestCursor(CursorTypes.POINTING_HAND);
        bevel(gui, x, y, 24, 20, config.panelOpen, over);
        // Keep even oversized resource-pack models inside the bevel.
        gui.enableScissor(x + 3, y + 3, x + 21, y + 17);
        gui.pose().pushMatrix();
        gui.pose().translate(x + 12, y + 10);
        gui.pose().scale(0.875F, 0.875F);
        gui.item(buttonIcon, -8, -8);
        gui.pose().popMatrix();
        gui.disableScissor();
        int height = Math.round(progress() * 96);
        if (height > 0) {
            gui.enableScissor(x, y + 20, x + 24, y + 20 + height);
            int row = y + 20 + height - 96;
            bevel(gui, x, row, 24, 96, false, false);
            for (Gear gear : Gear.values()) {
                int i = gear.ordinal();
                int sy = row + 4 + i * 18;
                int sx = x + 4;
                gui.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFFFFFFFF);
                gui.fill(sx - 1, sy - 1, sx + 16, sy + 16, 0xFF373737);
                gui.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
                ItemStack stack = Loadout.of(client.player).get(i);
                if (stack.isEmpty()) icon(gui, gear.key, sx, sy);
                else {
                    gui.item(stack, sx, sy);
                    gui.itemDecorations(client.font, stack, sx, sy);
                }
                if (i == hover) gui.fill(sx, sy, sx + 16, sy + 16, 0x80FFFFFF);
            }
            gui.disableScissor();
        }
        if (selected >= 0 && selected < screen.getMenu().slots.size()) {
            Slot slot = screen.getMenu().getSlot(selected);
            gui.outline(left + slot.x - 1, top + slot.y - 1, 18, 18, 0xFFFFFF80);
        }
        if (!screen.getMenu().getCarried().isEmpty()) return;
        if (over) gui.setTooltipForNextFrame(Component.translatable("visibleloadout.equipment"), mx, my);
        if (hover >= 0) {
            ItemStack stack = Loadout.of(client.player).get(hover);
            List<Component> lines = new ArrayList<>();
            if (!stack.isEmpty()) lines.addAll(Screen.getTooltipFromItem(client, stack));
            lines.add(Component.translatable("visibleloadout.slot." + Gear.values()[hover].key)
                    .withStyle(stack.isEmpty() ? ChatFormatting.WHITE : ChatFormatting.GRAY));
            ClientGear.appendKeys(hover, lines);
            gui.setTooltipForNextFrame(client.font, lines, stack.getTooltipImage(), mx, my);
        }
    }

    private static void icon(GuiGraphicsExtractor gui, String key, int x, int y) {
        gui.blit(RenderPipelines.GUI_TEXTURED, VisibleLoadout.id("textures/gui/" + key + ".png"),
                x, y, 0, 0, 16, 16, 16, 16);
    }

    private static void bevel(GuiGraphicsExtractor gui, int x, int y, int width, int height, boolean down, boolean over) {
        int right = x + width;
        int bottom = y + height;
        gui.fill(x, y, right, bottom, over ? 0xFFFFFFFF : 0xFF000000);
        gui.fill(x + 1, y + 1, right - 1, bottom - 1, down ? 0xFFFFFFFF : 0xFF555555);
        gui.fill(x + 1, y + 1, right - 2, bottom - 2, down ? 0xFF555555 : 0xFFFFFFFF);
        gui.fill(x + 2, y + 2, right - 2, bottom - 2, down ? 0xFF999999 : 0xFFC6C6C6);
    }
}
