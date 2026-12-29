package dev.couchcraft.gui;

import dev.couchcraft.Report;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.config.SharedWorld;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Guests;
import dev.couchcraft.context.HostSeat;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.context.ScreenPart;
import dev.couchcraft.context.ThreePlayerLayout;
import dev.couchcraft.context.TwoPlayerLayout;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.profile.PlayerColor;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.storage.LevelResource;
import org.jspecify.annotations.Nullable;

/**
 * Who plays with what. One row per player (their keyboard/controller and a selector to change it), one row per
 * connected controller (live activity light, owner, and a Vibrate button to find it on the couch), then settings.
 */
public final class CouchScreen extends OptionsSubScreen {
	private static final int ACTIVE_COLOR = 0x55FF55;
	private static final int IDLE_COLOR = 0x555555;
	/** What changes while the screen is open, like the activity lights. */
	private final List<Runnable> refreshers = new ArrayList<>();
	private @Nullable Rows rows;

	/** The displayed name can stay "Player2" as that guest goes from choosing to playing. */
	private record PlayerRow(PlayerContext player, String name, @Nullable Profile profile) {
	}

	private record Rows(List<PlayerRow> players, List<ScreenPart> parts, List<String> profiles, List<Gamepad> pads) {
	}

	public CouchScreen(final @Nullable Screen lastScreen) {
		super(lastScreen, Minecraft.getInstance().options, Component.translatable("couchcraft.settings.title"));
	}

	@Override
	protected void addOptions() {
		this.rows = rows();
		this.refreshers.clear();
		if (Couch.ready()) {
			this.addPlayers();
		}

		this.addProfiles();
		this.addControllers();
		this.addSettings();
	}

	// ---------------------------------------------------------------- players

	private void addPlayers() {
		this.list.addHeader(Component.translatable("couchcraft.settings.players"));
		Couch.contexts().forEach(this::addPlayer);

		Component problem = Guests.seatProblem(this.minecraft);
		if (problem == null) {
			this.list.addSmall(
				this.label(Component.translatable("couchcraft.settings.add_hint")), button(Component.translatable("couchcraft.settings.add"), this::choosePlayerToAdd)
			);
		} else {
			this.list.addSmall(this.label(gray(problem)), null);
		}
	}

	private void choosePlayerToAdd() {
		this.minecraft.gui.setScreen(new ProfileSelectScreen(this, null, null, profile -> {
			Guests.requestAdd(profile);
			this.reopen();
		}, this::reopen));
	}

	private void addPlayer(final PlayerContext player) {
		StringWidget name = this.label(playerLabel(player));
		AbstractWidget keyboardOrRemove = player.primary
			? this.label(gray(Component.translatable("couchcraft.settings.keyboard")))
			: button(Component.translatable("couchcraft.settings.remove", player.name()), () -> Guests.requestRemove(player));
		this.list.addSmall(name, keyboardOrRemove);

		List<Optional<Gamepad>> choices = new ArrayList<>();
		choices.add(Optional.empty());
		Gamepads.connected().forEach(pad -> choices.add(Optional.of(pad)));
		CycleButton<Optional<Gamepad>> selector = CycleButton.<Optional<Gamepad>>builder(pad -> padChoiceLabel(pad, player), Optional.ofNullable(player.pad))
			.withValues(choices)
			.create(Component.translatable("couchcraft.settings.controller"), (button, pad) -> PadOwners.assign(player, pad.orElse(null)));
		Button vibrate = button(Component.translatable("couchcraft.settings.vibrate"), () -> {
			if (player.pad != null) {
				player.pad.identify();
			}
		});
		this.list.addSmall(selector, vibrate);

		Button controls = button(
			Component.translatable("couchcraft.settings.controls"), () -> this.minecraft.gui.setScreen(new ControlsScreen(this, player.profile()))
		);
		controls.active = !player.isChoosing();
		this.list.addSmall(controls, Couch.isSplit() ? this.screenButton(player) : null);

		Profile profile = player.profile();
		if (profile != null) {
			Button skin = button(Component.translatable("couchcraft.settings.skin"), () -> this.minecraft.gui.setScreen(new SkinScreen(this, profile)));
			// The account has its own.
			this.list.addSmall(this.colorButton(profile), profile.isAccount() ? null : skin);
		}

		this.refreshers.add(() -> {
			name.setMessage(playerLabel(player));
			selector.setValue(Optional.ofNullable(player.pad));
			vibrate.active = player.pad != null && player.pad.isConnected();
		});
	}

	/** The one they want: if somebody else is already playing with it, they get another one meanwhile. */
	private CycleButton<PlayerColor> colorButton(final Profile profile) {
		return CycleButton.builder(PlayerColor::label, profile.color())
			.withValues(PlayerColor.values())
			.create(Component.translatable("couchcraft.settings.color"), (button, color) -> {
				Component problem = Profiles.get().changeColor(profile, color);
				if (problem != null) {
					button.setValue(profile.color());
					CouchToast.show(this.minecraft, problem);
				}
			});
	}

