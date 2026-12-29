package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.context.Couch;
import dev.couchcraft.dev.RealInput.Key;
import dev.couchcraft.input.PadButton;
import java.util.List;
import java.util.Locale;
import net.minecraft.world.entity.player.Input;

/**
 * P1 on the real keyboard and mouse while the others are on controllers. Only on Windows, and with nobody touching the computer: see
 * {@link RealInput}.
 */
final class KeyboardSuite extends Suite {
	private static final long FOCUS_TIMEOUT_MILLIS = 10_000L;

	private final VirtualPad pad = new VirtualPad("Virtual Pad A");
	private final VirtualPad host = new VirtualPad("Virtual Pad B");

	@Override
	boolean usesArena() {
		return false;
	}

	@Override
	void write() {
		if (!RealInput.isAvailable()) {
			this.at(0L, "nothing to test", () -> check("keyboard-ready", false, "only on Windows"));
			return;
		}

		this.join(this.pad);
		this.at(300L, "someone clicks on the game", () -> {
			RealInput.clickOnGame();
			Harness.holdUntil("the game has the focus", FOCUS_TIMEOUT_MILLIS, RealInput::gameHasFocus);
		});
		this.at(300L, "everyone into open air", () -> Players.forEach(Players::lift));
		this.holdingAKey(2);
		this.at(500L, "P3 joins without a pad", Players::addGuest);
		this.at(100L, "P4 joins without a pad", Players::addGuest);
		this.at(1_000L, "wait for four players", () -> Harness.holdUntil("4 players in the world", 90_000L, () -> Players.areIn(4)));
		this.holdingAKey(4);
		this.sharingTheCursor();
	}

	/** On Windows and Linux the game reads the keyboard again when a menu closes. It is P1's, also when the menu isn't. */
	private void holdingAKey(final int players) {
		for (Key key : List.of(Key.W, Key.SPACE, Key.LEFT_SHIFT)) {
			String name = key.name().toLowerCase(Locale.ROOT) + "-" + players + "p";
			this.at(300L, "P1 holds " + key, () -> RealInput.press(key));
			this.tap(300L, this.pad, PadButton.Y, "P2 opens the inventory");
			this.tap(500L, this.pad, PadButton.B, "and closes it");
			this.at(300L, "check only P1 does it", () -> checkOnlyPrimary(name, key));
			this.at(100L, "P1 opens their inventory", () -> RealInput.press(Key.E));
			this.at(100L, "(released)", () -> RealInput.release(Key.E));
			this.at(300L, "check P1 stopped", () -> check(name + "-in-menu", Players.get(0).gui.screen() != null, "P1 screen " + Players.get(0).gui.screen()));
			this.at(100L, "P1 closes it", () -> RealInput.press(Key.E));
			this.at(100L, "(released)", () -> RealInput.release(Key.E));
			this.at(300L, "check P1 goes on", () -> checkOnlyPrimary(name + "-after-menu", key));
			this.at(100L, "P1 lets go", () -> RealInput.release(key));
			this.at(300L, "check P1 stopped", () -> check(name + "-released", !does(0, key), "P1 " + input(0)));
		}
	}

	private static void checkOnlyPrimary(final String name, final Key key) {
		boolean guests = Couch.contexts().stream().anyMatch(player -> !player.primary && does(player.slot, key));
		check(name, does(0, key) && !guests, "P1 " + input(0) + ", P2 " + input(1));
	}

	private static boolean does(final int slot, final Key key) {
		return switch (key) {
			case W -> input(slot).forward();
			case SPACE -> input(slot).jump();
			case LEFT_SHIFT -> input(slot).shift();
			case E -> throw new IllegalArgumentException("Nobody holds that one");
		};
	}

	private static Input input(final int slot) {
		return Players.get(slot).player().input.keyPresses;
	}

	private void sharingTheCursor() {
		this.at(300L, "a pad for P1", this.host::attach);
		this.tap(1_000L, this.host, PadButton.BACK, "it presses BACK (P1 plays with it)");
		this.tap(500L, this.host, PadButton.START, "P1 pauses");
		this.at(500L, "check the mouse pointer is hidden", () -> checkPointer("pointer-hides", false));
		this.at(100L, "someone nudges the table", () -> RealInput.moveMouse(2, 0));
		this.at(300L, "check it is still hidden", () -> checkPointer("pointer-ignores-a-nudge", false));
		this.at(100L, "P1 takes the mouse", () -> RealInput.moveMouse(40, 20));
		this.at(100L, "and moves it", () -> RealInput.moveMouse(40, 20));
		this.at(300L, "check the pointer is back", () -> checkPointer("pointer-comes-back", true));
		this.capture(100L, "k01-p1-on-the-mouse");
		this.tap(300L, this.host, PadButton.DPAD_DOWN, "P1 goes back to the controller");
		this.at(300L, "check it is hidden again", () -> checkPointer("pointer-hides-again", false));
		this.capture(100L, "k02-p1-on-the-controller");
		this.tap(300L, this.host, PadButton.B, "P1 closes the menu");
		this.at(300L, "check P1 is in the world", () -> Players.checkNoScreen("p1-back-in-the-world", 0));
	}

	/** Either Windows shows its pointer or the game draws the controller's. */
	private static void checkPointer(final String name, final boolean expected) {
		boolean pointer = RealInput.isMousePointerVisible();
		boolean cursor = Players.get(0).controller.menu().isCursorVisible();
		check(name, pointer == expected && cursor != expected, "pointer of Windows = " + pointer + ", cursor of the controller = " + cursor);
	}
}
