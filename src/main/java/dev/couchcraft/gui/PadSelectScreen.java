package dev.couchcraft.gui;

import dev.couchcraft.context.PadChange;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.profile.Profile;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Which controller a player gets, and what that means for whoever has it. Nothing changes until one is chosen, and those that would leave
 * someone with nothing to play with can't be.
 */
public final class PadSelectScreen extends OptionsSubScreen implements CursorHint {
	private static final int WIDE = 310;

	/** Null for someone who isn't playing yet, who can only have a free one. */
	private final @Nullable PlayerContext player;
	private final Consumer<@Nullable Gamepad> onChosen;
	private final Runnable onCancel;
	/** What changes while the screen is open, like the activity lights. */
	private final List<Runnable> refreshers = new ArrayList<>();
	private @Nullable Situation situation;
	private @Nullable AbstractWidget cursorTarget;

	private record Holding(Gamepad pad, @Nullable PlayerContext owner) {
	}

	/** What the choices depend on. */
	private record Situation(List<Holding> pads, @Nullable Gamepad own) {
	}

	private PadSelectScreen(
		final Component title, final @Nullable PlayerContext player, final Consumer<@Nullable Gamepad> onChosen, final Runnable onCancel
	) {
		super(null, Minecraft.getInstance().options, title);
		this.player = player;
		this.onChosen = onChosen;
		this.onCancel = onCancel;
	}

	/** Changes the one {@code player} has, and goes back to {@code parent}. */
	static PadSelectScreen change(final Screen parent, final PlayerContext player) {
		Runnable back = () -> Minecraft.getInstance().gui.setScreen(parent);
		return new PadSelectScreen(title(player.name()), player, pad -> {
			PadOwners.assign(player, pad);
			back.run();
		}, back);
	}

	/** For whoever is going to join as {@code profile}. */
	static PadSelectScreen joining(final Profile profile, final Consumer<Gamepad> onChosen, final Runnable onCancel) {
		return new PadSelectScreen(title(profile.name()), null, onChosen::accept, onCancel);
	}

	private static Component title(final String name) {
		return Component.translatable("couchcraft.settings.choose_controller", name);
	}

	private List<Gamepad> pads() {
		return this.player == null ? PadOwners.free() : Gamepads.connected();
	}

	private Situation now() {
		return new Situation(this.pads().stream().map(pad -> new Holding(pad, pad.owner())).toList(), this.player == null ? null : this.player.pad);
	}

	@Override
	protected void addOptions() {
		this.situation = this.now();
		this.refreshers.clear();
		List<Gamepad> pads = this.pads();
		if (pads.isEmpty()) {
			// For someone new there may be others, all of them taken.
			String why = this.player == null ? "couchcraft.join.no_free_controller" : "couchcraft.settings.no_controllers";
			this.list.addSmall(CouchScreen.label(CouchScreen.gray(Component.translatable(why))), null);
		}

		pads.forEach(this::addPad);
		if (this.player != null && this.player.primary) {
			Button keyboard = this.choice(Component.translatable("couchcraft.settings.keyboard_only"), null);
			this.list.addBig(keyboard);
			if (this.player.pad == null) {
				this.cursorTarget = keyboard;
			}
		}
	}

	private void addPad(final Gamepad pad) {
		Button choice = this.choice(CouchScreen.controllerLabel(pad), pad);
		choice.active = this.player == null || PadOwners.allows(this.player, pad);
		this.list.addBig(choice);
		this.list.addSmall(
			CouchScreen.label(CouchScreen.gray(this.consequence(pad))), CouchScreen.button(Component.translatable("couchcraft.settings.vibrate"), pad::identify)
		);
		this.refreshers.add(() -> {
			Component label = CouchScreen.controllerLabel(pad);
			// Its own colors would make it look as if it could be pressed.
			choice.setMessage(choice.active ? label : Component.literal(label.getString()));
		});
		if (this.player == null ? this.cursorTarget == null : pad == this.player.pad) {
			this.cursorTarget = choice;
		}
	}

	private Button choice(final Component label, final @Nullable Gamepad pad) {
		return Button.builder(label, button -> this.choose(pad)).width(WIDE).build();
	}

	private Component consequence(final Gamepad pad) {
		return switch (this.player == null ? PadChange.FREE : PadOwners.change(this.player, pad)) {
			case CURRENT -> Component.translatable("couchcraft.settings.controller_current");
			case FREE -> Component.empty();
			case SWAP -> Component.translatable("couchcraft.settings.controller_swap", pad.owner().tag());
			case HOST_TO_KEYBOARD -> Component.translatable("couchcraft.settings.controller_to_keyboard", pad.owner().tag());
			case LEAVES_OUT -> Component.translatable("couchcraft.settings.controller_leaves_out", pad.owner().tag());
		};
	}

	/** A controller can confirm before the next tick, when what it says may no longer be true. */
	private void choose(final @Nullable Gamepad pad) {
		if (this.now().equals(this.situation)) {
			this.onChosen.accept(pad);
		} else {
			this.update();
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (this.hasLeft() || !this.now().equals(this.situation)) {
			this.update();
		} else {
			this.refreshers.forEach(Runnable::run);
		}
	}

	private boolean hasLeft() {
		return this.player != null && this.player.isGone();
	}

	/** Someone came, left, or has another controller. */
	private void update() {
		if (this.hasLeft()) {
			this.onClose();
		} else {
			this.minecraft.gui.setScreen(new PadSelectScreen(this.title, this.player, this.onChosen, this.onCancel));
		}
	}

	@Override
	protected void addFooter() {
		this.layout.addToFooter(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).width(200).build());
	}

	@Override
	public void onClose() {
		this.onCancel.run();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	/** The one they have, so pressing A right away changes nothing. Who has none yet starts on the first. */
	@Override
	public @Nullable AbstractWidget couchcraft$cursorTarget() {
		return this.cursorTarget;
	}
}
