package dev.couchcraft.config;

import dev.couchcraft.input.PadAction;
import dev.couchcraft.input.PadButton;
import java.util.EnumMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/** How a controller behaves for one player. P1's are also for every profile that hasn't changed its own. */
public final class ControlSettings {
	public static final Range LOOK_SPEED_YAW = new Range(60.0F, 600.0F);
	public static final Range LOOK_SPEED_PITCH = new Range(40.0F, 400.0F);
	public static final Range STICK_DEADZONE = new Range(0.05F, 0.40F);
	public static final Range CURSOR_SPEED = new Range(100.0F, 800.0F);

	/** Below this, a player sees as Minecraft's options say. */
	public static final int MIN_FOV = 30;
	public static final Range FOV = new Range(MIN_FOV - 1.0F, 110.0F);

	/** Turn speed with the stick fully tilted, degrees per second. */
	public float lookSpeedYaw = 280.0F;
	public float lookSpeedPitch = 190.0F;
	public boolean invertLookY = false;
	/** Look with the left stick and walk with the right one. */
	public boolean swapSticks = false;
	public float stickDeadzone = 0.16F;
	/** Menu cursor speed with the stick fully tilted, GUI pixels per second. */
	public float cursorSpeed = 300.0F;
	public boolean rumble = true;
	/** Slow the camera down while it passes over a creature. */
	public boolean aimAssist = false;
	/** Show on screen what the buttons do right now. */
	public boolean buttonHints = true;
	/** Crafting tables open a list of what can be made, instead of their slots. */
	public boolean craftFromList = true;
	/** Climb blocks by walking into them. Null for what Minecraft's options say. */
	public @Nullable Boolean autoJump;
	/** Field of view in degrees, or less than {@link #MIN_FOV} for what Minecraft's options say. */
	public float fov = FOV.min();
	/** Every action has a button, and no button has two. */
	private Map<PadAction, PadButton> buttons = defaultButtons();

	/** The values a setting accepts, both from its slider and from the file. */
	public record Range(float min, float max) {
		float clamp(final float value, final float fallback) {
			return Float.isNaN(value) ? fallback : Math.clamp(value, this.min, this.max);
		}
	}

	private static Map<PadAction, PadButton> defaultButtons() {
		Map<PadAction, PadButton> buttons = new EnumMap<>(PadAction.class);
		for (PadAction action : PadAction.values()) {
			buttons.put(action, action.defaultButton());
		}

		return buttons;
	}

	public PadButton button(final PadAction action) {
		return this.buttons.get(action);
	}

	/** If another action has that button, the two swap. */
	public void assign(final PadAction action, final PadButton button) {
		PadButton previous = this.button(action);
		this.buttons.replaceAll((other, current) -> current == button ? previous : current);
		this.buttons.put(action, button);
	}

	/** @param minecrafts what the options say */
	public boolean autoJump(final boolean minecrafts) {
		return this.autoJump != null ? this.autoJump : minecrafts;
	}

	/** Whether they have chosen one, instead of that of the options. */
	public boolean hasOwnFov() {
		return this.fov >= MIN_FOV;
	}

	/** @param minecrafts what the options say */
	public int fov(final int minecrafts) {
		return this.hasOwnFov() ? Math.round(this.fov) : minecrafts;
	}

	public ControlSettings copy() {
		return ConfigFiles.GSON.fromJson(ConfigFiles.GSON.toJsonTree(this), ControlSettings.class);
	}

	public boolean isSameAs(final ControlSettings other) {
		return ConfigFiles.GSON.toJsonTree(this).equals(ConfigFiles.GSON.toJsonTree(other));
	}

	/** Replaces what someone editing the file by hand can get wrong. */
	public void normalize() {
		ControlSettings defaults = new ControlSettings();
		this.lookSpeedYaw = LOOK_SPEED_YAW.clamp(this.lookSpeedYaw, defaults.lookSpeedYaw);
		this.lookSpeedPitch = LOOK_SPEED_PITCH.clamp(this.lookSpeedPitch, defaults.lookSpeedPitch);
		this.stickDeadzone = STICK_DEADZONE.clamp(this.stickDeadzone, defaults.stickDeadzone);
		this.cursorSpeed = CURSOR_SPEED.clamp(this.cursorSpeed, defaults.cursorSpeed);
		this.fov = FOV.clamp(this.fov, defaults.fov);

		Map<PadAction, PadButton> saved = this.buttons;
		this.buttons = defaults.buttons;
		if (saved != null) {
			saved.forEach(this::assignIfValid);
		}
	}

	/** Names that don't exist, also those of a later version, are read as null. */
	private void assignIfValid(final @Nullable PadAction action, final @Nullable PadButton button) {
		if (action != null && button != null && button.isAssignable()) {
			this.assign(action, button);
		}
	}
}
