package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.dev.mixin.WinScreenAccessor;
import dev.couchcraft.gui.ControlsScreen;
import dev.couchcraft.gui.PadSignScreen;
import dev.couchcraft.input.ButtonHints;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.PadAction;
import dev.couchcraft.input.PadBrand;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profiles;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.lwjgl.sdl.SDLEvents;
import org.lwjgl.sdl.SDLGamepad;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_Event;

/** What P2 can do with a controller and nothing else. */
final class ControllersSuite extends Suite {
	/** More than fit in half a window, so the list has to scroll. */
	private static final int PROFILES = 8;

	private final VirtualPad pad = new VirtualPad("Virtual Pad A");
	private String lastProfile = "";
	private float turnedFreely;

	@Override
	boolean usesArena() {
		return false;
	}

	@Override
	void write() {
		this.choosingAProfile();
		this.chatting();
		this.writingASign();
		this.writingAnywhere();
		this.movingBetweenSlots();
		this.aiming();
		this.ownControls();
		this.controlsOpenTwice();
		this.readingTheCredits();
		this.inAnotherWindow();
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

	private void chatting() {
		this.at(100L, "P2 with the buttons of the game", () -> Profiles.get().changeControls(Players.get(1).profile(), new ControlSettings()));
		this.tap(100L, this.pad, PadButton.DPAD_RIGHT, "P2 opens the chat");
		this.at(300L, "check the cursor is on the keys", () -> checkCursor("chat-cursor", "h"));
		this.tap(50L, this.pad, PadButton.A, "P2 types the h");
		this.tap(50L, this.pad, PadButton.DPAD_UP, "goes up");
		this.tap(50L, this.pad, PadButton.A, "types the letter above");
		this.at(50L, "and the rest", () -> {
			pressKey("?!#");
			pressKey("¡");
			Players.click(1, Component.translatable("couchcraft.keyboard.space"));
			pressKey("?!#");
			pressKey("ñ");
		});
		this.capture(200L, "c02-chat-keyboard");
		this.at(200L, "P2 sends it", () -> Players.click(1, Component.translatable("couchcraft.keyboard.send")));
		this.at(500L, "check P1 can read it", () -> {
			check("chat-closes", Players.get(1).gui.screen() == null, "P2 screen " + Players.get(1).gui.screen());
			String last = Players.get(1).gui.hud.getChat().getRecentChat().peekLast();
			check("chat-sent", "hy¡ ñ".equals(last), "P2 sent '" + last + "'");
		});
		this.capture(100L, "c03-chat-sent");
	}

	private void writingASign() {
		this.at(300L, "P2 stands on stone with a sign, looking down", () -> {
			String name = Players.name(1);
			Harness.command("execute at " + name + " run fill ~-1 ~ ~-1 ~1 ~2 ~1 air");
			Harness.command("execute at " + name + " run fill ~-1 ~-1 ~-1 ~1 ~-1 ~1 stone");
			Harness.command("execute as " + name + " at @s run tp @s ~ ~ ~ 0 90");
			Harness.command("item replace entity " + name + " weapon.mainhand with minecraft:oak_sign");
		});
		this.at(700L, "P2 pulls LT (place)", () -> this.pad.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, true));
		this.at(120L, "wait for the sign", () -> {
			this.pad.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, false);
			Harness.holdUntil("P2's sign", 10_000L, () -> Players.get(1).gui.screen() instanceof PadSignScreen);
		});
		this.at(300L, "P2 writes two lines", () -> {
			pressKey("aA");
			pressKey("H");
			Players.click(1, Component.translatable("couchcraft.keyboard.next_line"));
			pressKey("X");
			pressKey("Y");
			Players.click(1, Component.translatable("couchcraft.keyboard.delete"));
		});
		this.capture(200L, "c04-sign-keyboard");
		this.tap(200L, this.pad, PadButton.B, "P2 presses B (done)");
		this.at(500L, "check what it says", () -> {
			LocalPlayer player = Players.get(1).player();
			List<String> lines = player.level().getBlockEntity(player.blockPosition()) instanceof SignBlockEntity sign ? linesOf(sign) : List.of();
			check("sign-written", lines.equals(List.of("H", "X", "", "")), "the sign says " + lines);
		});
	}

	/** With the keys that come up over any text box. */
	private void writingAnywhere() {
		this.at(300L, "P2 stands on an anvil, with a sword", () -> {
			String name = Players.name(1);
			Harness.command("execute at " + name + " run fill ~-1 ~ ~-1 ~1 ~2 ~1 air");
			Harness.command("execute at " + name + " run setblock ~ ~-1 ~ anvil");
			Harness.command("item replace entity " + name + " weapon.mainhand with minecraft:stone_sword");
		});
		this.pullUse("P2 opens the anvil");
		this.at(300L, "P2 puts the sword in", () -> Players.as(1, minecraft -> {
			AbstractContainerMenu menu = minecraft.player.containerMenu;
			Slot sword = menu.slots.stream().filter(slot -> slot.getItem().is(Items.STONE_SWORD)).findFirst().orElseThrow();
			minecraft.gameMode.handleContainerInput(menu.containerId, sword.index, 0, ContainerInput.QUICK_MOVE, minecraft.player);
		}));
		this.writeIn("anvil", EditBox.class, "c06-anvil");
		this.at(100L, "check the sword's new name", () -> {
			String result = Players.get(1).player().containerMenu.getSlot(2).getItem().getHoverName().getString();
			check("anvil-renames", result.endsWith("h"), "the anvil makes '" + result + "'");
		});
		this.tap(100L, this.pad, PadButton.B, "B closes the keys");
		this.at(100L, "check the anvil is still open", () ->
			check("keys-close-first", Players.get(1).gui.screen() instanceof AnvilScreen, "P2 screen " + Players.get(1).gui.screen()));
		this.tap(100L, this.pad, PadButton.B, "B closes the anvil");

		this.tap(300L, this.pad, PadButton.Y, "P2 opens the creative inventory");
		this.at(300L, "P2 goes to the search tab", () -> Players.pointAt(1, TabButton.class, tab -> tab.getMessage().getString().equals("Search Items")));
		this.tap(100L, this.pad, PadButton.A, "P2 opens it");
		this.writeIn("creative-search", EditBox.class, "c07-creative-search");
		this.at(100L, "P2 closes it", () -> Players.openScreen(1, null));

		this.at(100L, "P2 in survival", () -> Harness.command("gamemode survival " + Players.name(1)));
		this.tap(500L, this.pad, PadButton.Y, "P2 opens the inventory");
		this.at(300L, "P2 goes to the recipe book", () -> Players.pointAt(1, ImageButton.class, button -> true));
		this.tap(100L, this.pad, PadButton.A, "P2 opens it");
		this.writeIn("recipe-search", EditBox.class, "c08-recipe-search");
		this.at(100L, "P2 closes it", () -> {
			Players.openScreen(1, null);
			Harness.command("execute at " + Players.name(1) + " run setblock ~ ~-1 ~ stone");
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with minecraft:writable_book");
		});

		this.pullUse("P2 opens a book");
		this.writeIn("book", MultiLineEditBox.class, "c09-book");
		this.at(100L, "P2 closes it", () -> Players.openScreen(1, null));
	}

	private void pullUse(final String label) {
		this.at(500L, label, () -> this.pad.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, true));
		this.at(120L, label + " (released)", () -> {
			this.pad.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, false);
			Harness.holdUntil("P2's screen", 10_000L, () -> Players.get(1).gui.screen() != null);
		});
	}

	/** Clicks the text box, and the key the cursor goes to. */
	private void writeIn(final String name, final Class<? extends AbstractWidget> box, final String capture) {
		this.at(300L, "P2 goes to the text", () -> Players.pointAt(1, box, any -> true));
		this.tap(100L, this.pad, PadButton.A, "P2 clicks on it");
		this.tap(100L, this.pad, PadButton.A, "P2 types the h");
		this.at(100L, "check it's there", () -> {
			String text = focusedText();
			boolean keys = Players.get(1).controller.menu().keyboard() != null;
			check(name + "-keys", keys && text.endsWith("h"), "keys = " + keys + ", it says '" + text + "'");
		});
		this.capture(100L, capture);
	}

	private static String focusedText() {
		return switch (Players.get(1).gui.screen().getCurrentFocusPath().leafComponent()) {
			case EditBox box -> box.getValue();
			case MultiLineEditBox box -> box.getValue();
			default -> "";
		};
	}

	private void movingBetweenSlots() {
		this.at(300L, "a full hotbar", () -> {
			for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
				Harness.command("item replace entity " + Players.name(1) + " hotbar." + slot + " with minecraft:stone " + (slot + 1));
			}
		});
		this.tap(500L, this.pad, PadButton.Y, "P2 opens the inventory");
		this.at(200L, "the cursor starts between two slots", () -> this.putCursorOnHotbar(0, 7));
		this.push(100L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.4F, 30L, "a touch of the stick");
		this.at(200L, "check it stopped on a slot", () -> checkSlot("stick-stops-on-slot", 0));
		this.tap(100L, this.pad, PadButton.DPAD_RIGHT, "D-pad right");
		this.at(100L, "check it's on the next one", () -> checkSlot("dpad-next-slot", 1));
		this.at(100L, "P2 holds D-pad right", () -> this.pad.button(PadButton.DPAD_RIGHT, true));
		this.at(1_600L, "check it went to the end", () -> {
			this.pad.button(PadButton.DPAD_RIGHT, false);
			checkSlot("dpad-repeats", Inventory.getSelectionSize() - 1);
			checkHints("hints-on-a-slot", "take", "move", "take_half", "close");
		});
		this.capture(100L, "c04b-last-hotbar-slot");
		this.tap(100L, this.pad, PadButton.B, "P2 closes it");
	}

	/** The middle of a slot of the hotbar, moved to one side. */
	private void putCursorOnHotbar(final int slot, final int aside) {
		Players.as(1, minecraft -> {
			SlotWidget widget = Players.slots(minecraft.gui.screen()).filter(one -> isHotbar(one, slot)).findFirst().orElseThrow();
			Players.moveCursor(1, widget.getX() + widget.getWidth() / 2 + aside, widget.getY() + widget.getHeight() / 2 + aside);
		});
	}

	private static boolean isHotbar(final SlotWidget widget, final int slot) {
		return widget.slot().container instanceof Inventory && widget.slot().getContainerSlot() == slot;
	}

	private static void checkSlot(final String name, final int expected) {
		String[] found = {"nothing"};
		Players.as(1, minecraft -> Players.slots(minecraft.gui.screen())
			.filter(widget -> Players.isUnderCursor(1, widget))
			.findFirst()
			.ifPresent(widget -> found[0] = String.valueOf(widget.slot().getContainerSlot())));
		check(name, found[0].equals(String.valueOf(expected)), "P2's cursor is on slot " + found[0] + " (expected " + expected + ")");
	}

	/** The same turn, over a pig, without and with the aim assist. */
	private void aiming() {
		this.at(300L, "a pig in front of P2", () -> {
			String name = Players.name(1);
			Harness.command("execute as " + name + " at @s run tp @s ~ 200 ~ 0 0");
			Harness.command("execute at " + name + " run fill ~-3 ~-1 ~-1 ~3 ~-1 ~6 stone");
			Harness.command("execute at " + name + " run summon minecraft:pig ~ ~0.8 ~5 {NoAI:1b,NoGravity:1b,Tags:[\"couchcraft\"]}");
		});
		this.at(700L, "check the buttons P2 is told", () -> checkHints("hints-in-the-air", "inventory"));
		this.at(100L, "P2 looks down, with something to eat", () -> {
			// Nobody gets hungry in this world, and this can always be eaten.
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with minecraft:golden_apple");
			Harness.command("execute as " + Players.name(1) + " at @s run tp @s ~ ~ ~ 0 90");
		});
		this.at(500L, "check them again", () -> checkHints("hints-on-a-block", "mine", "eat", "inventory"));
		this.capture(100L, "c10-hints");
		this.at(100L, "a crafting table below", () -> Harness.command("execute at " + Players.name(1) + " run setblock ~ ~-1 ~ minecraft:crafting_table"));
		this.at(500L, "check them on a crafting table", () -> checkHints("hints-on-a-table", "mine", "open", "inventory"));
		this.turnOverPig("without aim assist", false);
		this.at(0L, "remember how far", () -> this.turnedFreely = this.turned());
		this.turnOverPig("with it", true);
		this.at(0L, "check it was slower", () -> check(
			"aim-assist", this.turned() > 0.0F && this.turned() < 0.75F * this.turnedFreely,
			String.format("%.1f degrees with it, %.1f without", this.turned(), this.turnedFreely)
		));
		this.at(100L, "the pig goes", () -> Harness.command("kill @e[tag=couchcraft]"));
	}

	private void turnOverPig(final String label, final boolean assisted) {
		this.at(500L, "P2 looks at it, " + label, () -> {
			ControlSettings controls = new ControlSettings();
			controls.aimAssist = assisted;
			Profiles.get().changeControls(Players.get(1).profile(), controls);
			Players.as(1, minecraft -> minecraft.player.setYRot(0.0F));
			Players.as(1, minecraft -> minecraft.player.setXRot(0.0F));
		});
		this.push(200L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX, 0.45F, 150L, "P2 turns a bit");
		this.at(100L, "it settles", () -> {});
	}

	private float turned() {
		return Players.get(1).player().getYRot();
	}

	private void ownControls() {
		this.at(300L, "P2 opens their controls", () -> Players.openScreen(1, new ControlsScreen(null, Players.get(1).profile())));
		this.at(300L, "with the ones of the game", () -> Players.click(1, Component.translatable("couchcraft.controls.same_as_p1")));
		this.at(300L, "P2 turns the rumble off", () -> Players.click(1, CommonComponents.optionNameValue(
			Component.translatable("couchcraft.controls.rumble"), CommonComponents.OPTION_ON
		)));
		this.at(300L, "P2 chooses another button to jump", () -> Players.click(1, CommonComponents.optionNameValue(
			PadAction.JUMP.label(), Component.literal(PadButton.A.symbol(PadBrand.XBOX))
		)));
		this.capture(200L, "c05-choosing-a-button");
		this.tap(300L, this.pad, PadButton.DPAD_LEFT, "D-pad left");
		this.at(300L, "P2 closes them", () -> Players.openScreen(1, null));
		this.at(100L, "check only P2 changed", () -> check(
			"own-controls", !Players.get(1).controls().rumble && Players.get(0).controls().rumble, "P2 doesn't rumble and P1 does"
		));
		this.at(300L, "P2 holds D-pad left", () -> this.pad.button(PadButton.DPAD_LEFT, true));
		this.at(300L, "check P2 jumps with it", () -> {
			this.pad.button(PadButton.DPAD_LEFT, false);
			check("own-jump-button", isJumping(), "P2 jumps with D-pad left");
		});
	}

	/** P1 can look at the controls of P2 while P2 changes them. */
	private void controlsOpenTwice() {
		this.at(300L, "P1 and P2 open P2's controls", () -> {
			Players.openScreen(0, new ControlsScreen(null, Players.get(1).profile()));
			Players.openScreen(1, new ControlsScreen(null, Players.get(1).profile()));
		});
		this.at(300L, "P2 turns the rumble on", () -> Players.click(1, CommonComponents.optionNameValue(
			Component.translatable("couchcraft.controls.rumble"), CommonComponents.OPTION_OFF
		)));
		this.at(300L, "P2 closes them, and then P1", () -> {
			Players.openScreen(1, null);
			Players.openScreen(0, null);
		});
		this.at(100L, "check P2's change is still there", () ->
			check("old-menu-changes-nothing", Players.get(1).controls().rumble, "P1 changed nothing, so P2 rumbles"));
	}

	private void readingTheCredits() {
		this.at(300L, "P2 reads the credits", () -> Players.openScreen(1, new WinScreen(false, () -> Players.openScreen(1, null))));
		this.at(300L, "P2 holds A", () -> this.pad.button(PadButton.A, true));
		this.at(300L, "check they go faster", () -> {
			check("credits-faster", areCreditsSpedUp(), "while P2 holds A");
			this.pad.button(PadButton.A, false);
		});
		this.at(300L, "check they slow down", () -> check("credits-normal", !areCreditsSpedUp(), "after P2 lets go"));
		this.tap(100L, this.pad, PadButton.B, "P2 skips them");
		this.at(300L, "check they closed", () -> check("credits-skipped", Players.get(1).gui.screen() == null, "P2 is back in the world"));
	}

	private static boolean areCreditsSpedUp() {
		return ((WinScreenAccessor)Players.get(1).gui.screen()).couchcraft$isSpedUp();
	}

	private void inAnotherWindow() {
		this.at(100L, "the window loses the focus", () -> {
			sendFocusEvent(SDLEvents.SDL_EVENT_WINDOW_FOCUS_LOST);
			Harness.holdUntil("the game knows", 5_000L, () -> !Minecraft.getInstance().isWindowActive());
		});
		this.at(100L, "without controllers in the background", () -> CouchConfig.get().padsInBackground = false);
		this.at(100L, "P2 holds D-pad left", () -> this.pad.button(PadButton.DPAD_LEFT, true));
		this.at(300L, "check P2 doesn't jump", () -> check("background-ignored", !isJumping(), "P2 stays on the ground"));
		this.at(100L, "with them", () -> CouchConfig.get().padsInBackground = true);
		this.at(200L, "check the old press still does nothing", () -> check("background-old-press", !isJumping(), "P2 has to press again"));
		this.at(100L, "P2 lets go", () -> this.pad.button(PadButton.DPAD_LEFT, false));
		this.at(200L, "and presses again", () -> this.pad.button(PadButton.DPAD_LEFT, true));
		this.at(300L, "check P2 jumps", () -> check("background-allowed", isJumping(), "P2 jumps"));
		this.at(100L, "P2 lets go, the window has the focus", () -> {
			this.pad.button(PadButton.DPAD_LEFT, false);
			sendFocusEvent(SDLEvents.SDL_EVENT_WINDOW_FOCUS_GAINED);
		});
	}

	/** The real focus depends on what else is open, and a window that never had it doesn't lose it. */
	private static void sendFocusEvent(final int type) {
		try (SDL_Event event = SDL_Event.calloc()) {
			event.type(type);
			event.window().windowID(SDLVideo.SDL_GetWindowID(Minecraft.getInstance().getWindow().handle()));
			SDLEvents.SDL_PushEvent(event);
		}
	}

	// ---------------------------------------------------------------- helpers

	private static void checkHints(final String name, final String... expected) {
		Players.as(1, minecraft -> {
			List<String> told = ButtonHints.of(minecraft, Players.get(1)).stream().map(hint -> hint.action().getString()).toList();
			List<String> wanted = Stream.of(expected).map(action -> Component.translatable("couchcraft.does." + action).getString()).toList();
			check(name, told.equals(wanted), "P2 is told " + told + " (expected " + wanted + ")");
		});
	}

	private static boolean isJumping() {
		return Players.get(1).player().input.keyPresses.jump();
	}

	private static void pressKey(final String character) {
		Players.click(1, Component.literal(character));
	}

	private static List<String> linesOf(final SignBlockEntity sign) {
		return sign.getText(SignTextSlot.FRONT).getMessages(false).stream().map(Component::getString).toList();
	}

	private static void checkCursor(final String name, final String expected) {
		String text = Players.textUnderCursor(1);
		check(name, text.startsWith(expected), "P2's cursor is on '" + text + "' (expected '" + expected + "')");
	}
}
