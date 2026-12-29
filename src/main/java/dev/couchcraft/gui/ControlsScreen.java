package dev.couchcraft.gui;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** How the controller behaves for one player. Works on a copy, which is saved on closing. */
public final class ControlsScreen extends OptionsSubScreen {
	/** Whose controls these are, or null for P1's. */
	private final @Nullable Profile profile;
	private ControlSettings edited;

	public ControlsScreen(final Screen parent, final @Nullable Profile profile) {
		super(parent, Minecraft.getInstance().options, title(profile));
		this.profile = profile;
		this.edited = this.saved().copy();
	}

	private static Component title(final @Nullable Profile profile) {
		return profile == null ? Component.translatable("couchcraft.controls.title_p1") : Component.translatable("couchcraft.controls.title", profile.name());
	}

	private ControlSettings saved() {
		return this.profile == null ? CouchConfig.get().controls : this.profile.controls();
	}

	// ---------------------------------------------------------------- widgets

	@Override
	protected void addOptions() {
		ControlSettings controls = this.edited;
		this.list.addSmall(
			new CouchSlider(
				Component.translatable("couchcraft.controls.look_speed_yaw"),
				ControlSettings.LOOK_SPEED_YAW,
				controls.lookSpeedYaw,
				value -> controls.lookSpeedYaw = value,
				ControlsScreen::degreesPerSecond
			),
			new CouchSlider(
				Component.translatable("couchcraft.controls.look_speed_pitch"),
				ControlSettings.LOOK_SPEED_PITCH,
				controls.lookSpeedPitch,
				value -> controls.lookSpeedPitch = value,
				ControlsScreen::degreesPerSecond
			)
		);
		this.list.addSmall(
			CycleButton.onOffBuilder(controls.invertLookY)
				.create(Component.translatable("couchcraft.controls.invert_look"), (button, value) -> controls.invertLookY = value),
			CycleButton.onOffBuilder(controls.swapSticks)
				.create(Component.translatable("couchcraft.controls.swap_sticks"), (button, value) -> controls.swapSticks = value)
		);
		this.list.addSmall(
			new CouchSlider(
				Component.translatable("couchcraft.controls.deadzone"),
				ControlSettings.STICK_DEADZONE,
				controls.stickDeadzone,
				value -> controls.stickDeadzone = value,
				value -> Math.round(value * 100.0F) + "%"
			),
			new CouchSlider(
				Component.translatable("couchcraft.controls.cursor_speed"),
				ControlSettings.CURSOR_SPEED,
				controls.cursorSpeed,
				value -> controls.cursorSpeed = value,
				value -> String.valueOf(Math.round(value))
			)
		);
		this.list.addSmall(
			CycleButton.onOffBuilder(controls.rumble)
				.create(Component.translatable("couchcraft.controls.rumble"), (button, value) -> controls.rumble = value),
			Button.builder(
					Component.translatable(this.profile == null ? "couchcraft.controls.reset" : "couchcraft.controls.same_as_p1"), button -> this.reset()
				)
				.width(150)
				.build()
		);
	}

	private static String degreesPerSecond(final float value) {
		return Math.round(value) + "°/s";
	}

	// ---------------------------------------------------------------- saving

	private void reset() {
		this.edited = this.profile == null ? new ControlSettings() : CouchConfig.get().controls.copy();
		this.save();
		this.minecraft.gui.setScreen(new ControlsScreen(this.lastScreen, this.profile));
	}

	private void save() {
		if (this.edited.isSameAs(this.saved())) {
			return;
		}

		Component problem = this.profile == null ? CouchConfig.changeControls(this.edited) : Profiles.get().changeControls(this.profile, this.edited);
		if (problem != null) {
			CouchToast.show(this.minecraft, problem);
		}
	}

	@Override
	public void removed() {
		super.removed();
		this.save();
	}
}
