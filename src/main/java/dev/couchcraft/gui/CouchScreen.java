package dev.couchcraft.gui;

import dev.couchcraft.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Guests;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.context.TwoPlayerLayout;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import net.minecraft.client.gui.screens.ConfirmScreen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

/**
 * Who plays with what. One row per player (their keyboard/controller and a selector to change it), one row per
 * connected controller (live activity light, owner, and a Vibrate button to find it on the couch), then settings.
 */
public final class CouchScreen extends OptionsSubScreen {
	private static final int ACTIVE_COLOR = 0x55FF55;
	private static final int IDLE_COLOR = 0x555555;
	private final List<Runnable> refreshers = new ArrayList<>();
	private String signature = "";

	public CouchScreen(final @Nullable Screen lastScreen) {
		super(lastScreen, Minecraft.getInstance().options, Component.translatable("couchcraft.settings.title"));
	}

	/** A pad option for the per-player selector; a null pad means "no controller". */
	private record PadChoice(@Nullable Gamepad pad) {
	}

	@Override
	protected void addOptions() {
		this.signature = signature();
		this.refreshers.clear();
		this.addPlayers();
		this.addProfiles();
		this.addControllers();
		this.addSettings();
	}

	// ---------------------------------------------------------------- players

	private void addPlayers() {
		this.list.addHeader(Component.translatable("couchcraft.settings.players"));
		if (!Couch.ready()) {
			return;
		}

		for (PlayerContext context : Couch.contexts()) {
			this.addPlayer(context);
		}

		Component problem = Guests.seatProblem(this.minecraft);
		if (problem == null) {
			this.list.addSmall(
				label(Component.translatable("couchcraft.settings.add_hint")),
				Button.builder(Component.translatable("couchcraft.settings.add"), button -> this.minecraft.gui.setScreen(new ProfileSelectScreen(this, null, null, profile -> {
					Guests.requestAdd(profile);
					this.minecraft.gui.setScreen(new CouchScreen(this.lastScreen));
				}, () -> this.minecraft.gui.setScreen(this)))).width(150).build()
			);
		} else {
			this.list.addSmall(label(problem.copy().withStyle(ChatFormatting.GRAY)), null);
		}
	}

	private void addPlayer(final PlayerContext context) {
		StringWidget name = label(playerLabel(context));
		AbstractWidget right = context.primary
			? label(Component.translatable("couchcraft.settings.keyboard").withStyle(ChatFormatting.GRAY))
			: Button.builder(Component.translatable("couchcraft.settings.remove", context.name), button -> {
				Guests.requestRemove(context);
				button.active = false;
			}).width(150).build();
		this.list.addSmall(name, right);

		List<PadChoice> choices = new ArrayList<>();
		choices.add(new PadChoice(null));
		for (Gamepad pad : Gamepads.connected()) {
			choices.add(new PadChoice(pad));
		}

		CycleButton<PadChoice> selector = CycleButton.<PadChoice>builder(choice -> choiceLabel(choice, context), new PadChoice(context.pad))
			.withValues(choices)
			.create(Component.translatable("couchcraft.settings.controller"), (button, choice) -> PadOwners.assign(context, choice.pad()));
		Button vibrate = Button.builder(Component.translatable("couchcraft.settings.vibrate"), button -> {
			if (context.pad != null) {
				context.pad.identify();
			}
		}).width(150).build();
		this.list.addSmall(selector, vibrate);

		if (Couch.isSplit()) {
			Button screen = Button.builder(
					CommonComponents.optionNameValue(Component.translatable("couchcraft.settings.screen"), ScreenLayout.partOf(context).label()),
					button -> this.minecraft.gui.setScreen(new ScreenSelectScreen(this, context))
				)
				.width(150)
				.build();
			this.list.addSmall(screen, null);
		}

		this.refreshers.add(() -> {
			name.setMessage(playerLabel(context));
			selector.setValue(new PadChoice(context.pad));
			vibrate.active = context.pad != null && context.pad.isConnected();
		});
	}

