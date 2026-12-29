package dev.couchcraft.input;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.Guests;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

/**
 * Turns one player's controller into vanilla input, every frame, while that player's context is live: {@link WorldControls} while
 * they play and {@link MenuControls} while they have a screen open.
 */
public final class PadController {
	private static final long LEAVE_HOLD_NANOS = 1_200_000_000L;
	private static final long NOT_HELD = -1L;

	private final PlayerContext player;
	private final WorldControls world = new WorldControls();
	private final MenuControls menu;
	private long lastFrameNanos = Util.getNanos();
	private long leaveHeldSince = NOT_HELD;
	private int lastHurtTime;
	private @Nullable Gamepad lastPad;

	public PadController(final PlayerContext player) {
		this.player = player;
		this.menu = new MenuControls(player.primary);
	}

	public MenuControls menu() {
		return this.menu;
	}

	/** Whether this player has just done something with a controller, and not with the keyboard. */
	public boolean isInUse() {
		return this.player.pad != null && this.menu.isUsing(this.player.pad);
	}

	public void frame(final Minecraft minecraft) {
		long now = Util.getNanos();
		float seconds = Math.clamp((now - this.lastFrameNanos) / 1.0E9F, 0.0F, 0.1F);
		this.lastFrameNanos = now;
		Gamepad pad = this.player.pad;
		// Assignment can change from another player's menu. Release only once our own context is live.
		if (pad != this.lastPad) {
			this.lastPad = pad;
			this.leaveHeldSince = NOT_HELD;
			this.world.releaseAll(minecraft.options);
			this.menu.release(minecraft);
		}

		if (pad == null) {
			return;
		}

		if (!this.player.primary && this.isLeaving(pad, now)) {
			return;
		}

		ControlSettings controls = this.player.controls();
		Screen screen = minecraft.gui.screen();
		if (screen != null) {
			this.world.releaseAll(minecraft.options);
			this.menu.frame(minecraft, pad, controls, screen, seconds);
		} else if (minecraft.player != null) {
			this.menu.close();
			this.world.frame(minecraft, pad, controls, minecraft.player, seconds);
		} else {
			this.world.releaseAll(minecraft.options);
		}

		this.rumbleOnDamage(minecraft.player, pad);
	}

	/** A guest leaves by holding BACK and START. */
	private boolean isLeaving(final Gamepad pad, final long now) {
		if (!pad.held(PadButton.BACK) || !pad.held(PadButton.START)) {
			this.leaveHeldSince = NOT_HELD;
			return false;
		}

		if (this.leaveHeldSince == NOT_HELD) {
			this.leaveHeldSince = now;
		}

		if (now - this.leaveHeldSince <= LEAVE_HOLD_NANOS) {
			return false;
		}

		this.leaveHeldSince = NOT_HELD;
		pad.consumeAll();
		pad.rumble(0.6F, 0.2F, 250);
		Guests.requestRemove(this.player);
		return true;
	}

	private void rumbleOnDamage(final @Nullable LocalPlayer player, final Gamepad pad) {
		int hurtTime = player == null ? 0 : player.hurtTime;
		if (hurtTime > this.lastHurtTime && this.player.controls().rumble) {
			pad.rumble(0.45F, 0.75F, 180);
		}

		this.lastHurtTime = hurtTime;
	}
}