	private Button screenButton(final PlayerContext player) {
		Component screen = CommonComponents.optionNameValue(Component.translatable("couchcraft.settings.screen"), ScreenLayout.partOf(player).label());
		return button(screen, () -> this.minecraft.gui.setScreen(new ScreenSelectScreen(this, player)));
	}

	private static Component playerLabel(final PlayerContext player) {
		return player.tag()
			.withStyle(ChatFormatting.BOLD)
			.append("  ")
			.append(player.isChoosing() ? gray(Component.translatable("couchcraft.settings.choosing")) : white(player.name()));
	}

	private static Component padChoiceLabel(final Optional<Gamepad> choice, final PlayerContext player) {
		if (choice.isEmpty()) {
			return Component.translatable(player.primary ? "couchcraft.settings.keyboard_only" : "couchcraft.settings.no_controller");
		}

		Gamepad pad = choice.get();
		MutableComponent label = Component.literal(Gamepads.number(pad) + " · " + pad.name());
		PlayerContext owner = pad.owner();
		return owner == null || owner == player ? label : label.append(gray(Component.literal(" (P" + (owner.slot + 1) + ")")));
	}

	// ---------------------------------------------------------------- profiles

	private void addProfiles() {
		this.list.addHeader(Component.translatable("couchcraft.settings.profiles"));
		Profiles.get().all().forEach(this::addProfile);
		this.list.addSmall(
			this.label(gray(Component.translatable("couchcraft.settings.profiles_hint"))),
			button(
				Component.translatable("couchcraft.profiles.new"), () -> this.minecraft.gui.setScreen(NameEntryScreen.create(this, profile -> this.reopen()))
			)
		);
	}

	private void addProfile(final Profile profile) {
		PlayerContext user = Profiles.playerUsing(profile);
		MutableComponent label = white(profile.name());
		if (user != null) {
			label.append("  ").append(Component.translatable("couchcraft.profiles.playing_as", user.tag()).withColor(user.color().rgb()));
		}

		if (profile.isAccount()) {
			this.list.addSmall(this.label(label), this.label(gray(Component.translatable("couchcraft.settings.account"))));
			return;
		}

		Button rename = button(
			Component.translatable("couchcraft.profiles.rename"), () -> this.minecraft.gui.setScreen(NameEntryScreen.rename(this, profile, this::reopen))
		);
		// A profile that's playing keeps its name until that player leaves.
		rename.active = user == null;
		this.list.addSmall(this.label(label), rename);
	}

	// ---------------------------------------------------------------- controllers

	private void addControllers() {
		this.list.addHeader(Component.translatable("couchcraft.settings.controllers"));
		List<Gamepad> pads = Gamepads.connected();
		if (pads.isEmpty()) {
			this.list.addSmall(this.label(gray(Component.translatable("couchcraft.settings.no_controllers"))), null);
		}

		for (Gamepad pad : pads) {
			StringWidget row = this.label(controllerLabel(pad));
			this.list.addSmall(row, button(Component.translatable("couchcraft.settings.vibrate"), pad::identify));
			this.refreshers.add(() -> row.setMessage(controllerLabel(pad)));
		}
	}

	private static Component controllerLabel(final Gamepad pad) {
		PlayerContext owner = pad.owner();
		return Component.literal("● ")
			.withColor(pad.isActive() || pad.isIdentifying() ? ACTIVE_COLOR : IDLE_COLOR)
			.append(white(Gamepads.number(pad) + " · " + pad.name() + "  "))
			.append(gray(Component.literal(pad.battery().isPresent() ? pad.battery().getAsInt() + "%  " : "")))
			.append(owner == null ? gray(Component.translatable("couchcraft.settings.free")) : owner.tag().withStyle(ChatFormatting.BOLD));
	}

	// ---------------------------------------------------------------- settings

	private void addSettings() {
		CouchConfig config = CouchConfig.get();
		this.list.addHeader(Component.translatable("couchcraft.settings.options"));
		this.list.addBig(this.whoPlaysButton(config));
		IntegratedServer server = this.minecraft.getSingleplayerServer();
		if (server != null) {
			this.list.addBig(this.sharedWorldButton(server.getWorldPath(LevelResource.ROOT)));
		}

		this.list.addSmall(
			CycleButton.onOffBuilder(config.showJoinHint)
				.create(Component.translatable("couchcraft.settings.join_hint"), (button, value) -> config.showJoinHint = value),
			CycleButton.builder(CouchScreen::layoutLabel, config.twoPlayerLayout)
				.withValues(TwoPlayerLayout.values())
				.create(Component.translatable("couchcraft.settings.two_players"), (button, value) -> {
					config.twoPlayerLayout = value;
					ScreenLayout.markDirty();
				})
		);
		this.list.addSmall(
			CycleButton.onOffBuilder(config.canGoToPlayers)
				.create(Component.translatable("couchcraft.settings.can_go_to_players"), (button, value) -> config.canGoToPlayers = value),
			CycleButton.builder(CouchScreen::layoutLabel, config.threePlayerLayout)
				.withValues(ThreePlayerLayout.values())
				.create(Component.translatable("couchcraft.settings.three_players"), (button, value) -> {
					config.threePlayerLayout = value;
					ScreenLayout.markDirty();
				})
		);
		this.list.addBig(
			CycleButton.onOffBuilder(config.padsInBackground)
				.create(Component.translatable("couchcraft.settings.background"), (button, value) -> config.padsInBackground = value)
		);
		this.list.addSmall(
			this.label(gray(Component.translatable("couchcraft.settings.report_hint"))),
			button(Component.translatable("couchcraft.settings.report"), this::copyReport)
		);
	}