	private static Component playerLabel(final PlayerContext context) {
		MutableComponent label = context.tag().withStyle(ChatFormatting.BOLD).append("  ");
		if (!context.primary && context.profile == null) {
			return label.append(Component.translatable("couchcraft.settings.choosing").withStyle(ChatFormatting.GRAY));
		}

		return label.append(Component.literal(context.name).withStyle(ChatFormatting.WHITE));
	}

	private static Component choiceLabel(final PadChoice choice, final PlayerContext context) {
		if (choice.pad() == null) {
			return context.primary ? Component.translatable("couchcraft.settings.keyboard_only") : Component.translatable("couchcraft.settings.no_controller");
		}

		MutableComponent label = Component.literal(Gamepads.number(choice.pad()) + " · " + choice.pad().name());
		PlayerContext owner = choice.pad().owner();
		if (owner != null && owner != context) {
			label.append(Component.literal(" (P" + (owner.slot + 1) + ")").withStyle(ChatFormatting.GRAY));
		}

		return label;
	}

	// ---------------------------------------------------------------- profiles

	private void addProfiles() {
		this.list.addHeader(Component.translatable("couchcraft.settings.profiles"));
		for (Profile profile : Profiles.all()) {
			PlayerContext user = Profiles.playerUsing(profile);
			MutableComponent label = Component.literal(profile.name()).withStyle(ChatFormatting.WHITE);
			if (user != null) {
				label.append("  ").append(Component.translatable("couchcraft.profiles.playing_as", user.tag()).withColor(user.color() & 0xFFFFFF));
			}

			Button rename = Button.builder(Component.translatable("couchcraft.profiles.rename"), button -> this.minecraft.gui.setScreen(new NameEntryScreen(
				this,
				Component.translatable("couchcraft.profiles.rename_title", profile.name()),
				profile.name(),
				profile,
				name -> {
					Profiles.rename(profile, name);
					this.minecraft.gui.setScreen(new CouchScreen(this.lastScreen));
				},
				() -> this.minecraft.gui.setScreen(new ConfirmScreen(
					confirmed -> {
						if (confirmed) {
							Profiles.delete(profile);
						}

						this.minecraft.gui.setScreen(new CouchScreen(this.lastScreen));
					},
					Component.translatable("couchcraft.profiles.delete_title", profile.name()),
					Component.translatable("couchcraft.profiles.delete_body")
				))
			))).width(150).build();
			// A profile that's playing keeps its name until that player leaves.
			rename.active = user == null;
			this.list.addSmall(label(label), rename);
		}

		this.list.addSmall(
			label(Component.translatable("couchcraft.settings.profiles_hint").withStyle(ChatFormatting.GRAY)),
			Button.builder(Component.translatable("couchcraft.profiles.new"), button -> this.minecraft.gui.setScreen(new NameEntryScreen(
				this,
				Component.translatable("couchcraft.profiles.new"),
				Profiles.suggestName(),
				null,
				name -> {
					Profiles.create(name);
					this.minecraft.gui.setScreen(new CouchScreen(this.lastScreen));
				},
				null
			))).width(150).build()
		);
	}

	// ---------------------------------------------------------------- controllers

	private void addControllers() {
		this.list.addHeader(Component.translatable("couchcraft.settings.controllers"));
		List<Gamepad> pads = Gamepads.connected();
		if (pads.isEmpty()) {
			this.list.addSmall(label(Component.translatable("couchcraft.settings.no_controllers").withStyle(ChatFormatting.GRAY)), null);
			return;
		}

		for (Gamepad pad : pads) {
			StringWidget row = label(controllerLabel(pad));
			Button vibrate = Button.builder(Component.translatable("couchcraft.settings.vibrate"), button -> pad.identify()).width(150).build();
			this.list.addSmall(row, vibrate);
			this.refreshers.add(() -> row.setMessage(controllerLabel(pad)));
		}
	}

