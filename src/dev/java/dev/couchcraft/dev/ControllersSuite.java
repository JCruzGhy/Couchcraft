package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.blaze3d.platform.InputConstants;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.dev.mixin.OptionsAccessor;
import dev.couchcraft.dev.mixin.WinScreenAccessor;
import dev.couchcraft.gui.ControllerGuideScreen;
import dev.couchcraft.gui.ControlsScreen;
import dev.couchcraft.gui.PadSignScreen;
import dev.couchcraft.input.PadAction;
import dev.couchcraft.input.PadBrand;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.apache.commons.lang3.ArrayUtils;
import org.lwjgl.sdl.SDLEvents;
import org.lwjgl.sdl.SDLGamepad;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.sdl.SDL_Event;

/** What everyone can do with a controller and nothing else. {@link MenusSuite} has the menus of the game. */
final class ControllersSuite extends Suite {
	/** More than fit in half a window, so the list has to scroll. */
	private static final int PROFILES = 8;

	private final VirtualPad pad = new VirtualPad("Virtual Pad A");
	private final VirtualPad hostPad = VirtualPad.dualSense("Virtual Pad B");
	private String lastProfile = "";

	@Override
	void write() {
		this.choosingAProfile();
		this.seeingTheController();
		this.chatting();
		this.givingACommand();
		this.writingASign();
		this.writingAHangingSign();
		this.pressingTheKeysOfAMod();
		this.steeringSomethingOfAMod();
		this.leavingSomethingForLater();
		this.ownControls();
		this.controlsOpenTwice();
		this.readingTheCredits();
		this.inAnotherWindow();
	}

