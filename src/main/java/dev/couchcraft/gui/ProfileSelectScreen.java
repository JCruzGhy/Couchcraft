package dev.couchcraft.gui;

import dev.couchcraft.context.Guests;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.input.DeviceKey;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jspecify.annotations.Nullable;

/**
 * "Who's playing?" A joining player picks one of the saved profiles (the one last used with their controller is
 * offered first), makes a new one, or renames one. Each profile keeps its own save in every world.
 */
public final class ProfileSelectScreen extends OptionsSubScreen implements CursorHint {
	private final @Nullable PlayerContext joining;
	private final @Nullable String deviceKey;
	private final Consumer<Profile> onPlay;
	private final Runnable onCancel;
	private @Nullable AbstractWidget cursorTarget;
	private boolean done;

	/**
	 * @param joining   the player who is choosing, shown in the title; null when someone picks for a new player
	 * @param deviceKey the controller choosing, to offer the profile it played with last time
	 */
	public ProfileSelectScreen(
		final @Nullable Screen parent,
		final @Nullable PlayerContext joining,
		final @Nullable String deviceKey,
		final Consumer<Profile> onPlay,
		final Runnable onCancel
	) {
		super(parent, Minecraft.getInstance().options, title(joining));
		this.joining = joining;
		this.deviceKey = deviceKey;
		this.onPlay = onPlay;
		this.onCancel = onCancel;
	}

	private static Component title(final @Nullable PlayerContext joining) {
		if (joining == null) {
			return Component.translatable("couchcraft.profiles.title_add");
		}

		return Component.translatable("couchcraft.profiles.title", joining.tag().withStyle(ChatFormatting.BOLD));
	}

	@Override
	protected void addOptions() {
		Profile suggested = Profiles.get().suggestFor(this.deviceKey);
		if (suggested != null) {
			MutableComponent play = Component.translatable("couchcraft.profiles.play", suggested.name());
			if (DeviceKey.canBeSame(suggested.lastDevice(), this.deviceKey)) {
				play = play.append(Component.literal("  ★").withStyle(ChatFormatting.GOLD));
			}

			Button playButton = Button.builder(play, button -> this.choose(suggested)).width(310).build();
			this.list.addBig(playButton);
			this.cursorTarget = playButton;
		}

		this.list.addHeader(Component.translatable("couchcraft.profiles.saved"));
		for (Profile profile : Profiles.get().all()) {
			PlayerContext user = Profiles.playerUsing(profile);
			MutableComponent label = Component.literal(profile.name());
			if (user != null) {
				label.append("  · ").append(user.tag());
			}

			Button pick = Button.builder(label, button -> this.choose(profile)).width(150).build();
			pick.active = user == null;
			Button rename = Button.builder(
					Component.translatable("couchcraft.profiles.rename"),
					button -> this.minecraft.gui.setScreen(NameEntryScreen.rename(this, profile, this::reopen))
				)
				.width(150)
				.build();
			rename.active = user == null && !profile.isAccount();
			this.list.addSmall(pick, rename);
		}

		Button create = Button.builder(
				Component.translatable("couchcraft.profiles.new"), button -> this.minecraft.gui.setScreen(NameEntryScreen.create(this, this::choose))
			)
			.width(150)
			.build();
		if (this.cursorTarget == null) {
			this.cursorTarget = create;
		}

		this.list.addSmall(create, null);
	}

	@Override
	protected void addFooter() {
		this.layout.addToFooter(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).width(200).build());
	}

	private void choose(final Profile profile) {
		if (this.done) {
			return;
		}

		Component problem = this.problemJoiningAs(profile);
		if (problem != null) {
			CouchToast.show(this.minecraft, problem);
			this.reopen();
			return;
		}

		this.done = true;
		this.onPlay.accept(profile);
	}

	private @Nullable Component problemJoiningAs(final Profile profile) {
		// Someone who is joining already has their place and their controller; a new player needs both.
		Component addProblem = this.joining == null ? Guests.addProblem(this.minecraft) : null;
		return addProblem != null ? addProblem : Guests.profileProblem(this.minecraft, profile);
	}

	/** Profiles changed, or can't be played right now. */
	private void reopen() {
		this.minecraft.gui.setScreen(new ProfileSelectScreen(this.lastScreen, this.joining, this.deviceKey, this.onPlay, this.onCancel));
	}

	@Override
	public void onClose() {
		if (!this.done) {
			this.done = true;
			this.onCancel.run();
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public @Nullable AbstractWidget couchcraft$cursorTarget() {
		return this.cursorTarget;
	}
}
