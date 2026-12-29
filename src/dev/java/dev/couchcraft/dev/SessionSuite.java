package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.blaze3d.platform.Window;
import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.context.TwoPlayerLayout;
import dev.couchcraft.dev.mixin.MouseButtonAccessor;
import dev.couchcraft.gui.CouchScreen;
import dev.couchcraft.gui.LostControllerScreen;
import dev.couchcraft.gui.NameEntryScreen;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profiles;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.lwjgl.sdl.SDLGamepad;
import org.slf4j.Logger;

/** A whole session: joining, playing and leaving with controllers, every layout, and coming back to the same saves. */
final class SessionSuite extends Suite {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int LEFT_X = SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX;
	private static final int LEFT_Y = SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY;
	private static final int RIGHT_X = SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX;

	private final VirtualPad pad = new VirtualPad("Virtual Pad A");
	private double markX;
	private double markZ;
	private float markYaw;
	private int slotBefore;
	private String savedName = "";
	private String newName = "";
	private int savedSlot = -1;
	private UUID savedId = new UUID(0L, 0L);

	@Override
	boolean usesArena() {
		return false;
	}

	@Override
	void write() {
		this.joining();
		this.playingOnAController();
		this.sneaking();
		this.fourPlayers();
		this.recoveringAController();
		this.threePlayers();
		this.quitting();
	}

	private void joining() {
		this.at(1_000L, "attach a pad", this.pad::attach);
		this.tap(4_000L, this.pad, PadButton.START, "it presses START");
		this.capture(1_000L, "00-profile-picker");
		this.tap(500L, this.pad, PadButton.A, "it presses A (play as the suggested profile)");
		this.capture(7_000L, "01-2p-stacked");
	}

