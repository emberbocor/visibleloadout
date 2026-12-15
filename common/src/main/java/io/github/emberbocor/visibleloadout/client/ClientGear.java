package io.github.emberbocor.visibleloadout.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.emberbocor.visibleloadout.Gear;
import io.github.emberbocor.visibleloadout.Loadout;
import io.github.emberbocor.visibleloadout.Request;
import io.github.emberbocor.visibleloadout.Snapshot;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public final class ClientGear {
    private static final KeyMapping[] KEYS = new KeyMapping[10];
    private static final boolean[] HELD = new boolean[10];
    private static Consumer<Request> sender;
    private static Player awaiting;
    private static ClientLevel world;

    private ClientGear() {}

    public static void init(KeyMapping.Category category, Consumer<KeyMapping> register, Consumer<Request> send) {
        sender = send;
        for (int i = 0; i < KEYS.length; i++) {
            int key = i == 0 ? InputConstants.KEY_G : i == 3 ? InputConstants.KEY_H : InputConstants.UNKNOWN.getValue();
            String hand = i % 2 == 0 ? ".main" : ".off";
            KEYS[i] = new KeyMapping("key.visibleloadout." + Gear.values()[i / 2].key + hand, key, category);
            register.accept(KEYS[i]);
        }
    }

    public static void tick(Minecraft client) {
        if (sender == null) return;
        resetIfChanged(client);
        for (int i = 0; i < KEYS.length; i++) {
            KeyMapping key = KEYS[i];
            while (key.consumeClick()) {
                if (!HELD[i] && client.gui.screen() == null && client.gui.overlay() == null && client.player != null
                        && !client.player.isSpectator() && client.player.isAlive()) {
                    send(i / 2, Request.Action.HAND, i % 2);
                }
                HELD[i] = true;
            }
            if (!key.isDown()) HELD[i] = false;
        }
    }

    public static void send(int index, Request.Action action, int source) {
        Minecraft client = Minecraft.getInstance();
        resetIfChanged(client);
        if (client.player == null || client.level == null || awaiting != null) return;
        awaiting = client.player;
        world = client.level;
        sender.accept(new Request(index, action, source));
    }

    private static void resetIfChanged(Minecraft client) {
        if (awaiting != null && (awaiting != client.player || world != client.level || client.getConnection() == null
                || !client.getConnection().isAcceptingMessages())) {
            awaiting = null;
            world = null;
        }
    }

    public static boolean pending() {
        resetIfChanged(Minecraft.getInstance());
        return awaiting != null;
    }

    // The player can close the inventory and reopen it before the reply arrives.
    public static void blockInventoryKeys(Minecraft client) {
        if (!pending()) return;
        drain(client.options.keyDrop);
        drain(client.options.keySwapOffhand);
        drain(client.options.keyPickItem);
        for (KeyMapping key : client.options.keyHotbarSlots) drain(key);
    }

    private static void drain(KeyMapping key) {
        while (key.consumeClick()) {
            // Do not queue a stale operation for the next tick.
        }
    }

    public static void appendKeys(int index, List<Component> lines) {
        for (int hand = 0; hand < 2; hand++) {
            KeyMapping key = KEYS[index * 2 + hand];
            if (!key.isUnbound()) {
                lines.add(Component.translatable(hand == 0 ? "visibleloadout.main" : "visibleloadout.off",
                        key.getTranslatedKeyMessage()).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    public static void receive(Snapshot state) {
        Minecraft client = Minecraft.getInstance();
        resetIfChanged(client);
        if (state.response() && awaiting != null && awaiting.getId() == state.entity()) {
            awaiting = null;
            world = null;
        }
        if (client.level != null && client.level.getEntity(state.entity()) instanceof Player player) {
            Loadout data = Loadout.of(player);
            int floating = Gear.FLOATING.ordinal();
            if (player instanceof AbstractClientPlayer subject
                    && data.get(floating).getItem() != state.items().get(floating).getItem()) {
                FloatingMotion.of(subject).reset();
            }
            for (int i = 0; i < Loadout.SIZE; i++) data.set(i, state.items().get(i));
        }
    }
}
