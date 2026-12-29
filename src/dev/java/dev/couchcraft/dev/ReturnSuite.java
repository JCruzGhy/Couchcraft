package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.blaze3d.platform.Window;
import dev.couchcraft.Report;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.gui.CouchScreen;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profiles;
import java.util.UUID;
import net.minecraft.client.Minecraft;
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
	boolean usesArena() {
		return false;
	}

	@Override
	void write() {
		this.join(this.pad);
		this.tap(500L, this.pad, PadButton.RB, "P2 goes to the next slot of the hotbar");
		this.at(300L, "remember P2's save", () -> {
			this.savedName = Players.name(1);
			this.savedId = Players.get(1).player().getUUID();
			this.savedSlot = Players.hotbarSlot(1);
		});
		this.at(300L, "a pad for P1", this.host::attach);
		this.tap(1_000L, this.host, PadButton.BACK, "it presses BACK (P1 plays with it)");
		this.tap(500L, this.host, PadButton.START, "P1 pauses");
		this.goTo(this.host, 0, "P1 goes to save and quit", widgets -> widgets.stream()
			.filter(widget -> widget.getMessage().getString().equals(CommonComponents.disconnectButtonLabel(true).getString()))
			.findFirst());
		this.at(100L, "P1 presses A on it", () -> {
			this.host.button(PadButton.A, true);
			Harness.comeBack(new Continuing(this.host, this.pad), new AnotherDay(), ReturnSuite::checkTitle);
		});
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
		private final VirtualPad pad = ReturnSuite.this.pad;
		private final VirtualPad host = ReturnSuite.this.host;
		private final VirtualPad second = new VirtualPad("Virtual Pad C");
		private String profileName = "";

		@Override
		boolean usesArena() {
			return false;
		}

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
			this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 in the world", 60_000L, () -> Players.areIn(2)));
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
			this.walk(this.host, "p1-pad-walks");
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
			this.walk(this.second, "p1-new-pad-walks");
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

		private void walk(final VirtualPad pad, final String check) {
			this.at(400L, "remember where P1 is", () -> this.walk.start());
			this.push(0L, pad, LEFT_X, 1.0F, 1_000L, "P1 walks");
			this.at(100L, "check they moved", () -> this.walk.checkMoved(check));
		}

		private void settings() {
			this.tap(900L, this.second, PadButton.START, "P1 pauses");
			this.press(this.second, 0, Component.translatable("couchcraft.menu.open"));
			this.press(this.second, 0, Component.translatable("couchcraft.settings.vibrate"), 1);
			this.at(100L, "check it was P2's controller", () -> check("identify", Players.get(1).pad.isIdentifying(), "P2's pad is identifying"));
			this.capture(400L, "r05-settings");
			this.push(300L, this.second, SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY, 1.0F, 1_500L, "P1 scrolls to the end");
			this.capture(300L, "r06-settings-options");
			this.at(300L, "P1 takes P2's controller (swap)", () -> {
				Gamepad p1Before = Players.get(0).pad;
				Gamepad p2Before = Players.get(1).pad;
				PadOwners.assign(Players.get(0), p2Before);
				check("swap-pads", Players.get(0).pad == p2Before && Players.get(1).pad == p1Before, "P1 and P2 have each other's pad");
			});
			this.capture(500L, "r07-settings-after");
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
			this.goTo(host, 0, "P1 goes to the report", widgets -> widgets.stream()
				.filter(widget -> widget.getMessage().getString().equals(Component.translatable("couchcraft.settings.report").getString()))
				.findFirst());
			this.capture(100L, "r07b-settings-report");
			this.at(100L, "check the report says nobody's name", () -> {
				String report = Report.of(Minecraft.getInstance());
				check("report", Couch.contexts().stream().noneMatch(player -> report.contains(player.name())), report);
			});
			this.tap(300L, host, PadButton.B, "P1 closes the settings");
			this.tap(300L, host, PadButton.B, "and the pause menu");
			this.at(300L, "check P1 is in the world", () -> Players.checkNoScreen("p1-back-in-the-world", 0));
			this.at(300L, "P1 goes back to the keyboard", () -> {
				Gamepad freed = Players.get(0).pad;
				PadOwners.assign(Players.get(0), null);
				check("free-pad", Players.get(0).pad == null && freed.owner() == null, "P1 has no pad and the one they had is free");
			});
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
