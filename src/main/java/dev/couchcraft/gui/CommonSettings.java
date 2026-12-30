package dev.couchcraft.gui;

import dev.couchcraft.Report;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.config.SharedWorld;
import dev.couchcraft.context.HostSeat;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.context.ScreenPart;
import dev.couchcraft.context.ThreePlayerLayout;
import dev.couchcraft.context.TwoPlayerLayout;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;

/** The last part of {@link CouchScreen}: what is the same for everyone. The screen saves it when it closes. */
final class CommonSettings {
	private final Minecraft minecraft;
	private final CouchConfig config = CouchConfig.get();

	CommonSettings(final Minecraft minecraft) {
		this.minecraft = minecraft;
	}

	void addTo(final OptionsList list) {
		list.addHeader(Component.translatable("couchcraft.settings.options"));
		list.addBig(this.whoPlaysButton());
		IntegratedServer server = this.minecraft.getSingleplayerServer();
		if (server != null) {
			list.addBig(this.sharedWorldButton(server.getWorldPath(LevelResource.ROOT)));
		}

		list.addSmall(
			CycleButton.onOffBuilder(this.config.showJoinHint)
				.create(Component.translatable("couchcraft.settings.join_hint"), (button, value) -> this.config.showJoinHint = value),
			CycleButton.builder(CommonSettings::layoutLabel, this.config.twoPlayerLayout)
				.withValues(TwoPlayerLayout.values())
				.create(Component.translatable("couchcraft.settings.two_players"), (button, value) -> {
					this.config.twoPlayerLayout = value;
					ScreenLayout.markDirty();
				})
		);
		list.addSmall(
			CycleButton.onOffBuilder(this.config.canGoToPlayers)
				.create(Component.translatable("couchcraft.settings.can_go_to_players"), (button, value) -> this.config.canGoToPlayers = value),
			CycleButton.builder(CommonSettings::layoutLabel, this.config.threePlayerLayout)
				.withValues(ThreePlayerLayout.values())
				.create(Component.translatable("couchcraft.settings.three_players"), (button, value) -> {
					this.config.threePlayerLayout = value;
					ScreenLayout.markDirty();
				})
		);
		list.addBig(
			CycleButton.onOffBuilder(this.config.padsInBackground)
				.create(Component.translatable("couchcraft.settings.background"), (button, value) -> this.config.padsInBackground = value)
		);
		list.addSmall(
			CouchScreen.label(CouchScreen.gray(Component.translatable("couchcraft.settings.report_hint"))),
			CouchScreen.button(Component.translatable("couchcraft.settings.report"), this::copyReport)
		);
	}

	/** A profile, or nobody in particular: then it asks. */
	private CycleButton<Optional<Profile>> whoPlaysButton() {
		List<Optional<Profile>> choices = new ArrayList<>();
		choices.add(Optional.of(Profiles.get().account()));
		choices.add(Optional.empty());
		Profiles.get().all().stream().filter(profile -> !profile.isAccount()).map(Optional::of).forEach(choices::add);
		return CycleButton.builder(CommonSettings::whoPlaysLabel, HostSeat.whoPlaysByDefault())
			.withValues(choices)
			.create(Component.translatable("couchcraft.settings.who_plays"), (button, profile) -> {
				this.config.askWhoPlays = profile.isEmpty();
				this.config.whoPlays = profile.filter(chosen -> !chosen.isAccount()).map(Profile::id).orElse(null);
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
}
