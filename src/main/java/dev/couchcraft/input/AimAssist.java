package dev.couchcraft.input;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Slows the camera down while it passes over a creature, which makes up for a stick being less precise than a mouse. It never moves the
 * camera, and other players don't count.
 */
final class AimAssist {
	private static final float SPEED_ON_CREATURE = 0.45F;
	/** Enough for a bow, in blocks. */
	private static final double REACH = 24.0;
	/** Creatures count as this much bigger on every side, in blocks. */
	private static final float MARGIN = 0.25F;

	private AimAssist() {
	}

	/** What to multiply the speed of {@code player}'s camera by. */
	static float lookSpeed(final LocalPlayer player) {
		return isOnCreature(player) ? SPEED_ON_CREATURE : 1.0F;
	}

	private static boolean isOnCreature(final LocalPlayer player) {
		Vec3 eye = player.getEyePosition();
		Vec3 reach = player.getLookAngle().scale(REACH);
		// Not through walls.
		Vec3 end = player.level().clip(new ClipContext(eye, eye.add(reach), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
		AABB around = player.getBoundingBox().expandTowards(reach).inflate(1.0);
		return ProjectileUtil.getEntityHitResult(
			player.level(), player, eye, end, around, entity -> entity instanceof Mob mob && mob.isAlive() && !mob.isInvisibleTo(player), MARGIN
		) != null;
	}
}
