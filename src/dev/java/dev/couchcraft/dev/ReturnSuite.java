package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.blaze3d.platform.Window;
import dev.couchcraft.Report;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Guests;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.gui.CouchScreen;
import dev.couchcraft.gui.PadSelectScreen;
import dev.couchcraft.gui.ProfileSelectScreen;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profiles;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.lwjgl.sdl.SDLGamepad;

/** Quitting with everyone in and coming back another day: the saves, the title screen, and P1 on controllers. All of it with them. */
final class ReturnSuite extends Suite {
	private static final int LEFT_X = SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX;

	private final VirtualPad pad = new VirtualPad("Virtual Pad A");
	private final VirtualPad host = new VirtualPad("Virtual Pad B");
	private String savedName = "";
	private UUID savedId = new UUID(0L, 0L);
	private int savedSlot;

	@Override
	void write() {
		this.join(this.pad);
		this.tap(500L, this.pad, PadButton.RB, "P2 goes to the next slot of the hotbar");
		this.at(300L, "remember P2's save", () -> {
			this.savedName = Players.name(1);
			this.savedId = Players.get(1).player().getUUID();
			this.savedSlot = Players.hotbarSlot(1);
		});
		this.padForHost(this.host);
		this.saveAndQuit(this.host);
		this.capture(500L, "r00-leaving-with-p2-in");
		Component everyone = Component.translatable("couchcraft.leave.everyone");
		this.closeWith(this.host, everyone, new Continuing(this.host, this.pad), new AnotherDay(), ReturnSuite::checkTitle);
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

	/** Everyone's saves must be there, and the controllers still work. */
	private final class AnotherDay extends Suite {
		private final Walk walk = new Walk(0);
		private final Walk guestWalk = new Walk(1);
		private final VirtualPad pad = ReturnSuite.this.pad;
		private final VirtualPad host = ReturnSuite.this.host;
		private final VirtualPad second = new VirtualPad("Virtual Pad C");
		private final VirtualPad third = new VirtualPad("Virtual Pad D");
		private String profileName = "";

		@Override
		void write() {
			this.comingIn();
			this.hostOnAController();
			this.settings();
			this.profiles();
		}

		private void comingIn() {
			this.at(1_000L, "check P2 is in without pressing anything else", () ->
				check("joins-when-the-world-opens", Couch.isSplit() && Players.get(1).isChoosing(), Couch.contexts().size() + " players"));
			this.capture(500L, "r02-picker-suggests-p2");
			this.tap(500L, this.pad, PadButton.A, "P2 presses A");
			this.waitForPlayers(2);
			this.at(500L, "check P2 has their save", () -> {
				String name = ReturnSuite.this.savedName;
				int slot = ReturnSuite.this.savedSlot;
				boolean sameId = Players.get(1).player().getUUID().equals(ReturnSuite.this.savedId);
				check("return-name", Players.name(1).equals(name), "came back as " + Players.name(1) + " (expected " + name + ")");
				check(
					"return-save", sameId && Players.hotbarSlot(1) == slot,
					"hotbar slot " + Players.hotbarSlot(1) + " (expected " + slot + "), same save ID = " + sameId
				);
			});
		}

		private void hostOnAController() {
			this.at(300L, "lift P1 into open air", () -> Players.lift(0));
			this.walk(this.host, this.walk, "p1-pad-walks");
			this.tap(500L, this.host, PadButton.Y, "P1 presses Y (inventory)");
			this.push(500L, this.host, LEFT_X, 0.8F, 700L, "P1 goes to the right (stick)");
			this.at(100L, "check the cursor is on something", () -> check(
				"p1-cursor-on-a-slot", Players.widgets(0).stream().anyMatch(widget -> Players.isUnderCursor(0, widget)), "P1's cursor is at " + Players.cursor(0)
			));
			this.capture(100L, "r03-p1-pad-menu");
			this.tap(500L, this.host, PadButton.B, "P1 presses B (close)");
			this.at(100L, "check it closed", () -> Players.checkNoScreen("p1-pad-closes-menu", 0));

			this.at(700L, "another pad attaches", this.second::attach);
			this.tap(1_000L, this.second, PadButton.BACK, "it presses BACK (P1 switches to it)");
			this.at(100L, "check P1 has it", () -> checkPrimaryHasNewestPad("p1-switches-pad"));
			this.capture(700L, "r04-p1-switched");
			this.at(500L, "lift P1 into open air", () -> Players.lift(0));
			this.walk(this.second, this.walk, "p1-new-pad-walks");
			this.at(3_000L, "remember where P1 is", () -> this.walk.start());
			this.push(0L, this.host, LEFT_X, 1.0F, 1_000L, "the pad P1 left tries to move them");
			this.at(100L, "check it didn't", () -> {
				double moved = this.walk.blocks();
				check("p1-old-pad-is-free", moved < 0.01, String.format("the old pad moved P1 %.2f blocks (expected 0)", moved));
			});
			this.goingOnWithoutAController();
		}

		private void goingOnWithoutAController() {
			// Virtual pads all look the same, so P1 would get a free one straight away.
			this.at(300L, "the free pad goes", this.host::detach);
			this.at(800L, "P1's controller disconnects", this.second::detach);
			this.at(1_400L, "check the game waits for P1", () ->
				check("p1-lost-pad-pauses", Minecraft.getInstance().isPaused(), "paused = " + Minecraft.getInstance().isPaused()));
			// The button doesn't work straight away, for whoever was pressing something.
			this.at(1_800L, "P1 goes on with the keyboard", () -> Players.click(0, Component.translatable("couchcraft.lost.go_on")));
			this.at(300L, "check the game goes on", () -> {
				boolean paused = Minecraft.getInstance().isPaused();
				check("go-on-without-pad", !paused && Players.areIn(2), "paused = " + paused + ", nobody in a menu = " + Players.areIn(2));
			});
			this.at(100L, "it connects again", this.second::attach);
			this.at(1_400L, "check P1 has it", () -> checkPrimaryHasNewestPad("p1-recovers-pad"));
		}

		private void walk(final VirtualPad pad, final Walk walk, final String check) {
			this.at(400L, "remember where they are", walk::start);
			this.push(0L, pad, LEFT_X, 1.0F, 1_000L, "they walk");
			this.at(100L, "check they moved", () -> walk.checkMoved(check));
		}

		private void settings() {
			this.tap(900L, this.second, PadButton.START, "P1 pauses");
			this.capture(500L, "r04b-p1-pause");
			this.press(this.second, 0, Component.translatable("couchcraft.menu.open"));
			this.press(this.second, 0, Component.translatable("couchcraft.settings.vibrate"), 1);
			this.at(100L, "check it was P2's controller", () -> check("identify", Players.get(1).pad.isIdentifying(), "P2's pad is identifying"));
			this.capture(400L, "r05-settings");
			this.swappingControllers();
			this.addingPlayers();
			this.push(300L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY, 1.0F, 1_500L, "P1 scrolls to the end");
			this.capture(300L, "r06-settings-options");
		}

		/** From the settings. P1 looks first, and then takes the one P2 has. */
		private void swappingControllers() {
			this.openControllers();
			this.capture(500L, "r05b-controllers-for-p1");
			this.at(100L, "check the cursor is on their own", () -> {
				String text = Players.textUnderCursor(0);
				check("controllers-start-on-their-own", text.endsWith(Players.tag(0)), "P1's cursor is on '" + text + "'");
			});
			this.tap(200L, this.second, PadButton.B, "P1 goes back");
			this.at(300L, "check nobody changed", () -> this.checkOwners("looking-changes-nothing", this.second, this.pad));
			this.openControllers();
			this.press(this.second, 0, CommonComponents.GUI_CANCEL);
			this.at(300L, "check nobody changed", () -> this.checkOwners("cancelling-changes-nothing", this.second, this.pad));
			this.openControllers();
			this.goTo(this.second, 0, "P1 goes to P2's", widgets ->
				widgets.stream().filter(widget -> widget.getMessage().getString().endsWith(Players.tag(1))).findFirst());
			this.tap(50L, this.second, PadButton.A, "P1 presses A on it");
			this.at(300L, "check they have swapped", () -> this.checkOwners("swap-pads", this.pad, this.second));
			this.at(0L, "check P1 is back in the settings", () -> {
				boolean back = Players.get(0).gui.screen() instanceof CouchScreen;
				check("swap-returns-to-the-settings", back, "P1 screen " + Players.get(0).gui.screen());
			});
			this.capture(300L, "r05c-settings-after-swapping");
		}

		/** P1 only has the mouse now, so the script clicks for them. */
		private void theKeyboardTakesNobodysController() {
			this.at(300L, "P1 opens the settings", () -> Players.openScreen(0, new CouchScreen(null)));
			this.at(300L, "and their controller", () -> Players.click(0, CommonComponents.optionNameValue(
				Component.translatable("couchcraft.settings.controller"), Component.translatable("couchcraft.settings.keyboard_only")
			)));
			this.capture(500L, "r07c-controllers-for-p1-on-the-keyboard");
			this.at(100L, "check they can't take P2's", () -> {
				boolean offered = Players.widgets(0).stream().anyMatch(widget -> widget.getMessage().getString().endsWith(Players.tag(1)));
				check("keyboard-takes-nobodys-controller", !offered, "P1 can choose the one P2 has = " + offered);
			});
			this.at(100L, "P1 goes back to the world", () -> Players.openScreen(0, null));
		}

		/** From the settings, with the controller P1 has now: with none free, with two and with one. */
		private void addingPlayers() {
			this.at(100L, "check nobody can be added", () -> {
				boolean active = addButton().isActive();
				check("adding-needs-a-controller", !active, "with every controller taken, the button can be pressed = " + active);
			});
			this.at(100L, "a free controller", this.host::connect);
			this.at(100L, "and another", this.third::connect);
			this.choosePlayerToAdd();
			this.at(100L, "wait for the controllers", () ->
				Harness.holdUntil("the controllers", 5_000L, () -> Players.get(0).gui.screen() instanceof PadSelectScreen));
			this.capture(500L, "r05d-controllers-for-p3");
			this.at(100L, "check only the free ones are there", () -> {
				long choices = Players.widgets(0).stream().filter(widget -> widget.getMessage().getString().startsWith("●")).count();
				check("only-free-controllers", choices == 2L, choices + " controllers to choose from (expected 2)");
			});
			this.tap(100L, this.pad, PadButton.DPAD_DOWN, "P1 goes to the button that makes it vibrate");
			this.goTo(this.pad, 0, "P1 goes to the second", widgets ->
				widgets.stream().filter(widget -> widget.getMessage().getString().startsWith("●")).skip(1L).findFirst());
			this.tap(50L, this.pad, PadButton.A, "P1 presses A on it");
			this.checkThirdPlayer("adds-with-the-chosen-one", this.third);
			this.at(100L, "P3 leaves, and so does their controller", () -> {
				Guests.requestRemove(Players.get(2));
				this.third.disconnect();
			});
			this.choosePlayerToAdd();
			this.checkThirdPlayer("adds-with-the-only-one", this.host);
			this.at(100L, "P3 leaves, and so does their controller", () -> {
				Guests.requestRemove(Players.get(2));
				this.host.disconnect();
			});
			this.at(500L, "check who is left", () -> Players.checkCount("players-after-adding", 2));
		}

		private void choosePlayerToAdd() {
			this.press(this.pad, 0, Component.translatable("couchcraft.settings.add"));
			this.at(100L, "wait for the profiles", () ->
				Harness.holdUntil("the profiles", 5_000L, () -> Players.get(0).gui.screen() instanceof ProfileSelectScreen));
			this.tap(500L, this.pad, PadButton.A, "P1 presses A (the suggested profile)");
		}

		private void checkThirdPlayer(final String name, final VirtualPad pad) {
			this.at(100L, "wait for P3", () -> Harness.holdUntil("P3 in the world", 60_000L, () -> Couch.contexts().size() == 3 && Players.get(2).isInWorld()));
			this.at(300L, "check what P3 plays with", () -> check(name, pad.isOf(Players.get(2)), "P3 has the controller they were given"));
		}

		/** Also when it has been scrolled out of sight, or can't be pressed. */
		private static AbstractWidget addButton() {
			String text = Component.translatable("couchcraft.settings.add").getString();
			return Players.get(0).gui.screen().children().stream()
				.filter(ContainerEventHandler.class::isInstance)
				.flatMap(list -> ((ContainerEventHandler)list).children().stream())
				.filter(ContainerEventHandler.class::isInstance)
				.flatMap(row -> ((ContainerEventHandler)row).children().stream())
				.filter(child -> child instanceof AbstractWidget widget && widget.getMessage().getString().equals(text))
				.map(AbstractWidget.class::cast)
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("No button says " + text));
		}

		private void openControllers() {
			String button = Component.translatable("couchcraft.settings.controller").getString() + ":";
			this.goTo(this.second, 0, "P1 goes to their controller", widgets ->
				widgets.stream().filter(widget -> widget.getMessage().getString().startsWith(button)).findFirst());
			this.tap(50L, this.second, PadButton.A, "P1 presses A on it");
			this.at(100L, "wait for the controllers", () ->
				Harness.holdUntil("the controllers", 5_000L, () -> Players.get(0).gui.screen() instanceof PadSelectScreen));
		}

		private void checkOwners(final String name, final VirtualPad ofP1, final VirtualPad ofP2) {
			check(name, ofP1.isOf(Players.get(0)) && ofP2.isOf(Players.get(1)), "P1 and P2 have the controllers they should");
		}

		/** From the settings screen, with the controller P1 has now. The list starts with the newest profile, which is the one this makes. */
		private void profiles() {
			VirtualPad host = this.pad;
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
			// Without pressing it, which would replace what whoever runs this has copied.
			this.goTo(host, 0, Component.translatable("couchcraft.settings.report"));
			this.capture(100L, "r07b-settings-report");
			this.at(100L, "check the report says nobody's name", () -> {
				String report = Report.of(Minecraft.getInstance());
				check("report", Couch.contexts().stream().noneMatch(player -> report.contains(player.name())), report);
			});
			this.tap(300L, host, PadButton.B, "P1 closes the settings");
			this.tap(300L, host, PadButton.B, "and the pause menu");
			this.at(300L, "check P1 is in the world", () -> Players.checkNoScreen("p1-back-in-the-world", 0));
			this.at(100L, "both into open air", () -> Players.forEach(Players::lift));
			this.walk(host, this.walk, "p1-walks-after-swapping");
			this.walk(this.second, this.guestWalk, "p2-walks-after-swapping");
			this.at(300L, "P1 goes back to the keyboard", () -> {
				Gamepad freed = Players.get(0).pad;
				PadOwners.assign(Players.get(0), null);
				check("free-pad", Players.get(0).pad == null && freed.owner() == null, "P1 has no pad and the one they had is free");
			});
			this.theKeyboardTakesNobodysController();
			this.tap(300L, this.second, PadButton.START, "P2 pauses, with the controller they have now");
			this.capture(1_000L, "r08-guest-pause");
		}
	}

	/** Compares the controllers themselves: SDL gives every virtual pad the name of the first one. */
	private static void checkPrimaryHasNewestPad(final String name) {
		check(name, Couch.primary().pad == Gamepads.connected().getLast(), "P1 has the controller that was connected last");
	}

	private static void checkNewestProfile(final String name, final String expected) {
		String newest = Profiles.get().all().getFirst().name();
		check(name, newest.equals(expected), "newest profile is " + newest + " (expected " + expected + ")");
	}
}
