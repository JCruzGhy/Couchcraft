package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.KeyWheel;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.mixin.access.KeyMappingAccessor;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLGamepad;

/** P2 presses keys of other mods from the wheel, one by one. */
final class KeysOnTheWheel extends Steps {
	private static final long FIND_TIMEOUT_MILLIS = 10_000L;

	private final VirtualPad pad;
	private final Supplier<List<KeyMapping>> keys;
	private boolean turning;
	private @Nullable KeyMapping chosen;
	private @Nullable Screen opened;

	/** @param keys asked for once P1 is in the world */
	KeysOnTheWheel(final VirtualPad pad, final Supplier<List<KeyMapping>> keys) {
		this.pad = pad;
		this.keys = keys;
	}

	@Override
	void write() {
		this.keys.get().forEach(this::press);
	}

	private void press(final KeyMapping key) {
		String name = key.getCategory().label().getString() + ": " + Component.translatable(key.getName()).getString();
		this.at(100L, "P2 holds BACK", () -> this.pad.button(PadButton.BACK, true));
		this.at(100L, "P2 looks for '" + name + "'", () -> Harness.holdUntil(name, FIND_TIMEOUT_MILLIS, () -> this.isOnThisPage(key)));
		this.at(50L, "P2 points at it", () -> this.pointAt(key));
		this.at(100L, "remember what P2 chose", () -> {
			this.chosen = wheel().chosen();
			if (wheel().page().keys().getFirst() == key) {
				Capture.request("wheel-" + wheel().pageNumber());
			}
		});
		this.at(50L, "P2 lets go of BACK", () -> this.pad.button(PadButton.BACK, false));
		this.at(50L, "and of the stick", () -> this.tilt(0.0, 0.0));
		this.at(300L, "check only P2 pressed it", () -> {
			this.opened = Players.get(1).gui.screen();
			boolean onlyP2 = Players.get(0).gui.screen() == null && clicks(0, key) == 0;
			check("key-" + key.getName(), this.chosen == key && onlyP2, "P2 pressed '" + name + "' and got " + this.opened);
			if (this.opened != null) {
				Capture.request("key-" + key.getName().replaceAll("\\W+", "-"));
			}
		});
		this.at(100L, "close what it opened", () -> Players.openScreen(1, null));
	}

	/** What the last key opened, if it did. */
	@Nullable Screen opened() {
		return this.opened;
	}

	private static KeyWheel wheel() {
		return Players.get(1).controller.wheel();
	}

	/** Pressing RB now and then until it is. */
	private boolean isOnThisPage(final KeyMapping key) {
		boolean found = wheel().isOpen() && wheel().page().keys().contains(key);
		this.turning = !found && !this.turning;
		this.pad.button(PadButton.RB, this.turning);
		return found;
	}

	private void pointAt(final KeyMapping key) {
		List<KeyMapping> around = wheel().page().keys();
		double angle = 2.0 * Math.PI * around.indexOf(key) / around.size();
		this.tilt(Math.sin(angle), -Math.cos(angle));
	}

	private void tilt(final double right, final double down) {
		this.pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX, (float)right);
		this.pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY, (float)down);
	}

	/** How many times they have pressed it since the mod last looked. */
	static int clicks(final int slot, final KeyMapping key) {
		int[] clicks = new int[1];
		Players.as(slot, minecraft -> clicks[0] = ((KeyMappingAccessor)key).couchcraft$clickCount());
		return clicks[0];
	}
}
