package io.github.emberbocor.visibleloadout.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.emberbocor.visibleloadout.Gear;
import io.github.emberbocor.visibleloadout.Loadout;
import io.github.emberbocor.visibleloadout.client.FloatingMotion;
import io.github.emberbocor.visibleloadout.client.GearLayer;
import net.minecraft.client.Camera;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>
        implements GearLayer.FirstPerson {
    @Unique private GearLayer visibleloadout$gear;
    @Unique private PlayerModel<AbstractClientPlayer> visibleloadout$poseModel;

    private PlayerRendererMixin(EntityRendererProvider.Context context, PlayerModel<AbstractClientPlayer> model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void visibleloadout$layer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        visibleloadout$gear = new GearLayer((PlayerRenderer) (Object) this, context);
        addLayer(visibleloadout$gear);
        // Animate a separate model without touching the vanilla hand or emitting player vertices.
        visibleloadout$poseModel = new PlayerModel<>(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
    }

    @Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
            at = @At("HEAD"))
    private void visibleloadout$upright(AbstractClientPlayer player, PoseStack pose, float bob, float bodyYaw,
                                       float partial, float scale, CallbackInfo ci) {
        visibleloadout$gear.captureUpright(pose, bodyYaw, scale);
    }

    @Override
    public void visibleloadout$renderFloating(AbstractClientPlayer player, float partial, Camera camera, MultiBufferSource buffers) {
        if (GearLayer.hiddenByPose(player)) return;
        var stack = Loadout.of(player).get(Gear.FLOATING.ordinal());
        if (!Gear.FLOATING.accepts(stack)) {
            FloatingMotion.of(player).reset();
            return;
        }

        var pose = new PoseStack();
        var renderer = (PlayerRenderer) (Object) this;
        var eye = camera.getPosition();
        var offset = renderer.getRenderOffset(player, partial);
        pose.translate(Mth.lerp(partial, player.xOld, player.getX()) - eye.x + offset.x,
                Mth.lerp(partial, player.yOld, player.getY()) - eye.y + offset.y,
                Mth.lerp(partial, player.zOld, player.getZ()) - eye.z + offset.z);

        // Match LivingEntityRenderer's body heading, including the mounted head constraint.
        float yaw = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot);
        float head = Mth.rotLerp(partial, player.yHeadRotO, player.yHeadRot);
        if (player.isPassenger() && player.getVehicle() instanceof LivingEntity mount) {
            float mounted = Mth.rotLerp(partial, mount.yBodyRotO, mount.yBodyRot);
            float delta = Mth.clamp(Mth.wrapDegrees(head - mounted), -85, 85);
            yaw = head - delta;
            if (delta * delta > 2500) yaw += delta * 0.2F;
        }
        if (player.hasPose(Pose.SLEEPING)) {
            var bed = player.getBedOrientation();
            if (bed != null) {
                float shift = player.getEyeHeight(Pose.STANDING) - 0.1F;
                pose.translate(-bed.getStepX() * shift, 0, -bed.getStepZ() * shift);
            }
        }
        float size = player.getScale();
        float age = getBob(player, partial);
        pose.scale(size, size, size);
        // Virtual dispatch to PlayerRenderer refreshes captureUpright for this exact pose.
        setupRotations(player, pose, age, yaw, partial, size);
        pose.scale(-1, -1, 1);
        scale(player, pose, partial);
        pose.translate(0, -1.501F, 0);

        var model = visibleloadout$poseModel;
        model.crouching = player.isCrouching();
        model.riding = player.isPassenger();
        model.young = player.isBaby();
        model.attackTime = getAttackAnim(player, partial);
        float swing = 0;
        float amount = 0;
        if (!model.riding && player.isAlive()) {
            swing = player.walkAnimation.position(partial);
            amount = Math.min(1, player.walkAnimation.speed(partial));
        }
        model.prepareMobModel(player, swing, amount, partial);
        model.setupAnim(player, swing, amount, age, Mth.wrapDegrees(head - yaw), player.getViewXRot(partial));
        model.body.translateAndRotate(pose);
        visibleloadout$gear.renderFloating(pose, buffers, 0, player, stack, partial, age, camera);
    }
}
