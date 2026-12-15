package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.FloatingTotem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class TotemMixin {
    @Unique private boolean visibleloadout$handCandidate;

    @Inject(method = "checkTotemDeathProtection", at = @At("HEAD"))
    private void visibleloadout$rememberHands(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer player) {
            visibleloadout$handCandidate = player.isHolding(stack -> stack.has(DataComponents.DEATH_PROTECTION));
        }
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"), cancellable = true)
    private void visibleloadout$protect(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        // A failed hand candidate may have been vetoed, even if the listener removed it.
        if (!cir.getReturnValueZ() && !visibleloadout$handCandidate && (Object) this instanceof ServerPlayer player
                && FloatingTotem.protect(player, source)) cir.setReturnValue(true);
    }
}
