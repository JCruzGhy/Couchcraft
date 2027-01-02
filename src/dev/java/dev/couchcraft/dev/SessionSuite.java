package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.TwoPlayerLayout;
import dev.couchcraft.dev.mixin.MouseButtonAccessor;
import dev.couchcraft.gui.LostControllerScreen;
import dev.couchcraft.gui.NameEntryScreen;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profiles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import org.lwjgl.sdl.SDLGamepad;

/** Joining, playing and leaving with controllers, in every layout. {@link ReturnSuite} is about coming back another day. */
final class SessionSuite extends Suite {
	private static final int LEFT_X = SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX;
	private static final int LEFT_Y = SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY;
	private static final int RIGHT_X = SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX;

	private final VirtualPad pad = new VirtualPad("Virtual Pad A");
	private final VirtualPad spare = new VirtualPad("Virtual Pad B");
	private final Walk walk = new Walk(1);
	private int slotBefore;
	private PlayerContext leaving;

	@Override
	void write() {
		this.joining();
		this.playingOnAController();
		this.sneaking();
		this.fourPlayers();
		this.recoveringAController();
		this.threePlayers();
	}

	private void joining() {
		this.at(1_000L, "attach a pad", () -> {
			Players.skipGuides();
			this.pad.attach();
		});
		this.tap(4_000L, this.pad, PadButton.START, "it presses START");
		this.capture(1_000L, "00-profile-picker");
		this.tap(500L, this.pad, PadButton.A, "it presses A (play as the suggested profile)");
		this.capture(7_000L, "01-2p-stacked");
	}

	private void playingOnAController() {
		this.at(200L, "lift P2 into open air", () -> Players.lift(1));
		this.at(300L, "remember where P2 is", this.walk::start);
		this.push(0L, this.pad, LEFT_Y, -1.0F, 1_500L, "P2 walks (left stick)");
		this.at(100L, "check they moved", () -> this.walk.checkMoved("pad-walks"));
		this.push(300L, this.pad, RIGHT_X, 0.8F, 1_000L, "P2 looks right (right stick)");
		this.at(100L, "check they turned", () ->
			check("pad-looks", this.walk.degrees() >= 10.0F, String.format("P2 turned %.1f degrees", this.walk.degrees())));

		this.at(300L, "remember the hotbar slot", () -> this.slotBefore = Players.hotbarSlot(1));
		this.tap(100L, this.pad, PadButton.RB, "P2 presses RB");
		this.at(100L, "check the hotbar", () -> check(
			"pad-hotbar", Players.hotbarSlot(1) == (this.slotBefore + 1) % 9, "P2 hotbar slot " + this.slotBefore + " -> " + Players.hotbarSlot(1) + " (expected +1)"
		));

		this.tap(700L, this.pad, PadButton.Y, "P2 presses Y (inventory)");
		this.push(700L, this.pad, LEFT_X, -0.7F, 400L, "P2 moves the cursor left");
		this.push(0L, this.pad, LEFT_Y, 0.5F, 400L, "and down");
		this.capture(600L, "02-guest-inventory");
		this.tap(500L, this.pad, PadButton.B, "P2 presses B (close)");
		this.at(100L, "check it closed", () -> Players.checkNoScreen("pad-closes-menu", 1));
	}

	private void sneaking() {
		this.at(700L, "side by side", () -> Players.layOut(TwoPlayerLayout.SIDE_BY_SIDE));
		this.tap(100L, this.pad, PadButton.R3, "P2 clicks R3 (sneak)");
		this.at(300L, "check P2 sneaks", () -> checkSneaking("sneak", true));
		this.tap(100L, this.pad, PadButton.Y, "P2 opens the inventory");
		this.tap(300L, this.pad, PadButton.B, "and closes it");
		this.at(300L, "check P2 still sneaks", () -> checkSneaking("sneak-after-menu", true));
		this.tap(100L, this.pad, PadButton.R3, "P2 clicks R3 again");
		this.at(300L, "check P2 stands", () -> checkSneaking("sneak-off", false));
		this.capture(400L, "03-2p-side");
	}

	private void fourPlayers() {
		this.at(1_000L, "stacked again, P3 joins without a pad", () -> {
			Players.layOut(TwoPlayerLayout.STACKED);
			Players.addGuest();
		});
		this.at(100L, "P4 joins without a pad", Players::addGuest);
		this.capture(10_900L, "04-4p-quad");
		this.at(100L, "P3 opens the rename keyboard", () ->
			Players.openScreen(2, NameEntryScreen.rename(null, Players.get(2).profile(), () -> {})));
		this.capture(300L, "04b-rename-keyboard");
		this.at(100L, "P3 closes it", () -> Players.openScreen(2, null));
	}

