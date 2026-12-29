package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.context.Couch;
import dev.couchcraft.gui.ControlsScreen;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.PadAction;
import dev.couchcraft.input.PadBrand;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profiles;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** What P2 can do with a controller and nothing else. */
final class ControllersSuite extends Suite {
	/** More than fit in half a window, so the list has to scroll. */
	private static final int PROFILES = 8;

	private final VirtualPad pad = new VirtualPad("Virtual Pad A");
	private String lastProfile = "";

	@Override
	boolean usesArena() {
		return false;
	}

	@Override
	void write() {
		this.choosingAProfile();
		this.ownControls();
	}

	private void choosingAProfile() {
		this.at(500L, "make more profiles than fit", () -> {
			while (Profiles.get().all().size() < PROFILES) {
				Profiles.get().create(Profiles.get().suggestName());
			}

			this.lastProfile = Profiles.get().all().getLast().name();
		});
		this.at(100L, "attach a pad", () -> {
			this.pad.attach();
			Harness.holdUntil("pad connected", 30_000L, () -> !Gamepads.connected().isEmpty());
		});
		this.tap(300L, this.pad, PadButton.START, "it presses START");
		this.at(100L, "wait for the profiles", () ->
			Harness.holdUntil("P2's profile picker", 30_000L, () -> Couch.isSplit() && Players.get(1).gui.screen() != null));
		this.at(500L, "check where the cursor starts", () -> checkCursor("cursor-on-suggested", Component.translatable("couchcraft.profiles.play", "").getString()));
		// The suggested profile is above the list with all of them.
		int profiles = Math.max(PROFILES, Profiles.get().all().size());
		for (int row = 1; row <= profiles; row++) {
			this.tap(50L, this.pad, PadButton.DPAD_DOWN, "D-pad down to profile " + row);
		}

		this.at(100L, "check it's on the last profile", () -> checkCursor("dpad-scrolls-the-list", this.lastProfile));
		this.capture(100L, "c01-dpad-on-the-last-profile");
		this.tap(200L, this.pad, PadButton.DPAD_RIGHT, "D-pad right");
		this.at(100L, "check it's on Rename", () ->
			checkCursor("dpad-goes-sideways", Component.translatable("couchcraft.profiles.rename").getString()));
		this.tap(100L, this.pad, PadButton.DPAD_LEFT, "D-pad left");
		this.tap(100L, this.pad, PadButton.A, "P2 presses A");
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 in the world", 60_000L, () -> Players.areIn(2)));
		this.at(100L, "check who they play as", () ->
			check("dpad-chooses-profile", Players.name(1).equals(this.lastProfile), "P2 plays as " + Players.name(1) + " (expected " + this.lastProfile + ")"));
	}

	private void ownControls() {
		this.at(300L, "P2 opens their controls", () -> Players.openScreen(1, new ControlsScreen(null, Players.get(1).profile)));
		this.at(300L, "with the ones of the game", () -> Players.click(1, Component.translatable("couchcraft.controls.same_as_p1")));
		this.at(300L, "P2 turns the rumble off", () -> Players.click(1, CommonComponents.optionNameValue(
			Component.translatable("couchcraft.controls.rumble"), CommonComponents.OPTION_ON
		)));
		this.at(300L, "P2 chooses another button to jump", () -> Players.click(1, CommonComponents.optionNameValue(
			PadAction.JUMP.label(), Component.literal(PadButton.A.symbol(PadBrand.XBOX))
		)));
		this.capture(200L, "c02-choosing-a-button");
		this.tap(300L, this.pad, PadButton.DPAD_LEFT, "D-pad left");
		this.at(300L, "P2 closes them", () -> Players.openScreen(1, null));
		this.at(100L, "check only P2 changed", () -> check(
			"own-controls", !Players.get(1).controls().rumble && Players.get(0).controls().rumble, "P2 doesn't rumble and P1 does"
		));
		this.at(300L, "P2 holds D-pad left", () -> this.pad.button(PadButton.DPAD_LEFT, true));
		this.at(300L, "check P2 jumps with it", () -> {
			this.pad.button(PadButton.DPAD_LEFT, false);
			check("own-jump-button", Players.get(1).player().input.keyPresses.jump(), "P2 jumps with D-pad left");
		});
	}

	// ---------------------------------------------------------------- helpers

	private static void checkCursor(final String name, final String expected) {
		String text = Players.textUnderCursor(1);
		check(name, text.startsWith(expected), "P2's cursor is on '" + text + "' (expected '" + expected + "')");
	}
}
