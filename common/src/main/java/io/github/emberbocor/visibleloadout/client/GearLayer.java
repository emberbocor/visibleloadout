package io.github.emberbocor.visibleloadout.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.emberbocor.visibleloadout.Gear;
import io.github.emberbocor.visibleloadout.Loadout;
import io.github.emberbocor.visibleloadout.VisibleLoadout;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.TridentSpecialRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class GearLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public interface FirstPersonFrame {
        AvatarRenderState visibleloadout$takeLocal();
    }

    public interface FirstPerson {
        void visibleloadout$renderFloating(AvatarRenderState state, Camera camera, SubmitNodeCollector buffers);
    }

    public interface State {
        Frame visibleloadout$frame();
        void visibleloadout$frame(Frame frame);
    }

    public record Frame(AbstractClientPlayer player, float partial, boolean preview) {}

    private static final Gear[] SLOTS = Gear.values();
    private final Matrix3f upright = new Matrix3f();
    private final Matrix3f correction = new Matrix3f();
    private final Quaternionf orientation = new Quaternionf();
    private final Matrix3f worldToPose = new Matrix3f();
    private final Matrix3f poseToWorld = new Matrix3f();
    private final Vector3f origin = new Vector3f();
    private final Vector3f offset = new Vector3f();
    private float bodyYaw;
    private final TridentSpecialRenderer trident;

    public GearLayer(AvatarRenderer<?> renderer, EntityRendererProvider.Context context) {
        super(renderer);
        trident = new TridentSpecialRenderer(new TridentModel(context.bakeLayer(ModelLayers.TRIDENT)));
    }

    // Capture the parent frame before vanilla applies sleep, flight or swim rotations.
    // Keep its camera/preview transform and the same mounted yaw used by the renderer.
    public void captureUpright(PoseStack pose, float yaw, float scale) {
        // LivingEntityRenderer has already scaled the parent by the entity scale.
        pose.last().pose().getTranslation(origin);
        worldToPose.set(pose.last().pose()).scale(1.0F / scale);
        poseToWorld.set(worldToPose).invert();
        bodyYaw = yaw;
        upright.set(pose.last().pose()).rotateY((180 - yaw) * Mth.DEG_TO_RAD).rotateZ(Mth.PI);
    }

    public static boolean hiddenByPose(AbstractClientPlayer player) {
        return player.isInvisible() || player.isSpectator()
                || player.isSleeping() && ClientConfig.INSTANCE.hideWhileSleeping;
    }

    private static boolean hidden(AbstractClientPlayer player, boolean preview) {
        Minecraft client = Minecraft.getInstance();
        // The first-person world hook owns Floating even if vanilla renders a sleeping player.
        return hiddenByPose(player) || !preview && player == client.player && client.options.getCameraType().isFirstPerson();
    }

    private static boolean capeActive(AbstractClientPlayer player) {
        return player.getSkin().cape() != null && player.isModelPartShown(PlayerModelPart.CAPE)
                && !player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
    }

    public static boolean hideCape(AvatarRenderState state) {
        Frame frame = ((State) state).visibleloadout$frame();
        if (frame == null) return false;
        AbstractClientPlayer player = frame.player();
        var config = ClientConfig.INSTANCE;
        if (config.cape != ClientConfig.Cape.HIDE_CAPE || config.hideBack || hidden(player, frame.preview())) return false;
        var data = Loadout.of(player);
        return Gear.BACK_LEFT.accepts(data.get(0)) || Gear.BACK_RIGHT.accepts(data.get(1));
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector buffers, int light, AvatarRenderState state,
                       float yaw, float pitch) {
        Frame frame = ((State) state).visibleloadout$frame();
        if (frame == null || hidden(frame.player(), frame.preview())) return;
        AbstractClientPlayer player = frame.player();
        boolean preview = frame.preview();
        ClientConfig config = ClientConfig.INSTANCE;
        Loadout data = Loadout.of(player);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean wings = chest.is(Items.ELYTRA);
        boolean cape = capeActive(player) && !hideCape(state);
        boolean hideBack = config.hideBack || cape && config.cape == ClientConfig.Cape.HIDE_BACK
                || wings && (config.elytra == ClientConfig.Elytra.HIDE
                || config.elytra == ClientConfig.Elytra.FOLDED && player.isFallFlying());
        boolean leggings = !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty();
        double waistClearance = !chest.isEmpty() && !wings ? 0.055 : leggings ? 0.032 : 0;
        if (!preview && !Gear.FLOATING.accepts(data.get(Gear.FLOATING.ordinal()))) FloatingMotion.of(player).reset();
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        for (Gear gear : SLOTS) {
            int i = gear.ordinal();
            ItemStack stack = data.get(i);
            if (!gear.accepts(stack) || i < 2 && hideBack) continue;
            if ((i == 2 || i == 3) && player.isPassenger() && config.hideWaistWhileRiding) continue;

            if (gear == Gear.FLOATING) {
                renderFloating(pose, buffers, light, player, stack, frame.partial(), state.ageInTicks, null, preview);
                continue;
            }
            Presets.Transform spec = Presets.resolve(gear, stack);
            Vec3 p = spec.position();
            double x = spec.mirror() ? -p.x : p.x;
            double y = p.y;
            double z = p.z;
            if (i < 2) {
                ItemStack other = data.get(1 - i);
                boolean pair = SLOTS[1 - i].accepts(other) && !Gear.isShield(other);
                if (!pair && !Gear.isShield(stack)) x -= spec.mirror() ? -0.045 : 0.045;
                z += wings ? 0.17 : chest.isEmpty() ? 0 : 0.065;
                if (cape) z += 0.105;
                if (i == 1 && pair && !Gear.isShield(stack)) z += 0.04;
            } else {
                x += Math.copySign(waistClearance, x);
            }

            pose.pushPose();
            if (i < 2 && wings && !player.isFallFlying()) {
                // The folded wing slopes away from the torso below its hinge.
                // Keep preset coordinates relative to that plane, including the body's crouch pitch.
                pose.translate(0, 0, 0.125);
                pose.mulPose(Axis.XP.rotation(state.elytraRotX - getParentModel().body.xRot));
                pose.translate(0, 0, -0.105);
            }
            pose.translate(x, y, z);
            drawItem(pose, buffers, light, player, stack, spec, i, state.walkAnimationPos, state.walkAnimationSpeed);
            pose.popPose();
        }
        pose.popPose();
    }

    // Both perspectives enter with the posed body transform and share a single motion update.
    public void renderFloating(PoseStack pose, SubmitNodeCollector buffers, int light, AbstractClientPlayer player,
                               ItemStack stack, float partial, float age, Camera camera, boolean preview) {
        Presets.Transform spec = Presets.resolve(Gear.FLOATING, stack);
        Vec3 p = spec.position();
        pose.pushPose();
        pose.translate(spec.mirror() ? -p.x : p.x, p.y, p.z + spec.distance());
        // Leave the anchor at the posed shoulder. Cancel only the rotation
        // relative to the upright frame, retaining the vanilla player scale.
        correction.set(pose.last().pose()).invert().mul(upright).getUnnormalizedRotation(orientation);
        pose.mulPose(orientation.normalize());
        if (!preview) {
            // Sample the actual shoulder before bob, including pose and player model scale.
            var matrix = pose.last().pose();
            poseToWorld.transform(matrix.getTranslation(offset).sub(origin));
            Vec3 shoulder = new Vec3(
                    Mth.lerp(partial, player.xOld, player.getX()) + offset.x,
                    Mth.lerp(partial, player.yOld, player.getY()) + offset.y,
                    Mth.lerp(partial, player.zOld, player.getZ()) + offset.z);
            Vec3 lag = FloatingMotion.of(player).follow(player, stack, partial, bodyYaw, shoulder);
            // Add in parent coordinates, outside the model yaw, pitch and 0.9375 scale.
            worldToPose.transform(offset.set((float) lag.x, (float) lag.y, (float) lag.z));
            matrix.translateLocal(offset.x, offset.y, offset.z);
        }
        var settings = ClientConfig.INSTANCE.floating;
        // Keep the local world history current for F5 even with the model hidden.
        if (camera != null && !settings.firstPersonVisible()) {
            pose.popPose();
            return;
        }
        applyBob(pose, age, spec, settings);
        FloatingMotion.orient(pose, player, stack, partial, preview);
        if (camera != null) {
            var matrix = pose.last().pose();
            Vec3 point = camera.position().add(matrix.m30(), matrix.m31(), matrix.m32());
            light = LightCoordsUtil.getLightCoords(player.level(), BlockPos.containing(point));
        }
        drawItem(pose, buffers, light, player, stack, spec, Gear.FLOATING.ordinal(), 0, 0);
        pose.popPose();
    }

    private static void applyBob(PoseStack pose, float age, Presets.Transform spec, ClientConfig.Floating settings) {
        if (settings.amplitudeMultiplier() == 0 || settings.speedMultiplier() == 0) return;
        // Keep the original float phase rounding at the default multiplier.
        double phase = (age * spec.speed()) * settings.speedMultiplier();
        if (!Double.isFinite(phase)) return;
        float bob = (float) (Math.sin(phase) * spec.amplitude() * settings.amplitudeMultiplier());
        // Extreme finite multipliers can still overflow a float matrix. Fall back to neutral.
        var matrix = pose.last().pose();
        if (Float.isFinite(bob) && Float.isFinite(matrix.m30() + matrix.m10() * bob)
                && Float.isFinite(matrix.m31() + matrix.m11() * bob)
                && Float.isFinite(matrix.m32() + matrix.m12() * bob)) {
            pose.translate(0, bob, 0);
        }
    }

    private void drawItem(PoseStack pose, SubmitNodeCollector buffers, int light, AbstractClientPlayer player,
                          ItemStack stack, Presets.Transform spec, int i, float swing, float amount) {
        if (spec.mirror()) pose.scale(-1, 1, -1);
        Vec3 rotation = spec.rotation();
        pose.mulPose(Axis.XP.rotationDegrees((float) rotation.x));
        pose.mulPose(Axis.YP.rotationDegrees((float) (spec.mirror() ? -rotation.y : rotation.y)));
        pose.mulPose(Axis.ZP.rotationDegrees((float) rotation.z));
        pose.scale(spec.scale(), spec.scale(), spec.scale());
        if ((i == 2 || i == 3) && (stack.is(Items.LANTERN) || stack.is(Items.SOUL_LANTERN))) {
            lantern(pose, buffers, light, player, stack, spec.context(), swing, amount, i);
        } else if (stack.is(Items.TRIDENT) && spec.context() == ItemDisplayContext.NONE) {
            pose.translate(0, -0.72, 0);
            trident.submit(pose, buffers, light, OverlayTexture.NO_OVERLAY, stack.hasFoil(), 0);
        } else {
            pose.scale(1, -1, -1);
            if (stack.is(Items.SHIELD) && spec.context() == ItemDisplayContext.NONE) pose.translate(0.5, 0.5, 0.5);
            var item = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, stack, spec.context(),
                    player.level(), player, player.getId() + i);
            item.submit(pose, buffers, light, OverlayTexture.NO_OVERLAY, 0);
        }
    }

    private static void lantern(PoseStack pose, SubmitNodeCollector buffers, int light, AbstractClientPlayer player,
                                ItemStack stack, ItemDisplayContext context, float swing, float amount, int i) {
        // Vanilla walk speed eases to zero. Pivot at the short handle (model Y = 11).
        float motion = Mth.sin(swing * 0.6662F) * Mth.clamp(amount, 0, 1) * 8;
        pose.translate(0, -3.0 / 16, 0);
        pose.mulPose(Axis.XP.rotationDegrees(i == 2 ? motion : -motion));
        pose.translate(0, 3.0 / 16, 0);
        pose.scale(1, -1, -1);
        // Resolve the chainless block model through the item pipeline for pack transforms and foil.
        var display = stack.copy();
        display.set(DataComponents.ITEM_MODEL, VisibleLoadout.id(stack.is(Items.LANTERN) ? "lantern" : "soul_lantern"));
        var item = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, display, context, player.level(), player, player.getId() + i);
        item.submit(pose, buffers, light, OverlayTexture.NO_OVERLAY, 0);
    }
}
