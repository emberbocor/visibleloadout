package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.Loadout;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void visibleloadout$restore(ServerPlayer previous, boolean keepEverything, CallbackInfo ci) {
        // Death drops have already emptied the old slots unless inventory was kept.
        Loadout.of((ServerPlayer) (Object) this).moveFrom(Loadout.of(previous));
    }
}
