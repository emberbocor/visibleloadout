package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.Loadout;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
    @Shadow @Final private Entity entity;

    @Inject(method = "addPairing", at = @At("TAIL"))
    private void visibleloadout$track(ServerPlayer viewer, CallbackInfo ci) {
        if (entity instanceof ServerPlayer owner) Loadout.of(owner).track(owner, viewer);
    }

    @Inject(method = "removePairing", at = @At("HEAD"))
    private void visibleloadout$untrack(ServerPlayer viewer, CallbackInfo ci) {
        if (entity instanceof ServerPlayer owner) Loadout.of(owner).untrack(viewer);
    }
}
