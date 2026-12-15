package io.github.emberbocor.visibleloadout.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** One history per client player. No shared renderer history or retained player keys. */
public final class FloatingMotion {
    public interface Holder {
        FloatingMotion visibleloadout$motion();
    }

    private static final double YAW_RESPONSE = 0.25;
    private static final double TURN_TICKS = 7.0;
    private Level level;
    private Item item;
    private double lastTime;
    private Vec3 lastPosition;
    private Vec3 lag = Vec3.ZERO;
    private Vec3 lastPacket;
    private double lastStep;
    private int lastMovingTick;
    private float lastYaw;
    private float turnLag;
    private double transitionStart;
    private float startAngle;
    private float targetAngle;
    private int settleUntil;

    public static FloatingMotion of(AbstractClientPlayer player) {
        return ((Holder) player).visibleloadout$motion();
    }

    public void reset() {
        item = null;
        level = null;
        settleUntil = 0;
    }

    // ServerEntity also sends absolute positions on ground changes and periodic resync.
    // Nearby teleports can arrive as relative motion. Compare consecutive packet targets,
    // never the distance from the trailing item or the time between rendered frames.
    public void remotePosition(AbstractClientPlayer player) {
        Vec3 next = player.getPositionCodec().decode(0, 0, 0);
        if (lastPacket != null) {
            double step = next.distanceTo(lastPacket);
            // Player tracking normally sends a sample every two ticks.
            double recent = player.tickCount - lastMovingTick <= 4 ? lastStep : 0;
            double expected = Math.max(recent, player.getDeltaMovement().length() * 2);
            if (step >= Math.max(1.0, expected * 2 + 0.5)) {
                reset();
                // Include the last interpolated frame of vanilla's three-tick lerp.
                settleUntil = player.tickCount + 3;
                lastStep = 0;
            } else if (step > 0) {
                lastStep = step;
                lastMovingTick = player.tickCount;
            }
        }
        lastPacket = next;
    }

    private float angle(double time) {
        double fraction = Mth.clamp((time - transitionStart) / TURN_TICKS, 0.0, 1.0);
        double eased = fraction * fraction * (3.0 - 2.0 * fraction);
        return Mth.lerp((float) eased, startAngle, targetAngle);
    }

    private static float targetAngle(AbstractClientPlayer player, ItemStack stack) {
        return stack.is(Items.TRIDENT) && !player.isSleeping() && !player.isPassenger()
                && (player.isVisuallySwimming() || player.isFallFlying()) ? 90 : 0;
    }

    public static void orient(PoseStack pose, AbstractClientPlayer player, ItemStack stack, float partial, boolean preview) {
        if (preview) {
            pose.mulPose(Axis.XP.rotationDegrees(targetAngle(player, stack)));
            return;
        }
        FloatingMotion motion = of(player);
        pose.mulPose(Axis.YP.rotationDegrees(motion.turnLag));
        pose.mulPose(Axis.XP.rotationDegrees(motion.angle((double) player.tickCount + partial)));
    }

    private static double lagLimit(AbstractClientPlayer player, ClientConfig.Floating settings) {
        if (player.isFallFlying()) return settings.maxLagFlying();
        if (player.isPassenger() || player.getAbilities().flying) return settings.maxLagOther();
        // The swimming pose alone also covers crawling on land.
        if (player.isSwimming() && player.isInWater()) return settings.maxLagSwimming();
        if (player.isSprinting() && player.onGround() && !player.isInWater() && !player.isVisuallySwimming()) {
            return settings.maxLagSprinting();
        }
        return settings.maxLagOther();
    }

    public Vec3 follow(AbstractClientPlayer player, ItemStack stack, float partial, float yaw, Vec3 shoulder) {
        if (lastPacket == null) lastPacket = player.getPositionCodec().decode(0, 0, 0);
        double now = (double) player.tickCount + partial;
        double elapsed = now - lastTime;
        float target = targetAngle(player, stack);
        var settings = ClientConfig.INSTANCE.floating;
        double followTicks = settings.followDelay() * 20.0;
        double limit = lagLimit(player, settings);
        if (level != player.level() || item != stack.getItem() || elapsed < 0 || player.tickCount <= settleUntil) {
            level = player.level();
            item = stack.getItem();
            lag = Vec3.ZERO;
            turnLag = 0;
            startAngle = targetAngle = target;
            transitionStart = now;
        } else {
            if (elapsed > 0) {
                // Exact first-order response for a linearly moving world target over this interval.
                if (followTicks > 0 && limit > 0) {
                    double dt = elapsed / followTicks;
                    double weight = -Math.expm1(-dt) / dt;
                    lag = lag.scale(Math.exp(-dt)).add(lastPosition.subtract(shoulder).scale(weight));
                }

                // The anchor already includes the turn. Delay only the item's facing here.
                double turnTime = elapsed * YAW_RESPONSE;
                float step = Mth.wrapDegrees(yaw - lastYaw);
                turnLag = Mth.clamp((float) (turnLag * Math.exp(-turnTime)
                        + step * Math.expm1(-turnTime) / turnTime), -20, 20);
            }
            if (target != targetAngle) {
                startAngle = angle(now);
                targetAngle = target;
                transitionStart = now;
            }
        }
        // Apply changes even on a zero-time frame. Yaw and pose keep their own clocks.
        if (followTicks == 0 || limit == 0) {
            lag = Vec3.ZERO;
        } else {
            double lengthSquared = lag.lengthSqr();
            if (lengthSquared > limit * limit) {
                lag = lag.scale(limit / Math.sqrt(lengthSquared));
            }
        }
        lastTime = now;
        lastYaw = yaw;
        lastPosition = shoulder;
        return lag;
    }
}
