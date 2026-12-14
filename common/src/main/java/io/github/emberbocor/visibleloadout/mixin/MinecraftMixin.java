package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.ClientGear;
import io.github.emberbocor.visibleloadout.client.Presets;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void visibleloadout$reload(CallbackInfo ci) {
        var manager = (ReloadableResourceManager) ((Minecraft) (Object) this).getResourceManager();
        manager.registerReloadListener((ResourceManagerReloadListener) Presets::reload);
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