	private void recoveringAController() {
		this.at(200L, "a spare controller", this.spare::connect);
		this.tap(200L, this.pad, PadButton.Y, "P2 opens the inventory before losing the controller");
		this.at(500L, "P2 holds X", () -> this.pad.button(PadButton.X, true));
		this.at(300L, "P2 changes to the spare one while holding it", () -> {
			check("shift-drag-start", dragging(), "P2 holds shift-click");
			PadOwners.assign(Players.get(1), null);
			check("guest-keeps-a-controller", this.pad.isOf(Players.get(1)), "P2 can't be left with nothing to play with");
			PadOwners.assign(Players.get(1), this.spare.gamepad());
		});
		this.at(300L, "the mouse button is released without a physical release", () -> {
			check("shift-drag-ended", !dragging(), "P2 no longer holds shift-click");
			this.pad.button(PadButton.X, false);
		});
		this.at(200L, "P2 gets theirs back", () -> PadOwners.assign(Players.get(1), this.pad.gamepad()));
		// Virtual pads all look the same, so P2 would get it as soon as they lost theirs.
		this.at(100L, "the spare one goes", this.spare::disconnect);
		this.at(500L, "P2 holds A", () -> this.pad.button(PadButton.A, true));
		this.at(300L, "P2's controller disconnects", () -> {
			check("drag-start", dragging(), "P2 holds a mouse button");
			this.pad.detach();
		});
		this.at(1_400L, "check what happens, with four players in", () -> {
			check("lost-pad", Players.get(1).pad == null, "P2 has no pad");
			check("drag-ended", !dragging(), "P2 no longer holds a mouse button");
			checkWaiting("lost-pad-pauses", true);
		});
		this.capture(100L, "04c-waiting-for-p2");
		this.at(100L, "it connects again", () -> {
			this.pad.attach();
		});
		this.at(1_000L, "check it is P2's again, without pressing anything", () -> check(
			"recovered-pad", Players.get(1).pad != null && Couch.contexts().size() == 4, "P2 has a pad, " + Couch.contexts().size() + " players (expected 4)"
		));
		this.at(0L, "check the game goes on", () -> checkWaiting("recovered-pad-resumes", false));
		this.tap(300L, this.pad, PadButton.B, "P2 closes the inventory");
		this.at(500L, "replace the controller with START already pressed", () -> {
			this.pad.detach();
			this.pad.attach();
			this.pad.button(PadButton.START, true);
		});
		this.at(1_500L, "the replacement gets P2 in a single poll", () -> {
			this.pad.button(PadButton.START, false);
			check("same-poll-reconnect", Players.get(1).pad != null && Players.get(1).pad.isConnected(), "P2 has the replacement");
		});
	}

	/** P1 and P3 have nothing else open. */
	private static void checkWaiting(final String name, final boolean expected) {
		boolean paused = Minecraft.getInstance().isPaused();
		boolean told = Players.get(0).gui.screen() instanceof LostControllerScreen && Players.get(2).gui.screen() instanceof LostControllerScreen;
		check(name, paused == expected && told == expected, "paused = " + paused + ", P1 and P3 are told = " + told + " (expected " + expected + ")");
	}

	private static boolean dragging() {
		return ((MouseButtonAccessor)Players.get(1).mouseHandler).couchcraft$activeButton() != null;
	}

	private void threePlayers() {
		this.at(100L, "remember who P2 is", () -> this.leaving = Players.get(1));
		this.at(1_600L, "P2 holds BACK+START (leave)", () -> {
			this.pad.button(PadButton.BACK, true);
			this.pad.button(PadButton.START, true);
		});
		this.at(2_000L, "check P2 left", () -> {
			this.pad.button(PadButton.BACK, false);
			this.pad.button(PadButton.START, false);
			Players.checkCount("leave-combo", 3);
			var pad = Gamepads.firstUnclaimed();
			PadOwners.assign(this.leaving, pad);
			check("stale-pad-choice", pad != null && pad.owner() == null, "A menu left open cannot give a pad to a former player");
		});
		this.at(500L, "rename P2's profile", () -> {
			var profile = this.leaving.profile();
			String name = Profiles.get().suggestName();
			Component issue = Profiles.get().rename(profile, name);
			check("rename-after-leave", issue == null, issue == null ? "P2 is now " + name : issue.getString());
		});
		this.capture(2_500L, "05-3p");
		this.at(1_000L, "the host pauses", () -> Minecraft.getInstance().pauseGame(false));
		this.capture(2_000L, "06-host-paused");
		this.at(1_000L, "the host resumes", () -> Players.openScreen(0, null));
		this.at(1_000L, "P3 dies", () -> Harness.command("kill " + Players.name(2)));
		this.capture(3_000L, "07-guest-dead");
		this.at(1_000L, "P3 respawns", () -> Players.as(2, minecraft -> minecraft.player.respawn()));
		this.at(1_000L, "P4 goes to the Nether", () -> Harness.command("execute in minecraft:the_nether run tp " + Players.name(3) + " 0 100 0"));
		this.at(1_000L, "global chunk rebuild (like F3+A)", () -> Minecraft.getInstance().levelExtractor.allChanged());
		this.at(7_000L, "F2 screenshot", () -> Screenshot.grab(Minecraft.getInstance(), false));
		this.capture(1_000L, "08-guest-nether");
		this.at(1_000L, "window resized to 1280x720", () -> Minecraft.getInstance().getWindow().setWindowed(1280, 720));
		this.capture(4_000L, "09-resized");
	}

	// ---------------------------------------------------------------- helpers

	private static void checkSneaking(final String name, final boolean expected) {
		boolean sneaking = Players.get(1).player().input.keyPresses.shift();
		check(name, sneaking == expected, "P2 sneaking = " + sneaking + " (expected " + expected + ")");
	}
}
