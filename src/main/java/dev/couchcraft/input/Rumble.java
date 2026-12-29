package dev.couchcraft.input;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.phys.Vec3;

/** What a player feels in their controller. A new vibration ends the one before, so the small ones wait for the big ones. */
public final class Rumble {
	private static final int MINING_MILLIS = 120;
	private static final int DRAWING_MILLIS = 120;
	/** How long a bow takes to be fully drawn. */
	private static final float DRAWN_TICKS = 20.0F;
	/** An explosion is felt this many times further than it breaks. */
	private static final double EXPLOSION_REACH = 6.0;

	private final PlayerContext player;
	private int lastHurtTime;
	private boolean wasDrawing;
	/** Until when something big is being felt. */
	private long busyUntil;

	Rumble(final PlayerContext player) {
		this.player = player;
	}

	/** Every frame, with the player live. */
	void frame(final Minecraft minecraft) {
		LocalPlayer body = minecraft.player;
		int hurtTime = body == null ? 0 : body.hurtTime;
		if (hurtTime > this.lastHurtTime) {
			this.big(0.45F, 0.75F, 180);
		}

		this.lastHurtTime = hurtTime;
		if (body == null || minecraft.isPaused()) {
			this.wasDrawing = false;
			return;
		}

		if (minecraft.gameMode != null && minecraft.gameMode.isDestroying()) {
			this.small(0.0F, 0.18F, MINING_MILLIS);
		}

		this.bow(body);
	}

	/** Harder and harder, and a kick when it's let go. */
	private void bow(final LocalPlayer body) {
		boolean drawing = body.isUsingItem() && body.getUseItem().getUseAnimation() == ItemUseAnimation.BOW;
		if (drawing) {
			float drawn = Math.min(body.getTicksUsingItem() / DRAWN_TICKS, 1.0F);
			this.small(0.0F, 0.05F + 0.25F * drawn, DRAWING_MILLIS);
		} else if (this.wasDrawing) {
			this.big(0.5F, 0.2F, 90);
		}

		this.wasDrawing = drawing;
	}

	/** The live player has broken a block. */
	public static void onBlockBroken() {
		PlayerContext player = Couch.current();
		if (player != null) {
			player.controller.rumble().big(0.3F, 0.35F, 70);
		}
	}

	/** The live player's world has had an explosion. */
	public static void onExplosion(final Vec3 center, final float radius) {
		PlayerContext player = Couch.current();
		LocalPlayer body = player == null ? null : player.player();
		if (body != null) {
			float strength = explosionStrength(body.position().distanceTo(center), radius);
			if (strength > 0.0F) {
				player.controller.rumble().big(strength, strength * 0.6F, 250 + Math.round(350 * strength));
			}
		}
	}

	/** From 1 beside it to 0 where it isn't felt. */
	static float explosionStrength(final double distance, final float radius) {
		return (float)Math.clamp(1.0 - distance / (radius * EXPLOSION_REACH), 0.0, 1.0);
	}

	private void big(final float low, final float high, final int millis) {
		if (this.player.pad != null && this.player.controls().rumble) {
			this.busyUntil = Util.getMillis() + millis;
			this.player.pad.rumble(low, high, millis);
		}
	}

	private void small(final float low, final float high, final int millis) {
		if (this.player.pad != null && this.player.controls().rumble && Util.getMillis() >= this.busyUntil) {
			this.player.pad.rumble(low, high, millis);
		}
	}
}
