package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.FloatingMotion;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AbstractClientPlayer.class)
public abstract class ClientPlayerMixin implements FloatingMotion.Holder {
    @Unique private final FloatingMotion visibleloadout$history = new FloatingMotion();

    @Override
    public FloatingMotion visibleloadout$motion() {
        return visibleloadout$history;
    }
}
