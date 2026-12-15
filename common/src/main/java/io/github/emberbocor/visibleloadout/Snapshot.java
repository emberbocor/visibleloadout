package io.github.emberbocor.visibleloadout;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public record Snapshot(int entity, boolean response, List<ItemStack> items) {
    public static final ResourceLocation ID = VisibleLoadout.id("state_v1");

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(entity);
        buf.writeBoolean(response);
        for (ItemStack stack : items) buf.writeItem(stack);
    }

    public static Snapshot read(FriendlyByteBuf buf) {
        int entity = buf.readVarInt();
        boolean response = buf.readBoolean();
        List<ItemStack> stacks = new ArrayList<>(Loadout.SIZE);
        for (int i = 0; i < Loadout.SIZE; i++) stacks.add(buf.readItem());
        return new Snapshot(entity, response, stacks);
    }
}
