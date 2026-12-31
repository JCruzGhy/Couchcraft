package dev.couchcraft.input;

import com.mojang.blaze3d.platform.InputConstants;
import dev.couchcraft.compat.Compat;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.gui.CraftScreen;
import dev.couchcraft.gui.ModKeysScreen;
import dev.couchcraft.gui.PadChatScreen;
import dev.couchcraft.mixin.access.KeyMappingAccessor;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.Nullable;

/** A controller while its player is in the world: key bindings, the hotbar and analog look. {@link CouchInput} does the walking. */
final class WorldControls {
	/** Entity.turn works in mouse units of 0.15 degrees. */
	private static final double DEGREES_PER_MOUSE_UNIT = 0.15;
	private static final float SPYGLASS_LOOK_SPEED = 0.2F;
	/** Two ticks: mods look at their keys once in each. */
	private static final long TAP_MILLIS = 100L;

	/** The actions that are a key of Minecraft's, held down for as long as the button. */
	static final Map<PadAction, Function<Options, KeyMapping>> KEYS = Map.of(
		PadAction.JUMP, options -> options.keyJump,
		PadAction.SPRINT, options -> options.keySprint,
		PadAction.ATTACK, options -> options.keyAttack,
		PadAction.USE, options -> options.keyUse,
		PadAction.PICK, options -> options.keyPickItem,
		PadAction.DROP, options -> options.keyDrop,
		PadAction.SWAP_HANDS, options -> options.keySwapOffhand,
		PadAction.INVENTORY, options -> options.keyInventory,
		PadAction.PERSPECTIVE, options -> options.keyTogglePerspective,
		PadAction.PLAYER_LIST, options -> options.keyPlayerList
	);

	/** Which of those this controller is holding down, and the keys that are down with each, so releases always match presses. */
	private final Map<PadAction, List<KeyMapping>> holding = new EnumMap<>(PadAction.class);
	/** The same for the keys of the stick, and the one of sneaking. */
	private final Set<KeyMapping> walking = new HashSet<>();
	private final ListButton listButton = new ListButton();
	/** A key of another mod, which is down for a moment. */
	private @Nullable KeyMapping tapped;
	private long tappedAt;
	/** The last one of those, until the mod takes it. */
	private @Nullable KeyMapping untaken;

	void frame(final Minecraft minecraft, final Gamepad pad, final ControlSettings controls, final LocalPlayer player, final float seconds) {
		for (PadAction action : KEYS.keySet()) {
			if (action == PadAction.PLAYER_LIST) {
				continue;
			}

			if (pad.pressed(controls.button(action))) {
				this.press(minecraft, action);
			} else if (!pad.held(controls.button(action))) {
				this.release(action);
			}
		}

		if (pad.pressed(controls.button(PadAction.SNEAK)) && player.input instanceof CouchInput input) {
			input.toggleSneak();
		}

		if (player.input instanceof CouchInput input) {
			this.holdWalkingKeys(minecraft.options, input.fromPad(pad, controls));
		}

		if (this.tapped != null && Util.getMillis() - this.tappedAt >= TAP_MILLIS) {
			this.releaseTapped();
		}

		int step = pad.pressed(controls.button(PadAction.NEXT_ITEM)) ? 1 : pad.pressed(controls.button(PadAction.PREVIOUS_ITEM)) ? -1 : 0;
		if (step != 0) {
			moveSelection(minecraft, player, step);
		}

		if (pad.pressed(PadButton.START)) {
			minecraft.pauseGame(false);
		} else if (pad.pressed(controls.button(PadAction.CRAFT)) && !player.isSpectator()) {
			CraftScreen.open(minecraft, player.inventoryMenu);
		} else if (pad.pressed(controls.button(PadAction.CHAT))) {
			minecraft.gui.hud.getChat().openScreen(ChatComponent.ChatMethod.MESSAGE, PadChatScreen::new);
		} else {
			look(player, pad, controls, seconds);
			this.updateListButton(minecraft, pad, controls);
		}
	}

	private void updateListButton(final Minecraft minecraft, final Gamepad pad, final ControlSettings controls) {
		PadButton button = controls.button(PadAction.PLAYER_LIST);
		switch (this.listButton.update(pad.pressed(button), pad.held(button), () -> ModKeys.exist(minecraft.options.keyMappings), Util.getMillis())) {
			case SHOW_LIST -> this.press(minecraft, PadAction.PLAYER_LIST);
			case HIDE_LIST -> this.release(PadAction.PLAYER_LIST);
			case OPEN_KEYS -> ModKeysScreen.open(minecraft);
			case NOTHING -> {
			}
		}
	}

