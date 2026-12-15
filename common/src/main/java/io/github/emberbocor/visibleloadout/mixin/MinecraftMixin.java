package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import io.github.emberbocor.visibleloadout.client.Presets;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "onResourceLoadFinished", at = @At("TAIL"))
    private void visibleloadout$reload(CallbackInfo ci) {
        Presets.reload(((Minecraft) (Object) this).getResourceManager());
    }

    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void visibleloadout$pendingKeys(CallbackInfo ci) {
        ClientGear.blockInventoryKeys((Minecraft) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void visibleloadout$keys(CallbackInfo ci) {
        ClientGear.tick((Minecraft) (Object) this);
    }
}