	/** Mods with ships and trains ask for the keys, and some for those of the keyboard itself. */
	private void steeringSomethingOfAMod() {
		this.at(300L, "P2 pushes the stick forward", () -> this.pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, -1.0F));
		this.at(300L, "check only P2 holds the key", () -> check(
			"stick-presses-the-key", holdsForward(1) && !holdsForward(0), "P1 " + holdsForward(0) + ", P2 " + holdsForward(1)
		));
		this.at(100L, "P2 lets go", () -> this.pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, 0.0F));
		this.at(200L, "check the key is up", () -> check("stick-releases-the-key", !holdsForward(1), "P2 " + holdsForward(1)));
	}

	private static boolean holdsForward(final int slot) {
		return Players.is(slot, minecraft -> {
			KeyMapping forward = minecraft.options.keyUp;
			return forward.isDown() && InputConstants.isKeyDown(forward.getDefaultKey().getValue());
		});
	}

	/** Mods open many of their menus like this: not now, but before the next frame. */
	private void leavingSomethingForLater() {
		this.at(100L, "P2 leaves a menu to open later", () -> Players.as(1, minecraft -> minecraft.schedule(() -> minecraft.gui.setScreen(new GenericMessageScreen(Component.empty())))));
		this.at(200L, "check it's P2's", () -> check(
			"later-is-for-them", Players.get(1).gui.screen() instanceof GenericMessageScreen && Players.get(0).gui.screen() == null,
			"P1 " + Players.get(0).gui.screen() + ", P2 " + Players.get(1).gui.screen()
		));
		this.at(50L, "it closes", () -> Players.openScreen(1, null));
	}

	private void choosingAProfile() {
		this.at(500L, "make more profiles than fit, that nobody has played with", () -> {
			Profiles.get().all().forEach(Profiles.get()::delete);
			Players.ensureProfiles(Profiles.get(), PROFILES);

			Profile last = Players.guestProfiles(Profiles.get()).getLast();
			Profiles.get().changeControls(last, new ControlSettings());
			this.lastProfile = last.name();
		});
		this.openProfiles(this.pad);
		this.at(500L, "check where the cursor starts", () -> checkCursor("cursor-on-suggested", 1, Component.translatable("couchcraft.profiles.play", "").getString()));
		// The suggested profile is above the list with all of them.
		for (int row = 1; row <= PROFILES; row++) {
			this.tap(50L, this.pad, PadButton.DPAD_DOWN, "D-pad down to profile " + row);
		}

		this.at(100L, "check it's on the last profile", () -> checkCursor("dpad-scrolls-the-list", 1, this.lastProfile));
		this.capture(100L, "c01-dpad-on-the-last-profile");
		this.tap(200L, this.pad, PadButton.DPAD_RIGHT, "D-pad right");
		this.at(100L, "check it's on Rename", () ->
			checkCursor("dpad-goes-sideways", 1, Component.translatable("couchcraft.profiles.rename").getString()));
		this.tap(100L, this.pad, PadButton.DPAD_LEFT, "D-pad left");
		this.tap(100L, this.pad, PadButton.A, "P2 presses A");
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 in the world", 60_000L, () -> Players.get(1).player() != null));
		this.at(100L, "check who they play as", () ->
			check("dpad-chooses-profile", Players.name(1).equals(this.lastProfile), "P2 plays as " + Players.name(1) + " (expected " + this.lastProfile + ")"));
	}

	/** Nobody has played with that profile before. */
	private void seeingTheController() {
		this.at(100L, "wait for the picture of the controller", () ->
			Harness.holdUntil("P2's guide", 30_000L, () -> Players.get(1).gui.screen() instanceof ControllerGuideScreen));
		this.capture(300L, "c01b-guide-xbox");
		this.tap(100L, this.pad, PadButton.A, "P2 closes it");
		this.at(200L, "check it closed", () -> Players.checkNoScreen("guide-closes", 1));
	}

	private void chatting() {
		this.tap(100L, this.pad, PadButton.DPAD_RIGHT, "P2 opens the chat");
		this.at(300L, "check the cursor is on the keys", () -> checkCursor("chat-cursor", 1, "h"));
		this.tap(50L, this.pad, PadButton.A, "P2 types the h");
		this.tap(50L, this.pad, PadButton.DPAD_UP, "goes up");
		this.tap(50L, this.pad, PadButton.A, "types the letter above");
		this.type(this.pad, 1, "?!#", "¡");
		this.press(this.pad, 1, Component.translatable("couchcraft.keyboard.space"));
		this.type(this.pad, 1, "?!#", "ñ");
		this.capture(200L, "c02-chat-keyboard");
		this.press(this.pad, 1, Component.translatable("couchcraft.keyboard.send"));
		this.at(500L, "check P1 can read it", () -> {
			check("chat-closes", Players.get(1).gui.screen() == null, "P2 screen " + Players.get(1).gui.screen());
			String last = Players.get(1).gui.hud.getChat().getRecentChat().peekLast();
			check("chat-sent", "hy¡ ñ".equals(last), "P2 sent '" + last + "'");
		});
		this.capture(100L, "c03-chat-sent");
	}

	/** With the first letters, and what the game suggests. */
	private void givingACommand() {
		this.tap(300L, this.pad, PadButton.DPAD_RIGHT, "P2 opens the chat");
		this.type(this.pad, 1, "/", "s", "e", "e");
		this.capture(500L, "c03b-command-suggestions");
		this.press(this.pad, 1, Component.translatable("couchcraft.keyboard.complete"));
		this.at(200L, "check what it says", () -> {
			String text = Players.focusedText(1);
			check("command-completed", text.equals("/seed"), "it says '" + text + "'");
		});
		this.press(this.pad, 1, Component.translatable("couchcraft.keyboard.send"));
		this.at(500L, "check it was sent", () -> {
			String last = Players.get(1).gui.hud.getChat().getRecentChat().peekLast();
			check("command-sent", Players.get(1).gui.screen() == null && "/seed".equals(last), "P2 sent '" + last + "'");
		});
	}

	private void writingASign() {
		this.at(300L, "P2 stands on stone with a sign, looking down", () -> {
			String name = Players.name(1);
			Harness.command("execute at " + name + " run fill ~-1 ~ ~-1 ~1 ~2 ~1 air");
			Harness.command("execute at " + name + " run fill ~-1 ~-1 ~-1 ~1 ~-1 ~1 stone");
			Harness.command("execute as " + name + " at @s run tp @s ~ ~ ~ 0 90");
			Harness.command("item replace entity " + name + " weapon.mainhand with minecraft:oak_sign");
		});
		this.placeSign();
		this.type(this.pad, 1, "aA", "H");
		this.press(this.pad, 1, Component.translatable("couchcraft.keyboard.next_line"));
		this.type(this.pad, 1, "X", "Y");
		this.press(this.pad, 1, Component.translatable("couchcraft.keyboard.delete"));
		this.capture(200L, "c04-sign-keyboard");
		this.tap(200L, this.pad, PadButton.B, "P2 presses B (done)");
		this.at(500L, "check what it says", () -> checkSign("sign-written", 0, List.of("H", "X", "", "")));
	}

	private void writingAHangingSign() {
		this.at(300L, "P2 looks up at a stone, with a hanging sign", () -> {
			String name = Players.name(1);
			Harness.command("execute at " + name + " run fill ~-1 ~ ~-1 ~1 ~2 ~1 air");
			Harness.command("execute at " + name + " run setblock ~ ~3 ~ stone");
			Harness.command("execute as " + name + " at @s run tp @s ~ ~ ~ 0 -90");
			Harness.command("item replace entity " + name + " weapon.mainhand with minecraft:oak_hanging_sign");
		});
		this.placeSign();
		this.type(this.pad, 1, "o");
		this.press(this.pad, 1, Component.translatable("couchcraft.keyboard.next_line"));
		this.type(this.pad, 1, "k");
		this.capture(200L, "c04b-hanging-sign-keyboard");
		this.tap(200L, this.pad, PadButton.B, "P2 presses B (done)");
		this.at(500L, "check what it says", () -> checkSign("hanging-sign-written", 2, List.of("o", "k", "", "")));
	}

	private void placeSign() {
		this.at(700L, "P2 pulls LT (place)", () -> this.pad.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, true));
		this.at(120L, "wait for the sign", () -> {
			this.pad.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, false);
			Harness.holdUntil("P2's sign", 10_000L, () -> Players.get(1).gui.screen() instanceof PadSignScreen);
		});
	}

	/** Of one with more than fit in the menu at once. */
	private void pressingTheKeysOfAMod() {
		KeyMapping[] before = Minecraft.getInstance().options.keyMappings;
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("couchcraft-dev", "test"));
		List<KeyMapping> keys = IntStream.range(0, 10).mapToObj(i -> new KeyMapping("Test key " + i, InputConstants.UNKNOWN.getValue(), category)).toList();
		this.at(300L, "a mod adds its keys", () -> setKeys(ArrayUtils.addAll(before, keys.toArray(KeyMapping[]::new))));
		for (KeyMapping key : List.of(keys.getFirst(), keys.get(3), keys.getLast())) {
			this.include(new KeysInTheMenu(this.pad, () -> List.of(key)));
			// Opening a menu again makes the game forget those that nobody has asked for.
			this.at(100L, "check what the mod gets", () -> {
				List<KeyMapping> pressed = keys.stream().filter(each -> KeysInTheMenu.clicks(1, each) == 1).toList();
				check("mod-key-pressed-once", pressed.equals(List.of(key)), "P2 pressed " + pressed.stream().map(KeyMapping::getName).toList());
				check("mod-key-released", Players.is(1, minecraft -> keys.stream().noneMatch(KeyMapping::isDown)), "none is still down");
			});
		}

		this.at(100L, "the mod goes", () -> setKeys(before));
	}

	private static void setKeys(final KeyMapping[] keys) {
		((OptionsAccessor)Minecraft.getInstance().options).couchcraft$setKeyMappings(keys);
	}

	/** From the pause menu to the controls of P2. */
	private void openP2Controls(final VirtualPad pad, final int slot) {
		this.tap(300L, pad, PadButton.START, Players.tag(slot) + " pauses");
		this.at(300L, "check where the cursor starts", () -> checkCursor("pause-cursor-" + Players.tag(slot), slot, Component.translatable("menu.returnToGame").getString()));
		this.press(pad, slot, Component.translatable("couchcraft.menu.open"));
		// The first ones are P1's.
		this.press(pad, slot, Component.translatable("couchcraft.settings.controls"), 1);
		this.at(100L, "wait for the controls", () ->
			Harness.holdUntil("the controls", 5_000L, () -> Players.get(slot).gui.screen() instanceof ControlsScreen));
	}

	/** Controls, Couch Co-op, the pause menu. */
	private void goBackToTheWorld(final VirtualPad pad, final int slot) {
		for (int menu = 1; menu <= 3; menu++) {
			this.tap(200L, pad, PadButton.B, Players.tag(slot) + " goes back");
		}

		this.at(200L, "check they are in the world", () ->
			check("b-goes-back-" + Players.tag(slot), Players.get(slot).gui.screen() == null, "screen " + Players.get(slot).gui.screen()));
	}

	private static Component rumble(final boolean on) {
		return CommonComponents.optionNameValue(Component.translatable("couchcraft.controls.rumble"), on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
	}

	private void ownControls() {
		this.openP2Controls(this.pad, 1);
		this.press(this.pad, 1, rumble(true));
		this.press(this.pad, 1, Component.translatable("couchcraft.controls.guide"));
		this.tap(300L, this.pad, PadButton.B, "P2 closes the picture and keeps editing");
		this.press(this.pad, 1, CommonComponents.optionNameValue(PadAction.JUMP.label(), Component.literal(PadButton.A.symbol(PadBrand.XBOX))));
		this.capture(200L, "c05-choosing-a-button");
		this.tap(300L, this.pad, PadButton.DPAD_LEFT, "D-pad left");
		this.at(100L, "check the draft is private", () ->
			check("private-controls", Players.get(1).controls().button(PadAction.JUMP) == PadButton.A, "P2 still jumps with A"));
		this.goBackToTheWorld(this.pad, 1);
		this.at(100L, "check only P2 changed", () -> check(
			"own-controls", !Players.get(1).controls().rumble && Players.get(0).controls().rumble, "P2 doesn't rumble and P1 does"
		));
		this.at(300L, "P2 holds D-pad left", () -> this.pad.button(PadButton.DPAD_LEFT, true));
		this.at(300L, "check P2 jumps with it", () -> {
			this.pad.button(PadButton.DPAD_LEFT, false);
			check("own-jump-button", isJumping(), "P2 jumps with D-pad left");
		});
	}

	/** P1, with a controller too, can look at the controls of P2 while P2 changes them. */
	private void controlsOpenTwice() {
		this.padForHost(this.hostPad);
		this.openP2Controls(this.hostPad, 0);
		this.press(this.hostPad, 0, Component.translatable("couchcraft.controls.guide"));
		this.capture(300L, "c06-guide-playstation");
		this.tap(200L, this.hostPad, PadButton.B, "P1 closes the picture");
		this.openP2Controls(this.pad, 1);
		this.press(this.pad, 1, rumble(false));
		this.goBackToTheWorld(this.pad, 1);
		this.goBackToTheWorld(this.hostPad, 0);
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

	private static boolean isJumping() {
		return Players.get(1).player().input.keyPresses.jump();
	}

	/** @param above how many blocks over P2's feet it is */
	private static void checkSign(final String name, final int above, final List<String> expected) {
		LocalPlayer player = Players.get(1).player();
		BlockPos place = player.blockPosition().above(above);
		List<String> lines = player.level().getBlockEntity(place) instanceof SignBlockEntity sign ? linesOf(sign) : List.of();
		check(name, lines.equals(expected), "the sign says " + lines);
	}

	private static List<String> linesOf(final SignBlockEntity sign) {
		return sign.getText(SignTextSlot.FRONT).getMessages(false).stream().map(Component::getString).toList();
	}

	private static void checkCursor(final String name, final int slot, final String expected) {
		String text = Players.textUnderCursor(slot);
		check(name, text.startsWith(expected), Players.tag(slot) + "'s cursor is on '" + text + "' (expected '" + expected + "')");
	}
}
