package io.github.emberbocor.visibleloadout.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.emberbocor.visibleloadout.Gear;
import io.github.emberbocor.visibleloadout.Loadout;
import io.github.emberbocor.visibleloadout.client.FloatingMotion;
import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.Camera;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, AvatarRenderState, PlayerModel>
        implements GearLayer.FirstPerson {
    @Unique private GearLayer visibleloadout$gear;
    @Unique private PlayerModel visibleloadout$poseModel;

    private PlayerRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void visibleloadout$layer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        visibleloadout$gear = new GearLayer((AvatarRenderer<?>) (Object) this, context);
        addLayer(visibleloadout$gear);
        // Animate a separate model without touching the vanilla hand or emitting player vertices.
        visibleloadout$poseModel = new PlayerModel(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
            at = @At("TAIL"))
    private void visibleloadout$extract(Avatar avatar, AvatarRenderState state, float partial, CallbackInfo ci) {
        ((GearLayer.State) state).visibleloadout$frame(avatar instanceof AbstractClientPlayer player
                ? new GearLayer.Frame(player, partial, false) : null);
    }

    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
            at = @At("HEAD"))
    private void visibleloadout$upright(AvatarRenderState state, PoseStack pose, float bodyYaw, float scale, CallbackInfo ci) {
        visibleloadout$gear.captureUpright(pose, bodyYaw, scale);
    }

    @Override
    public void visibleloadout$renderFloating(AvatarRenderState state, Camera camera, SubmitNodeCollector buffers) {
        var frame = ((GearLayer.State) state).visibleloadout$frame();
        if (frame == null) return;
        var player = frame.player();
        if (GearLayer.hiddenByPose(player)) return;
        var stack = Loadout.of(player).get(Gear.FLOATING.ordinal());
        if (!Gear.FLOATING.accepts(stack)) {
            FloatingMotion.of(player).reset();
            return;
        }

        var pose = new PoseStack();
        var eye = camera.position();
        var offset = getRenderOffset(state);
        pose.translate(state.x - eye.x + offset.x, state.y - eye.y + offset.y, state.z - eye.z + offset.z);
        if (state.hasPose(Pose.SLEEPING) && state.bedOrientation != null) {
            var bed = state.bedOrientation;
            float shift = state.eyeHeight - 0.1F;
            pose.translate(-bed.getStepX() * shift, 0, -bed.getStepZ() * shift);
        }
        pose.scale(state.scale, state.scale, state.scale);
        setupRotations(state, pose, state.bodyRot, state.scale);
        pose.scale(-1, -1, 1);
        scale(state, pose);
        pose.translate(0, -1.501F, 0);
        visibleloadout$poseModel.setupAnim(state);
        visibleloadout$poseModel.body.translateAndRotate(pose);
        visibleloadout$gear.renderFloating(pose, buffers, 0, player, stack, frame.partial(), state.ageInTicks, camera, false);
    }
}
