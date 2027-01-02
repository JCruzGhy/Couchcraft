package dev.couchcraft.gui;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PadChange;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import java.util.ArrayList;
import java.util.List;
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

	private final Screen parent;
	private final PlayerContext player;
	/** What changes while the screen is open, like the activity lights. */
	private final List<Runnable> refreshers = new ArrayList<>();
	private @Nullable Situation situation;
	private @Nullable AbstractWidget cursorTarget;

	private record Holding(Gamepad pad, @Nullable PlayerContext owner) {
	}

	/** What the choices depend on. */
	private record Situation(List<Holding> pads, @Nullable Gamepad own) {
	}

	public PadSelectScreen(final Screen parent, final PlayerContext player) {
		super(parent, Minecraft.getInstance().options, Component.translatable("couchcraft.settings.choose_controller", player.name()));
		this.parent = parent;
		this.player = player;
	}

	private Situation now() {
		return new Situation(Gamepads.connected().stream().map(pad -> new Holding(pad, pad.owner())).toList(), this.player.pad);
	}

	@Override
	protected void addOptions() {
		this.situation = this.now();
		this.refreshers.clear();
		List<Gamepad> pads = Gamepads.connected();
		if (pads.isEmpty()) {
			this.list.addSmall(CouchScreen.label(CouchScreen.gray(Component.translatable("couchcraft.settings.no_controllers"))), null);
		}

		pads.forEach(this::addPad);
		if (this.player.primary) {
			Button keyboard = this.choice(Component.translatable("couchcraft.settings.keyboard_only"), null);
			this.list.addBig(keyboard);
			if (this.player.pad == null) {
				this.cursorTarget = keyboard;
			}
		}
	}

	private void addPad(final Gamepad pad) {
		Button choice = this.choice(CouchScreen.controllerLabel(pad), pad);
		choice.active = PadOwners.allows(this.player, pad);
		this.list.addBig(choice);
		this.list.addSmall(
			CouchScreen.label(CouchScreen.gray(this.consequence(pad))), CouchScreen.button(Component.translatable("couchcraft.settings.vibrate"), pad::identify)
		);
		this.refreshers.add(() -> {
			Component label = CouchScreen.controllerLabel(pad);
			// Its own colors would make it look as if it could be pressed.
			choice.setMessage(choice.active ? label : Component.literal(label.getString()));
		});
		if (pad == this.player.pad) {
			this.cursorTarget = choice;
		}
	}

	private Button choice(final Component label, final @Nullable Gamepad pad) {
		return Button.builder(label, button -> this.choose(pad)).width(WIDE).build();
	}

	private Component consequence(final Gamepad pad) {
		PadChange change = PadOwners.change(this.player, pad);
		return switch (change) {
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
			PadOwners.assign(this.player, pad);
			this.onClose();
		} else {
			this.update();
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (this.now().equals(this.situation) && !this.player.isGone()) {
			this.refreshers.forEach(Runnable::run);
		} else {
			this.update();
		}
	}

	/** Someone came, left, or has another controller. */
	private void update() {
		if (Couch.contexts().contains(this.player)) {
			this.minecraft.gui.setScreen(new PadSelectScreen(this.parent, this.player));
		} else {
			this.onClose();
		}
	}

	@Override
	protected void addFooter() {
		this.layout.addToFooter(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).width(200).build());
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	/** The one they have, so pressing A right away changes nothing. */
	@Override
	public @Nullable AbstractWidget couchcraft$cursorTarget() {
		return this.cursorTarget;
	}
}
