package io.github.emberbocor.visibleloadout;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

public record Snapshot(int entity, boolean response, List<ItemStack> items) implements CustomPacketPayload {
    public static final Type<Snapshot> TYPE = new Type<>(VisibleLoadout.id("state_v1"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> CODEC = StreamCodec.of(
            (buf, state) -> {
                buf.writeVarInt(state.entity);
                buf.writeBoolean(state.response);
                for (ItemStack stack : state.items) ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
            }, buf -> {
                int entity = buf.readVarInt();
                boolean response = buf.readBoolean();
                List<ItemStack> stacks = new ArrayList<>(Loadout.SIZE);
                for (int i = 0; i < Loadout.SIZE; i++) stacks.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
                return new Snapshot(entity, response, stacks);
            });

    @Override
    public Type<Snapshot> type() {
        return TYPE;
    }
}
