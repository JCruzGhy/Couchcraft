package dev.couchcraft.input;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.Guests;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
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
	private final Rumble rumble;
	private long lastFrameNanos = Util.getNanos();
	private long leaveHeldSince = NOT_HELD;
	private @Nullable Gamepad lastPad;

	public PadController(final PlayerContext player) {
		this.player = player;
		this.menu = new MenuControls(player.primary);
		this.rumble = new Rumble(player);
	}

	public MenuControls menu() {
		return this.menu;
	}

	/** Presses a key of another mod for a moment, as this player. */
	public void tap(final KeyMapping key) {
		this.world.tap(key);
	}

	/** Whether {@code key} was the last one of those. Only once for each time, for the mods that don't look at their own key. */
	public boolean take(final KeyMapping key) {
		return this.world.take(key);
	}

	/** Whether the controller is doing what the key {@code value} of a keyboard would. */
	public boolean isHolding(final int value) {
		return this.world.isHolding(Minecraft.getInstance().options, value);
	}

	/** Whether the stick moves something of a mod, and not the player. */
	boolean isSteering() {
		return this.world.isSteering();
	}

	Rumble rumble() {
		return this.rumble;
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

		this.rumble.frame(minecraft);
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
}
