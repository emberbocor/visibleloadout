package io.github.emberbocor.visibleloadout;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record Request(int slot, Action action, int source) implements CustomPacketPayload {
    public enum Action { HAND, CURSOR, CREATIVE, RETURN, HOTBAR, THROW }

    public static final Type<Request> TYPE = new Type<>(VisibleLoadout.id("action_v1"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC = StreamCodec.of(
            (buf, request) -> {
                buf.writeByte(request.slot);
                buf.writeVarInt(request.action.ordinal());
                buf.writeByte(request.source);
            }, buf -> new Request(buf.readByte(), Action.values()[buf.readVarInt()], buf.readByte()));

    @Override
    public Type<Request> type() {
        return TYPE;
    }
}
