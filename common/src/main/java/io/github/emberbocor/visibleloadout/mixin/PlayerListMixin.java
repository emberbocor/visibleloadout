package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.Loadout;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin implements Loadout.Saver {
    @Shadow protected abstract void save(ServerPlayer player);

    @Override
    public void visibleloadout$savePlayer(ServerPlayer player) {
        save(player);
    }

    @Inject(method = "sendLevelInfo", at = @At("TAIL"))
    private void visibleloadout$level(ServerPlayer player, ServerLevel level, CallbackInfo ci) {
        Loadout.of(player).sync(player);
    }

    @Inject(method = "reloadResources", at = @At("TAIL"))
    private void visibleloadout$reload(CallbackInfo ci) {
        for (ServerPlayer player : ((PlayerList) (Object) this).getPlayers()) Loadout.of(player).sync(player);
    }
}
