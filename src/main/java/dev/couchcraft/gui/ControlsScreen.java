package dev.couchcraft.gui;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.PadAction;
import dev.couchcraft.input.PadBrand;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** How the controller behaves for one player. Works on a copy, which is saved on closing. */
public final class ControlsScreen extends OptionsSubScreen implements ButtonPrompt {
	/** Whose controls these are, or null for P1's. */
	private final @Nullable Profile profile;
	private ControlSettings edited;
	/** To save only what this player changed: someone else can have the same controls open. */
	private ControlSettings unedited;
	private final Map<PadAction, Button> buttons = new EnumMap<>(PadAction.class);
	/** The action whose button is being chosen. */
	private @Nullable PadAction choosing;

	public ControlsScreen(final Screen parent, final @Nullable Profile profile) {
		super(parent, Minecraft.getInstance().options, title(profile));
		this.profile = profile;
		this.edited = this.saved().copy();
		this.unedited = this.saved().copy();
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
		this.addSettings();
		if (this.profile != null) {
			this.addOwnOptions();
		}

		this.addButtons();
	}

	private void addSettings() {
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
			CycleButton.onOffBuilder(controls.aimAssist)
				.withTooltip(value -> Tooltip.create(Component.translatable("couchcraft.controls.aim_assist_hint")))
				.create(Component.translatable("couchcraft.controls.aim_assist"), (button, value) -> controls.aimAssist = value)
		);
		this.list.addSmall(
			CycleButton.onOffBuilder(controls.buttonHints)
				.create(Component.translatable("couchcraft.controls.button_hints"), (button, value) -> controls.buttonHints = value),
			Button.builder(Component.translatable("couchcraft.controls.guide"), button -> this.showController()).width(150).build()
		);
		this.list.addSmall(
			CycleButton.onOffBuilder(controls.craftFromList)
				.create(Component.translatable("couchcraft.controls.craft_from_list"), (button, value) -> controls.craftFromList = value),
			Button.builder(
					Component.translatable(this.profile == null ? "couchcraft.controls.reset" : "couchcraft.controls.same_as_p1"), button -> this.reset()
				)
				.width(150)
				.build()
		);
	}

	/** What Minecraft's options have for everyone. P1 changes it there. */
	private void addOwnOptions() {
		ControlSettings controls = this.edited;
		this.list.addHeader(Component.translatable("couchcraft.controls.own_options"));
		this.list.addSmall(
			CycleButton.<Optional<Boolean>>builder(ControlsScreen::autoJumpLabel, Optional.ofNullable(controls.autoJump))
				.withValues(Optional.empty(), Optional.of(true), Optional.of(false))
				.create(Component.translatable("options.autoJump"), (button, value) -> controls.autoJump = value.orElse(null)),
			new CouchSlider(Component.translatable("options.fov"), ControlSettings.FOV, controls.fov, value -> controls.fov = value, ControlsScreen::fovLabel)
		);
	}

	private static Component autoJumpLabel(final Optional<Boolean> value) {
		return value.map(CommonComponents::optionStatus).orElse(Component.translatable("couchcraft.controls.as_everyone"));
	}

	private static String fovLabel(final float value) {
		return value < ControlSettings.MIN_FOV ? Component.translatable("couchcraft.controls.as_everyone").getString() : String.valueOf(Math.round(value));
	}

	private void addButtons() {
		this.list.addHeader(Component.translatable("couchcraft.controls.buttons"));
		for (PadAction action : PadAction.values()) {
			this.buttons.put(action, Button.builder(Component.empty(), button -> this.choosing = action).width(150).build());
		}

		this.list.addSmall(List.copyOf(this.buttons.values()));
		this.refreshButtons();
	}

	private static String degreesPerSecond(final float value) {
		return Math.round(value) + "°/s";
	}

	// ---------------------------------------------------------------- choosing a button

	/** With the controller of whoever has this screen open, which P1 may not have. */
	private void refreshButtons() {
		Gamepad pad = Couch.current().pad;
		if (pad == null) {
			this.choosing = null;
		}

		PadBrand brand = this.brand();
		this.buttons.forEach((action, button) -> {
			button.active = pad != null;
			button.setMessage(CommonComponents.optionNameValue(action.label(), this.buttonLabel(action, brand)));
		});
	}

	/** With the changes that aren't saved yet. */
	private void showController() {
		String name = this.profile == null ? Couch.primary().name() : this.profile.name();
		this.minecraft.gui.setScreen(new ControllerGuideScreen(this, name, this.edited, this.brand()));
	}

	private PadBrand brand() {
		Gamepad pad = Couch.current().pad;
		return pad == null ? PadBrand.XBOX : pad.brand();
	}

	private Component buttonLabel(final PadAction action, final PadBrand brand) {
		return action == this.choosing
			? Component.translatable("couchcraft.controls.press_button").withStyle(ChatFormatting.YELLOW)
			: Component.literal(this.edited.button(action).symbol(brand));
	}

	@Override
	public void tick() {
		super.tick();
		this.refreshButtons();
	}

	@Override
	public boolean isWaitingForButton() {
		return this.choosing != null;
	}

	/** One that can't be chosen, START, leaves everything as it was. */
	@Override
	public void answer(final PadButton button) {
		if (button.isAssignable()) {
			this.edited.assign(this.choosing, button);
		}

		this.choosing = null;
	}

	// ---------------------------------------------------------------- saving

	private void reset() {
		this.edited = this.profile == null ? new ControlSettings() : CouchConfig.get().controls.copy();
		this.save();
		this.minecraft.gui.setScreen(new ControlsScreen(this.lastScreen, this.profile));
	}

	private void save() {
		if (this.edited.isSameAs(this.unedited)) {
			return;
		}

		this.unedited = this.edited.copy();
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