	private void playingOnAController() {
		this.at(200L, "lift P2 into open air", () -> this.lift(1));
		this.at(300L, "remember where P2 is", () -> this.mark(1));
		this.push(0L, this.pad, LEFT_Y, -1.0F, 1_500L, "P2 walks (left stick)");
		this.at(100L, "check they moved", () -> this.checkMoved("pad-walks", 1));
		this.push(300L, this.pad, RIGHT_X, 0.8F, 1_000L, "P2 looks right (right stick)");
		this.at(100L, "check they turned", () -> Players.as(1, minecraft -> {
			float turned = Math.abs(minecraft.player.getYRot() - this.markYaw);
			check("pad-looks", turned >= 10.0F, String.format("P2 turned %.1f degrees", turned));
		}));

		this.at(300L, "remember the hotbar slot", () -> this.slotBefore = hotbarSlot(1));
		this.tap(100L, this.pad, PadButton.RB, "P2 presses RB");
		this.at(100L, "check the hotbar", () -> check(
			"pad-hotbar", hotbarSlot(1) == (this.slotBefore + 1) % 9, "P2 hotbar slot " + this.slotBefore + " -> " + hotbarSlot(1) + " (expected +1)"
		));

		this.tap(700L, this.pad, PadButton.Y, "P2 presses Y (inventory)");
		this.push(700L, this.pad, LEFT_X, -0.7F, 400L, "P2 moves the cursor left");
		this.push(0L, this.pad, LEFT_Y, 0.5F, 400L, "and down");
		this.capture(600L, "02-guest-inventory");
		this.tap(500L, this.pad, PadButton.B, "P2 presses B (close)");
		this.at(100L, "check it closed", () -> checkNoScreen("pad-closes-menu", 1));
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
		this.tap(200L, this.pad, PadButton.Y, "P2 opens the inventory before losing the controller");
		this.at(500L, "P2 holds X", () -> this.pad.button(PadButton.X, true));
		this.at(300L, "unassign the held controller", () -> {
			check("shift-drag-start", dragging(), "P2 holds shift-click");
			PadOwners.assign(Players.get(1), null);
		});
		this.at(300L, "the mouse button is released without a physical release", () -> {
			check("shift-drag-ended", !dragging(), "P2 no longer holds shift-click");
			this.pad.button(PadButton.X, false);
		});
		this.tap(200L, this.pad, PadButton.START, "P2 claims the same controller");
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
		this.at(100L, "remember P2's save", () -> {
			LocalPlayer player = Players.get(1).player();
			this.savedName = Players.name(1);
			this.savedSlot = hotbarSlot(1);
			this.savedId = player.getUUID();
			LOGGER.info("[Couchcraft/dev] P2 is {} with hotbar slot {}", this.savedName, this.savedSlot);
		});
		this.at(1_600L, "P2 holds BACK+START (leave)", () -> {
			this.pad.button(PadButton.BACK, true);
			this.pad.button(PadButton.START, true);
		});
		this.at(2_000L, "check P2 left", () -> {
			this.pad.button(PadButton.BACK, false);
			this.pad.button(PadButton.START, false);
			Players.checkCount("leave-combo", 3);
		});
		this.at(500L, "rename P2's profile", () -> {
			var profile = Profiles.get().all().stream().filter(p -> p.id().equals(this.savedId)).findFirst().orElseThrow();
			this.newName = Profiles.get().suggestName();
			Component issue = Profiles.get().rename(profile, this.newName);
			check("rename-after-leave", issue == null, issue == null ? "P2 is now " + this.newName : issue.getString());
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

	private void quitting() {
		this.at(1_000L, "the host saves and quits with guests in", () -> {
			// In P1's scope, like a click on their pause menu.
			Players.as(0, minecraft -> minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE));
			checkTitle(Minecraft.getInstance());
			ComingBack next = new ComingBack();
			next.first.attach();
			Harness.comeBack(new Continuing(next.first, this.pad), next);
		});
	}

	/** After the host quit: everyone's saves must be there. Then P1 plays on controllers too. */
	private final class ComingBack extends Suite {
		/** The one P1 opens the world with. */
		private final VirtualPad first = new VirtualPad("Virtual Pad D");
		private final VirtualPad second = new VirtualPad("Virtual Pad B");
		private final VirtualPad third = new VirtualPad("Virtual Pad C");
		private String profileName = "";

		@Override
		boolean usesArena() {
			return false;
		}

		@Override
		void write() {
			this.rejoining();
			this.hostOnAController();
			this.settings();
			this.profiles();
		}

		private void rejoining() {
			this.at(1_000L, "check P2 has come in without pressing anything else", () ->
				check("joins-when-the-world-opens", Couch.isSplit() && Players.get(1).isChoosing(), Couch.contexts().size() + " players"));
			this.capture(1_100L, "09b-picker-suggests-p2");
			this.tap(500L, SessionSuite.this.pad, PadButton.A, "it presses A");
			this.capture(8_000L, "10-rejoined");
			this.at(100L, "check P2 has their save", () -> {
				String name = SessionSuite.this.newName;
				check("rejoin-name", Players.name(1).equals(name), "rejoined as " + Players.name(1) + " (expected " + name + ")");
				boolean sameId = Players.get(1).player().getUUID().equals(SessionSuite.this.savedId);
				int expected = SessionSuite.this.savedSlot;
				check("rejoin-save", sameId && hotbarSlot(1) == expected, "hotbar slot " + hotbarSlot(1) + " (expected " + expected + "), same save ID = " + sameId);
			});
		}

		private void hostOnAController() {
			this.at(900L, "a second pad attaches", this.second::attach);
			this.tap(1_000L, this.second, PadButton.BACK, "it presses BACK (P1 plays with it)");
			this.at(100L, "check P1 has it", () -> checkPrimaryHasNewestPad("p1-claims-pad"));
			this.at(300L, "lift P1 into open air", () -> SessionSuite.this.lift(0));
			this.walk(this.second, "p1-pad-walks");
			this.tap(500L, this.second, PadButton.Y, "P1 presses Y (inventory)");
			this.push(700L, this.second, LEFT_X, 0.8F, 400L, "P1 moves the real cursor");
			this.capture(600L, "11-p1-pad-menu");
			this.tap(500L, this.second, PadButton.B, "P1 presses B (close)");
			this.at(100L, "check it closed", () -> checkNoScreen("p1-pad-closes-menu", 0));

			this.at(700L, "a third pad attaches", this.third::attach);
			this.tap(1_000L, this.third, PadButton.BACK, "it presses BACK (P1 switches to it)");
			this.at(100L, "check P1 has it", () -> checkPrimaryHasNewestPad("p1-switches-pad"));
			this.capture(700L, "12-p1-switched");
			this.at(500L, "lift P1 into open air", () -> SessionSuite.this.lift(0));
			this.walk(this.third, "p1-new-pad-walks");
			this.at(3_000L, "remember where P1 is", () -> SessionSuite.this.mark(0));
			this.push(0L, this.second, LEFT_X, 1.0F, 1_000L, "the pad P1 left tries to move them");
			this.at(100L, "check it didn't", () -> {
				double moved = SessionSuite.this.moved(0);
				check("p1-old-pad-is-free", moved < 0.01, String.format("the old pad moved P1 %.2f blocks (expected 0)", moved));
			});
			this.goingOnWithoutAController();
		}

		private void goingOnWithoutAController() {
			// Virtual pads all look the same, so P1 would get a free one straight away.
			this.at(300L, "the free pads go", () -> {
				this.first.detach();
				this.second.detach();
			});
			this.at(800L, "P1's controller disconnects", this.third::detach);
			this.at(1_400L, "check the game waits for P1", () ->
				check("p1-lost-pad-pauses", Minecraft.getInstance().isPaused(), "paused = " + Minecraft.getInstance().isPaused()));
			// The button doesn't work straight away, for whoever was pressing something.
			this.at(1_800L, "P1 goes on with the keyboard", () -> Players.click(0, Component.translatable("couchcraft.lost.go_on")));
			this.at(300L, "check the game goes on", () -> {
				boolean paused = Minecraft.getInstance().isPaused();
				check("go-on-without-pad", !paused && Players.areIn(2), "paused = " + paused + ", nobody in a menu = " + Players.areIn(2));
			});
			this.at(100L, "it connects again", this.third::attach);
			this.at(1_400L, "check P1 has it", () -> checkPrimaryHasNewestPad("p1-recovers-pad"));
		}

		private void walk(final VirtualPad pad, final String check) {
			this.at(400L, "remember where P1 is", () -> SessionSuite.this.mark(0));
			this.push(0L, pad, LEFT_X, 1.0F, 1_000L, "P1 walks");
			this.at(100L, "check they moved", () -> SessionSuite.this.checkMoved(check, 0));
		}

		private void settings() {
			this.tap(900L, this.third, PadButton.START, "P1 pauses");
			this.press(this.third, 0, Component.translatable("couchcraft.menu.open"));
			this.press(this.third, 0, Component.translatable("couchcraft.settings.vibrate"), 1);
			this.at(100L, "check it was P2's controller", () -> check("identify", Players.get(1).pad.isIdentifying(), "P2's pad is identifying"));
			this.capture(400L, "13-settings");
			this.push(300L, this.third, SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY, 1.0F, 1_500L, "P1 scrolls to the end");
			this.capture(300L, "13b-settings-options");
			this.at(300L, "P1 takes P2's controller (swap)", () -> {
				Gamepad p1Before = Players.get(0).pad;
				Gamepad p2Before = Players.get(1).pad;
				PadOwners.assign(Players.get(0), p2Before);
				check("swap-pads", Players.get(0).pad == p2Before && Players.get(1).pad == p1Before, "P1 and P2 have each other's pad");
			});
			this.capture(500L, "14-settings-after");
		}

		/** From the settings screen, with the controller P1 has now. The list starts with the newest profile, which is the one this makes. */
		private void profiles() {
			VirtualPad host = SessionSuite.this.pad;
			Component rename = Component.translatable("couchcraft.profiles.rename");
			this.at(100L, "a name for a new profile", () -> this.profileName = Profiles.get().suggestName());
			this.press(host, 0, Component.translatable("couchcraft.profiles.new"));
			this.press(host, 0, CommonComponents.GUI_DONE);
			this.at(300L, "check it's there", () -> checkNewestProfile("profile-created", this.profileName));
			this.press(host, 0, rename);
			this.type(host, 0, "x");
			this.press(host, 0, CommonComponents.GUI_DONE);
			this.at(300L, "check its name", () -> checkNewestProfile("profile-renamed", this.profileName + "x"));
			this.press(host, 0, rename);
			this.press(host, 0, Component.translatable("couchcraft.name.delete"));
			this.at(300L, "check the cursor isn't on Yes", () -> {
				String text = Players.textUnderCursor(0);
				check("delete-starts-on-no", text.equals(CommonComponents.GUI_NO.getString()), "P1's cursor is on '" + text + "'");
			});
			this.press(host, 0, CommonComponents.GUI_YES);
			this.at(300L, "check it's gone", () -> {
				boolean gone = Profiles.get().all().stream().noneMatch(profile -> profile.name().equals(this.profileName + "x"));
				check("profile-deleted", gone && Players.get(0).gui.screen() instanceof CouchScreen, "gone = " + gone + ", P1 screen " + Players.get(0).gui.screen());
			});
			this.tap(300L, host, PadButton.B, "P1 closes the settings");
			this.tap(300L, host, PadButton.B, "and the pause menu");
			this.at(300L, "check P1 is in the world", () -> checkNoScreen("p1-back-in-the-world", 0));
			this.at(300L, "P1 goes back to the keyboard", () -> {
				Gamepad freed = Players.get(0).pad;
				PadOwners.assign(Players.get(0), null);
				check("free-pad", Players.get(0).pad == null && freed.owner() == null, "P1 has no pad and the one they had is free");
			});
			this.tap(300L, this.third, PadButton.START, "P2 pauses, with the controller they have now");
			this.capture(1_000L, "15-guest-pause");
		}
	}

	// ---------------------------------------------------------------- helpers

	private void lift(final int slot) {
		Harness.command("execute as " + Players.name(slot) + " at @s run tp @s ~ 200 ~");
	}

	private void mark(final int slot) {
		LocalPlayer player = Players.get(slot).player();
		this.markX = player.getX();
		this.markZ = player.getZ();
		this.markYaw = player.getYRot();
	}

	private double moved(final int slot) {
		LocalPlayer player = Players.get(slot).player();
		return Math.hypot(player.getX() - this.markX, player.getZ() - this.markZ);
	}

	private void checkMoved(final String name, final int slot) {
		check(name, this.moved(slot) >= 0.5, String.format("P%d moved %.2f blocks", slot + 1, this.moved(slot)));
	}

	private static int hotbarSlot(final int slot) {
		return Players.get(slot).player().getInventory().getSelectedSlot();
	}

	private static void checkNoScreen(final String name, final int slot) {
		check(name, Players.get(slot).gui.screen() == null, "P" + (slot + 1) + " screen after B = " + Players.get(slot).gui.screen());
	}

	private static void checkNewestProfile(final String name, final String expected) {
		String newest = Profiles.get().all().getFirst().name();
		check(name, newest.equals(expected), "newest profile is " + newest + " (expected " + expected + ")");
	}

	/** Compares the controllers themselves: SDL gives every virtual pad the name of the first one. */
	private static void checkPrimaryHasNewestPad(final String name) {
		check(name, Couch.primary().pad == Gamepads.connected().getLast(), "P1 has the controller that was connected last");
	}

	private static void checkSneaking(final String name, final boolean expected) {
		boolean sneaking = Players.get(1).player().input.keyPresses.shift();
		check(name, sneaking == expected, "P2 sneaking = " + sneaking + " (expected " + expected + ")");
	}

	/** Back at the title with guests gone: the GUI must be measured on the whole window, as when the game starts. */
	private static void checkTitle(final Minecraft minecraft) {
		Players.checkCount("title-players", 1);
		Window window = minecraft.getWindow();
		int expected = window.calculateScale(minecraft.options.guiScale().get(), minecraft.isEnforceUnicode());
		check("title-gui-scale", window.getGuiScale() == expected, "GUI scale " + window.getGuiScale() + " (expected " + expected + ")");
		int width = minecraft.gui.screen().width;
		check("title-width", width == window.getGuiScaledWidth(), "title is " + width + " wide (expected " + window.getGuiScaledWidth() + ")");
	}
}