	/** A profile, or nobody in particular: then it asks. */
	private CycleButton<Optional<Profile>> whoPlaysButton(final CouchConfig config) {
		List<Optional<Profile>> choices = new ArrayList<>();
		choices.add(Optional.of(Profiles.get().account()));
		choices.add(Optional.empty());
		Profiles.get().all().stream().filter(profile -> !profile.isAccount()).map(Optional::of).forEach(choices::add);
		return CycleButton.builder(CouchScreen::whoPlaysLabel, HostSeat.whoPlaysByDefault())
			.withValues(choices)
			.create(Component.translatable("couchcraft.settings.who_plays"), (button, profile) -> {
				config.askWhoPlays = profile.isEmpty();
				config.whoPlays = profile.filter(chosen -> !chosen.isAccount()).map(Profile::id).orElse(null);
			});
	}

	private static Component whoPlaysLabel(final Optional<Profile> choice) {
		if (choice.isEmpty()) {
			return Component.translatable("couchcraft.settings.who_plays_ask");
		}

		Profile profile = choice.get();
		return profile.isAccount() ? Component.translatable("couchcraft.settings.account") : Component.translatable("couchcraft.settings.who_plays_always", profile.name());
	}

	/** Saved straight away, and not with the settings: it belongs to the world. */
	private CycleButton<Boolean> sharedWorldButton(final Path world) {
		return CycleButton.onOffBuilder(SharedWorld.isMarked(world)).create(Component.translatable("couchcraft.settings.shared_world"), (button, shared) -> {
			if (!SharedWorld.mark(world, shared)) {
				button.setValue(!shared);
				CouchToast.show(this.minecraft, CouchConfig.saveFailure());
			}
		});
	}

	private void copyReport() {
		this.minecraft.keyboardHandler.setClipboard(Report.of(this.minecraft));
		CouchToast.show(this.minecraft, Component.translatable("couchcraft.settings.report_copied"));
	}

	private static Component layoutLabel(final TwoPlayerLayout layout) {
		return Component.translatable(layout == TwoPlayerLayout.STACKED ? "couchcraft.settings.stacked" : "couchcraft.settings.side_by_side");
	}

	private static Component layoutLabel(final ThreePlayerLayout layout) {
		return Component.translatable("couchcraft.settings.wide", ScreenPart.forPlayers(3, TwoPlayerLayout.STACKED, layout).getFirst().label());
	}

	// ---------------------------------------------------------------- widgets

	private StringWidget label(final Component message) {
		return new StringWidget(150, 20, message, this.font).setMaxWidth(150, StringWidget.TextOverflow.SCROLLING);
	}

	private static Button button(final Component message, final Runnable action) {
		return Button.builder(message, button -> action.run()).width(150).build();
	}

	private static MutableComponent gray(final Component message) {
		return message.copy().withStyle(ChatFormatting.GRAY);
	}

	private static MutableComponent white(final String message) {
		return Component.literal(message).withStyle(ChatFormatting.WHITE);
	}

	// ---------------------------------------------------------------- lifecycle

	/** What decides which rows there are. When it changes (a controller plugged in, a player joined), the screen is built again. */
	private static Rows rows() {
		return new Rows(
			ScreenLayout.players().stream().map(player -> new PlayerRow(player, player.name(), player.profile())).toList(),
			ScreenLayout.parts(),
			Profiles.get().all().stream().map(Profile::name).toList(),
			Gamepads.connected()
		);
	}

	private void reopen() {
		this.minecraft.gui.setScreen(new CouchScreen(this.lastScreen));
	}

	@Override
	public void tick() {
		super.tick();
		if (rows().equals(this.rows)) {
			this.refreshers.forEach(Runnable::run);
		} else {
			this.reopen();
		}
	}

	@Override
	public void removed() {
		super.removed();
		if (!CouchConfig.save()) {
			ScreenLayout.markDirty();
			CouchToast.show(this.minecraft, CouchConfig.saveFailure());
		}
	}
}
