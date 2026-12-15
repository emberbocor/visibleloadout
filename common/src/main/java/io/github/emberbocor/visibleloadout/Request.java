package io.github.emberbocor.visibleloadout;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record Request(int slot, Action action, int source) {
    public enum Action { HAND, CURSOR, CREATIVE, RETURN, HOTBAR, THROW }

    public static final ResourceLocation ID = VisibleLoadout.id("action_v1");

    public void write(FriendlyByteBuf buf) {
        buf.writeByte(slot);
        buf.writeEnum(action);
        buf.writeByte(source);
    }

    public static Request read(FriendlyByteBuf buf) {
        return new Request(buf.readByte(), buf.readEnum(Action.class), buf.readByte());
    }
}