	/** Presses a key of another mod for a moment. */
	void tap(final KeyMapping key) {
		this.releaseTapped();
		press(key);
		this.tapped = key;
		this.tappedAt = Util.getMillis();
		this.untaken = key;
	}

	/** Whether {@code key} was the last one of those. Only once for each time, for the mods that don't look at their own key. */
	boolean take(final KeyMapping key) {
		if (this.untaken != key) {
			return false;
		}

		this.untaken = null;
		return true;
	}

	private void releaseTapped() {
		if (this.tapped != null) {
			this.tapped.setDown(false);
			this.tapped = null;
		}
	}

	private static void press(final KeyMapping key) {
		KeyMappingAccessor access = (KeyMappingAccessor)key;
		key.setDown(true);
		access.couchcraft$setClickCount(access.couchcraft$clickCount() + 1);
	}

	private void press(final Minecraft minecraft, final PadAction action) {
		List<KeyMapping> keys = Compat.keyInsteadOf(action, minecraft.player)
			.map(List::of)
			.orElseGet(() -> sharing(minecraft.options, KEYS.get(action).apply(minecraft.options)).toList());
		keys.forEach(WorldControls::press);
		this.holding.put(action, keys);
	}

	private void release(final PadAction action) {
		List<KeyMapping> keys = this.holding.remove(action);
		if (keys != null) {
			keys.forEach(key -> key.setDown(false));
		}
	}

	/** On a keyboard, those that mods have on the same key go down with it: descending with the one of sprinting, or carrying with the one of sneaking. */
	private static Stream<KeyMapping> sharing(final Options options, final KeyMapping key) {
		return key.isUnbound() ? Stream.of(key) : Stream.of(options.keyMappings).filter(key::same);
	}

	/** {@link CouchInput} does the walking, but whoever steers a ship or a train of a mod is asked for their keys. */
	private void holdWalkingKeys(final Options options, final Input stick) {
		this.hold(options, options.keyUp, stick.forward());
		this.hold(options, options.keyDown, stick.backward());
		this.hold(options, options.keyLeft, stick.left());
		this.hold(options, options.keyRight, stick.right());
		this.hold(options, options.keyShift, stick.shift());
	}

	private void hold(final Options options, final KeyMapping key, final boolean down) {
		// CouchInput already sneaks, and keeps it apart from Minecraft's own key.
		Stream<KeyMapping> keys = sharing(options, key).filter(shared -> shared != options.keyShift);
		if (down && this.walking.add(key)) {
			keys.forEach(WorldControls::press);
		} else if (down && key != options.keyShift) {
			// Minecraft lets go of every key when its window is left, and a mod that steers with them, in every tick.
			key.setDown(true);
		} else if (!down && this.walking.remove(key)) {
			keys.forEach(shared -> shared.setDown(false));
		}
	}

	/** Whether this controller is doing what the key {@code value} of a keyboard would. */
	boolean isHolding(final int value) {
		Stream<KeyMapping> held = Stream.concat(this.walking.stream(), this.holding.values().stream().flatMap(List::stream));
		return held.map(key -> ((KeyMappingAccessor)key).couchcraft$key()).anyMatch(key -> key.getType() == InputConstants.Type.KEYBOARD && key.getValue() == value);
	}

	/** A mod that steers something with them lets go of them, so that the player stays where they are. */
	boolean isSteering() {
		return this.walking.stream().anyMatch(key -> key != Minecraft.getInstance().options.keyShift && !((KeyMappingAccessor)key).couchcraft$isDownRaw());
	}

	void releaseAll(final Options options) {
		Set.copyOf(this.holding.keySet()).forEach(this::release);
		this.holdWalkingKeys(options, Input.EMPTY);
		this.releaseTapped();
		this.listButton.stop();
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

	private static Stick lookStick(final Gamepad pad, final ControlSettings controls) {
		return controls.swapSticks ? pad.leftStick() : pad.rightStick();
	}

	private static void look(final LocalPlayer player, final Gamepad pad, final ControlSettings controls, final float seconds) {
		Stick stick = lookStick(pad, controls);
		float x = PadMath.curve(stick.x(), controls.stickDeadzone);
		float y = PadMath.curve(stick.y(), controls.stickDeadzone);
		if (x == 0.0F && y == 0.0F) {
			return;
		}

		float speed = (player.isScoping() ? SPYGLASS_LOOK_SPEED : 1.0F) * (controls.aimAssist ? AimAssist.lookSpeed(player) : 1.0F);
		float time = seconds * speed;
		double yaw = x * controls.lookSpeedYaw * time;
		double pitch = y * controls.lookSpeedPitch * time * (controls.invertLookY ? -1.0F : 1.0F);
		player.turn(yaw / DEGREES_PER_MOUSE_UNIT, pitch / DEGREES_PER_MOUSE_UNIT);
	}
}
