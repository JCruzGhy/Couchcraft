package dev.couchcraft.config;

/** How a controller behaves for one player. P1's are also for every profile that hasn't changed its own. */
public final class ControlSettings {
	public static final Range LOOK_SPEED_YAW = new Range(60.0F, 600.0F);
	public static final Range LOOK_SPEED_PITCH = new Range(40.0F, 400.0F);
	public static final Range STICK_DEADZONE = new Range(0.05F, 0.40F);
	public static final Range CURSOR_SPEED = new Range(100.0F, 800.0F);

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

	/** The values a setting accepts, both from its slider and from the file. */
	public record Range(float min, float max) {
		float clamp(final float value, final float fallback) {
			return Float.isNaN(value) ? fallback : Math.clamp(value, this.min, this.max);
		}
	}

	public ControlSettings copy() {
		return ConfigFiles.GSON.fromJson(ConfigFiles.GSON.toJsonTree(this), ControlSettings.class);
	}

	public boolean isSameAs(final ControlSettings other) {
		return ConfigFiles.GSON.toJsonTree(this).equals(ConfigFiles.GSON.toJsonTree(other));
	}

	/** Limits what someone editing the file by hand can get wrong. */
	public void normalize() {
		ControlSettings defaults = new ControlSettings();
		this.lookSpeedYaw = LOOK_SPEED_YAW.clamp(this.lookSpeedYaw, defaults.lookSpeedYaw);
		this.lookSpeedPitch = LOOK_SPEED_PITCH.clamp(this.lookSpeedPitch, defaults.lookSpeedPitch);
		this.stickDeadzone = STICK_DEADZONE.clamp(this.stickDeadzone, defaults.stickDeadzone);
		this.cursorSpeed = CURSOR_SPEED.clamp(this.cursorSpeed, defaults.cursorSpeed);
	}
}
