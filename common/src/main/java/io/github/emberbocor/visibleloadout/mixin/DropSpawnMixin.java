package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.EquipmentDrop;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class DropSpawnMixin {
    @Inject(method = "addEntity", at = @At("RETURN"))
    private void visibleloadout$spawn(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ItemEntity item && cir.getReturnValueZ()) EquipmentDrop.spawned(item);
    }
}
