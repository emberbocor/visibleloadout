package io.github.emberbocor.visibleloadout.mixin;

import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class AvatarStateMixin implements GearLayer.State {
    @Unique private GearLayer.Frame visibleloadout$frame;

    @Override
    public GearLayer.Frame visibleloadout$frame() {
        return visibleloadout$frame;
    }

    @Override
    public void visibleloadout$frame(GearLayer.Frame frame) {
        visibleloadout$frame = frame;
    }
}
