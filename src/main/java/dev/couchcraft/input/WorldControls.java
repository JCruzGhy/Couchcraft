package dev.couchcraft.input;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.mixin.access.KeyMappingAccessor;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;

/** A controller while its player is in the world: key bindings, the hotbar and analog look. {@link CouchInput} does the walking. */
final class WorldControls {
	/** Entity.turn works in mouse units of 0.15 degrees. */
	private static final double DEGREES_PER_MOUSE_UNIT = 0.15;
	private static final float SPYGLASS_LOOK_SPEED = 0.2F;

	/** Which bindings this controller is holding down, so releases always match presses. */
	private final Set<Binding> holding = EnumSet.noneOf(Binding.class);

	private enum Binding {
		JUMP(PadButton.A, options -> options.keyJump),
		DROP(PadButton.B, options -> options.keyDrop),
		PICK(PadButton.X, options -> options.keyPickItem),
		INVENTORY(PadButton.Y, options -> options.keyInventory),
		ATTACK(PadButton.RT, options -> options.keyAttack),
		USE(PadButton.LT, options -> options.keyUse),
		SPRINT(PadButton.L3, options -> options.keySprint),
		PLAYER_LIST(PadButton.BACK, options -> options.keyPlayerList),
		PERSPECTIVE(PadButton.DPAD_UP, options -> options.keyTogglePerspective),
		SWAP_HANDS(PadButton.DPAD_DOWN, options -> options.keySwapOffhand);

		private final PadButton button;
		private final Function<Options, KeyMapping> mapping;

		Binding(final PadButton button, final Function<Options, KeyMapping> mapping) {
			this.button = button;
			this.mapping = mapping;
		}
	}

	void frame(final Minecraft minecraft, final Gamepad pad, final ControlSettings controls, final LocalPlayer player, final float seconds) {
		for (Binding binding : Binding.values()) {
			if (pad.pressed(binding.button)) {
				this.press(minecraft.options, binding);
			} else if (!pad.held(binding.button)) {
				this.release(minecraft.options, binding);
			}
		}

		if (pad.pressed(PadButton.R3) && player.input instanceof CouchInput input) {
			input.toggleSneak();
		}

		if (pad.pressed(PadButton.RB)) {
			moveSelection(minecraft, player, 1);
		} else if (pad.pressed(PadButton.LB)) {
			moveSelection(minecraft, player, -1);
		}

		if (pad.pressed(PadButton.START)) {
			minecraft.pauseGame(false);
		} else {
			look(player, pad, controls, seconds);
		}
	}

	private void press(final Options options, final Binding binding) {
		KeyMapping mapping = binding.mapping.apply(options);
		KeyMappingAccessor access = (KeyMappingAccessor)mapping;
		mapping.setDown(true);
		access.couchcraft$setClickCount(access.couchcraft$clickCount() + 1);
		this.holding.add(binding);
	}

	private void release(final Options options, final Binding binding) {
		if (this.holding.remove(binding)) {
			binding.mapping.apply(options).setDown(false);
		}
	}

	void releaseAll(final Options options) {
		Set.copyOf(this.holding).forEach(binding -> this.release(options, binding));
	}

	/** To the next hotbar slot, or the next entry of the spectator menu. */
	private static void moveSelection(final Minecraft minecraft, final LocalPlayer player, final int step) {
		if (player.isSpectator()) {
			minecraft.gui.hud.getSpectatorGui().onMouseScrolled(-step);
		} else {
			Inventory inventory = player.getInventory();
			inventory.setSelectedSlot(Math.floorMod(inventory.getSelectedSlot() + step, Inventory.getSelectionSize()));
		}
	}

	private static void look(final LocalPlayer player, final Gamepad pad, final ControlSettings controls, final float seconds) {
		Stick stick = controls.swapSticks ? pad.leftStick() : pad.rightStick();
		float x = PadMath.curve(stick.x(), controls.stickDeadzone);
		float y = PadMath.curve(stick.y(), controls.stickDeadzone);
		if (x == 0.0F && y == 0.0F) {
			return;
		}

		float time = seconds * (player.isScoping() ? SPYGLASS_LOOK_SPEED : 1.0F);
		double yaw = x * controls.lookSpeedYaw * time;
		double pitch = y * controls.lookSpeedPitch * time * (controls.invertLookY ? -1.0F : 1.0F);
		player.turn(yaw / DEGREES_PER_MOUSE_UNIT, pitch / DEGREES_PER_MOUSE_UNIT);
	}
}