	private static Component controllerLabel(final Gamepad pad) {
		boolean lit = pad.isActive() || pad.isIdentifying();
		MutableComponent label = Component.literal("● ").withColor(lit ? ACTIVE_COLOR : IDLE_COLOR);
		label.append(Component.literal(Gamepads.number(pad) + " · " + pad.name() + "  ").withStyle(ChatFormatting.WHITE));
		PlayerContext owner = pad.owner();
		if (owner == null) {
			label.append(Component.translatable("couchcraft.settings.free").withStyle(ChatFormatting.GRAY));
		} else {
			label.append(owner.tag().withStyle(ChatFormatting.BOLD));
		}

		return label;
	}

	// ---------------------------------------------------------------- settings

	private void addSettings() {
		CouchConfig config = CouchConfig.get();
		this.list.addHeader(Component.translatable("couchcraft.settings.options"));
		this.list.addSmall(
			new CouchSlider(
				Component.translatable("couchcraft.settings.look_speed"),
				CouchConfig.LOOK_SPEED_YAW,
				() -> config.lookSpeedYaw,
				value -> {
					config.lookSpeedYaw = (float)value;
					config.lookSpeedPitch = (float)value * CouchConfig.PITCH_PER_YAW;
				},
				value -> Math.round(value) + "°/s"
			),
			CycleButton.onOffBuilder(config.invertLookY)
				.create(Component.translatable("couchcraft.settings.invert_look"), (button, value) -> config.invertLookY = value)
		);
		this.list.addSmall(
			new CouchSlider(
				Component.translatable("couchcraft.settings.deadzone"), CouchConfig.STICK_DEADZONE, () -> config.stickDeadzone, value -> config.stickDeadzone = (float)value,
				value -> Math.round(value * 100.0) + "%"
			),
			new CouchSlider(
				Component.translatable("couchcraft.settings.cursor_speed"), CouchConfig.CURSOR_SPEED, () -> config.cursorSpeed, value -> config.cursorSpeed = (float)value,
				value -> String.valueOf(Math.round(value))
			)
		);
		this.list.addSmall(
			CycleButton.onOffBuilder(config.rumble).create(Component.translatable("couchcraft.settings.rumble"), (button, value) -> config.rumble = value),
			CycleButton.onOffBuilder(config.showJoinHint).create(Component.translatable("couchcraft.settings.join_hint"), (button, value) -> config.showJoinHint = value)
		);
		this.list.addSmall(
			CycleButton.<TwoPlayerLayout>builder(
					layout -> layout == TwoPlayerLayout.STACKED
						? Component.translatable("couchcraft.settings.stacked")
						: Component.translatable("couchcraft.settings.side_by_side"),
					config.twoPlayerLayout
				)
				.withValues(TwoPlayerLayout.values())
				.create(Component.translatable("couchcraft.settings.two_players"), (button, value) -> {
					config.twoPlayerLayout = value;
					ScreenLayout.markDirty();
				}),
			null
		);
	}

	// ---------------------------------------------------------------- lifecycle

	private StringWidget label(final Component message) {
		return new StringWidget(150, 20, message, this.font).setMaxWidth(150, StringWidget.TextOverflow.SCROLLING);
	}

	/** Changes that alter which rows exist (a controller plugged in, a player joined) rebuild the screen. */
	private static String signature() {
		StringBuilder builder = new StringBuilder();
		if (Couch.ready()) {
			for (PlayerContext context : Couch.contexts()) {
				builder.append(context.slot).append(context.name).append(';');
			}

			builder.append(CouchConfig.get().twoPlayerLayout).append(':');
			for (PlayerContext context : ScreenLayout.players()) {
				builder.append(context.slot).append(',');
			}
		}

		builder.append('|');
		for (Profile profile : Profiles.all()) {
			builder.append(profile.name()).append(';');
		}

		builder.append('|');
		for (Gamepad pad : Gamepads.connected()) {
			builder.append(System.identityHashCode(pad)).append(';');
		}

		return builder.toString();
	}

	@Override
	public void tick() {
		super.tick();
		if (!signature().equals(this.signature)) {
			this.minecraft.gui.setScreen(new CouchScreen(this.lastScreen));
			return;
		}

		this.refreshers.forEach(Runnable::run);
	}

	@Override
	public void removed() {
		super.removed();
		CouchConfig.save();
	}
}
