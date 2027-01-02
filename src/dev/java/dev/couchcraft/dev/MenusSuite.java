package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.TwoPlayerLayout;
import dev.couchcraft.input.ButtonHints;
import dev.couchcraft.input.ModKeys;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profiles;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.sdl.SDLGamepad;

/** The inventories, books and searches of the game, and what the screen says about them, all with a controller. */
final class MenusSuite extends Suite {
	/** People go around the menus with the stick at least as much as with the D-pad, which the other scripts use. */
	private final VirtualPad pad = new VirtualPad("Virtual Pad A").withStick();
	private float turnedFreely;
	private Item made = Items.AIR;
	private TabButton recipes;

	@Override
	void write() {
		this.join(this.pad);
		this.renamingASword();
		this.searchingInCreative();
		this.usingTheRecipeBook();
		this.writingABook();
		this.movingBetweenSlots();
		this.readingTheHints();
		this.aiming();
	}

	private void renamingASword() {
		this.at(300L, "P2 stands on an anvil, with a sword", () -> {
			String name = Players.name(1);
			// The last time in this world left them high up and in survival, and an anvil falls.
			Harness.command("gamemode creative " + name);
			Harness.command("execute as " + name + " at @s run tp @s ~ ~ ~ 0 90");
			Harness.command("execute at " + name + " run fill ~-1 ~ ~-1 ~1 ~2 ~1 air");
			Harness.command("execute at " + name + " run setblock ~ ~-2 ~ stone");
			Harness.command("execute at " + name + " run setblock ~ ~-1 ~ anvil");
			Harness.command("item replace entity " + name + " weapon.mainhand with minecraft:stone_sword");
		});
		this.pullUse("P2 opens the anvil");
		this.at(300L, "check the cursor starts on a slot", () -> checkOnASlot("anvil-cursor"));
		this.goToSlot("P2 goes to the sword", slot -> slot.getItem().is(Items.STONE_SWORD));
		this.tap(100L, this.pad, PadButton.Y, "P2 moves it to the anvil");
		this.writeIn("anvil", EditBox.class, "m01-anvil");
		this.at(100L, "check the sword's new name", () -> {
			String result = Players.get(1).player().containerMenu.getSlot(2).getItem().getHoverName().getString();
			check("anvil-renames", result.endsWith("h"), "the anvil makes '" + result + "'");
		});
		this.tap(100L, this.pad, PadButton.B, "B closes the keys");
		this.at(100L, "check the anvil is still open", () ->
			check("keys-close-first", Players.get(1).gui.screen() instanceof AnvilScreen, "P2 screen " + Players.get(1).gui.screen()));
		this.tap(100L, this.pad, PadButton.B, "B closes the anvil");
	}

	private void searchingInCreative() {
		this.tap(300L, this.pad, PadButton.Y, "P2 opens the creative inventory");
		this.at(200L, "check the cursor starts on a slot", () -> checkOnASlot("creative-cursor"));
		this.press(this.pad, 1, Component.translatable("itemGroup.search"));
		this.writeIn("creative-search", EditBox.class, "m02-creative-search");
		this.tap(100L, this.pad, PadButton.B, "B closes the keys");
		this.tap(200L, this.pad, PadButton.B, "B closes the inventory");
	}

	/** It moves the inventory to one side, or takes its place if there is no room for both. */
	private void usingTheRecipeBook() {
		this.at(100L, "P2 in survival, with something to make", () -> {
			Harness.command("gamemode survival " + Players.name(1));
			Harness.command("clear " + Players.name(1));
			Harness.command("give " + Players.name(1) + " minecraft:oak_log 8");
			Harness.command("recipe give " + Players.name(1) + " minecraft:oak_planks");
		});
		this.tap(500L, this.pad, PadButton.Y, "P2 opens the inventory");
		this.openBook();
		this.at(200L, "check the cursor went with the button", () -> check("cursor-follows-the-menu", isOnBookButton(), "the inventory moved to one side"));
		this.at(100L, "remember the recipe tab", () -> this.recipes = selectedTab());
		this.tap(100L, this.pad, PadButton.RB, "next recipe tab");
		this.at(150L, "check the new tab", () -> check("book-rb", selectedTab() != this.recipes, "P2 " + selectedTab().getMessage().getString()));
		this.tap(100L, this.pad, PadButton.LB, "previous recipe tab");
		this.at(150L, "check the original tab", () -> check("book-lb", selectedTab() == this.recipes, "P2 " + selectedTab().getMessage().getString()));
		this.writeIn("recipe-search", EditBox.class, "m03-recipe-book");
		this.press(this.pad, 1, CommonComponents.GUI_DONE);
		this.openBook();
		this.tap(200L, this.pad, PadButton.B, "P2 closes the inventory");

		this.at(100L, "side by side, where only one of the two fits", () -> Players.layOut(TwoPlayerLayout.SIDE_BY_SIDE));
		this.tap(500L, this.pad, PadButton.Y, "P2 opens the inventory");
		this.openBook();
		this.goTo(this.pad, 1, "P2 goes to a recipe", widgets -> widgets.stream().filter(RecipeButton.class::isInstance).findFirst());
		this.capture(100L, "m04-narrow-recipe-book");
		this.at(0L, "check the buttons P2 is told", () -> checkHints("hints-on-a-recipe", "choose", "close"));
		this.tap(100L, this.pad, PadButton.A, "P2 presses A on it");
		this.at(600L, "check it's ready to be made", () -> {
			this.made = Players.get(1).player().containerMenu.getSlot(0).getItem().getItem();
			check("recipe-book-narrow", this.made != Items.AIR, "the inventory makes " + this.made);
		});
		this.goToSlot("P2 goes to the result", slot -> slot.getItem().is(this.made) && slot.index == 0);
		this.tap(100L, this.pad, PadButton.Y, "P2 makes all of them");
		this.at(300L, "check P2 has them", () -> {
			int count = Players.get(1).player().getInventory().countItem(this.made);
			check("recipe-made", count > 0, "P2 has " + count + " of " + this.made);
		});
		this.tap(200L, this.pad, PadButton.B, "P2 closes the inventory");
		this.at(300L, "stacked again", () -> Players.layOut(TwoPlayerLayout.STACKED));
	}

	private static TabButton selectedTab() {
		return Players.widgets(1).stream().filter(TabButton.class::isInstance).map(TabButton.class::cast).filter(TabButton::isSelected).findFirst().orElseThrow();
	}

	private void openBook() {
		this.goTo(this.pad, 1, "P2 goes to the recipe book", widgets -> widgets.stream().filter(MenusSuite::isBookButton).findFirst());
		this.tap(100L, this.pad, PadButton.A, "P2 presses A on it");
	}

	/** The arrows to turn the pages are buttons with a picture too, but only inside the book. */
	private static boolean isBookButton(final AbstractWidget widget) {
		return widget instanceof ImageButton && Players.get(1).gui.screen().children().contains(widget);
	}

	private static boolean isOnBookButton() {
		return Players.widgets(1).stream().anyMatch(widget -> isBookButton(widget) && Players.isUnderCursor(1, widget));
	}

	private void writingABook() {
		this.at(100L, "P2 with a book", () -> {
			Harness.command("execute at " + Players.name(1) + " run setblock ~ ~-1 ~ stone");
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with minecraft:writable_book");
			Players.get(1).player().getInventory().setSelectedSlot(0);
		});
		this.pullUse("P2 opens it");
		this.writeIn("book", MultiLineEditBox.class, "m05-book");
		this.press(this.pad, 1, Component.translatable("couchcraft.keyboard.next_line"));
		this.type(this.pad, 1, "y");
		this.at(100L, "check there are two lines", () -> {
			String text = Players.focusedText(1);
			check("book-lines", text.equals("h\ny"), "it says '" + text + "'");
		});
		this.tap(100L, this.pad, PadButton.B, "B closes the keys");
		this.press(this.pad, 1, CommonComponents.GUI_DONE);
		this.at(200L, "check it closed", () -> check("book-closes", Players.get(1).gui.screen() == null, "P2 screen " + Players.get(1).gui.screen()));
	}

	private void movingBetweenSlots() {
		this.at(300L, "a full hotbar", () -> {
			for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
				Harness.command("item replace entity " + Players.name(1) + " hotbar." + slot + " with minecraft:stone " + (slot + 1));
			}

			Harness.command("item replace entity " + Players.name(1) + " hotbar.8 with minecraft:dirt 9");
		});
		this.tap(500L, this.pad, PadButton.Y, "P2 opens the inventory");
		this.goToSlot("P2 goes to the hotbar", slot -> isHotbar(slot, 0));
		this.push(200L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.7F, 250L, "P2 pushes the stick a bit");
		this.at(200L, "check it's on the next one", () -> checkHotbar("stick-next-slot", 1));
		this.tap(100L, this.pad, PadButton.L3, "P2 presses L3 (free cursor)");
		this.push(200L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.7F, 250L, "P2 pushes the stick a bit");
		this.at(200L, "check it stopped in the middle of a slot", () -> checkOnASlot("free-cursor-stops-on-slot"));
		this.tap(100L, this.pad, PadButton.L3, "P2 presses L3 again");
		this.goToSlot("P2 goes back", slot -> isHotbar(slot, 0));
		this.tap(100L, this.pad, PadButton.DPAD_RIGHT, "D-pad right");
		this.at(100L, "check it's on the next one", () -> checkHotbar("dpad-next-slot", 1));
		this.at(100L, "P2 holds D-pad right", () -> this.pad.button(PadButton.DPAD_RIGHT, true));
		this.at(1_600L, "check it went to the end", () -> {
			this.pad.button(PadButton.DPAD_RIGHT, false);
			checkHotbar("dpad-repeats", Inventory.getSelectionSize() - 1);
			checkHints("hints-on-a-slot", "take", "move", "take_half", "close");
		});
		this.capture(100L, "m06-last-hotbar-slot");
		this.tap(100L, this.pad, PadButton.X, "P2 takes half of the nine");
		this.at(150L, "check the split", () -> {
			ItemStack carried = Players.get(1).player().containerMenu.getCarried();
			check("inventory-half", carried.is(Items.DIRT) && carried.getCount() == 5, "P2 carries " + carried);
		});
		this.tap(100L, this.pad, PadButton.A, "P2 puts the half back");
		this.tap(100L, this.pad, PadButton.A, "P2 takes what's there");
		this.goToSlot("P2 goes up", slot -> slot.container instanceof Inventory && slot.getContainerSlot() == Inventory.getSelectionSize());
		this.at(100L, "check the buttons P2 is told", () -> checkHints("hints-carrying", "put", "put_one", "close"));
		this.tap(100L, this.pad, PadButton.A, "P2 puts it down");
		this.at(300L, "check it's there", () -> {
			ItemStack moved = Players.get(1).player().getInventory().getItem(Inventory.getSelectionSize());
			check("item-moved", moved.getCount() == Inventory.getSelectionSize(), "there are " + moved);
		});
		this.tap(100L, this.pad, PadButton.Y, "P2 sends it to the hotbar");
		this.at(200L, "check the empty hotbar slot was filled", () -> {
			Inventory inventory = Players.get(1).player().getInventory();
			check("quick-hotbar", inventory.getItem(Inventory.getSelectionSize()).isEmpty()
				&& inventory.getItem(Inventory.getSelectionSize() - 1).getCount() == Inventory.getSelectionSize(), "P2's last slot");
		});
		this.goToSlot("P2 goes back to the stack", slot -> isHotbar(slot, Inventory.getSelectionSize() - 1));
		this.tap(100L, this.pad, PadButton.Y, "P2 sends it back");
		this.goToSlot("P2 goes up again", slot -> slot.container instanceof Inventory && slot.getContainerSlot() == Inventory.getSelectionSize());
		this.tap(100L, this.pad, PadButton.A, "P2 takes it again");
		this.push(100L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, -1.0F, 1_200L, "and goes out of the inventory");
		this.at(100L, "check the buttons P2 is told", () -> checkHints("hints-outside", "throw", "throw_one", "close"));
		this.tap(100L, this.pad, PadButton.A, "P2 throws it");
		this.at(300L, "check it's gone", () -> {
			ItemStack left = Players.get(1).player().getInventory().getItem(Inventory.getSelectionSize());
			boolean carried = !Players.get(1).player().containerMenu.getCarried().isEmpty();
			check("item-thrown", left.isEmpty() && !carried, "there are " + left + ", in hand = " + carried);
		});
		this.tap(100L, this.pad, PadButton.B, "P2 closes it");
	}

	private void readingTheHints() {
		this.at(300L, "P2 high up, on stone", () -> {
			Harness.command("execute as " + Players.name(1) + " at @s run tp @s ~ 200 ~ 0 0");
			Harness.command("execute at " + Players.name(1) + " run fill ~-3 ~-1 ~-1 ~3 ~-1 ~6 stone");
		});
		this.at(700L, "check the buttons P2 is told", () -> checkHintsInWorld("hints-in-the-air", "inventory"));
		this.at(100L, "P2 looks down, with something to eat", () -> {
			// Nobody gets hungry in this world, and this can always be eaten.
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with minecraft:golden_apple");
			Harness.command("execute as " + Players.name(1) + " at @s run tp @s ~ ~ ~ 0 90");
		});
		this.at(500L, "check them again", () -> checkHintsInWorld("hints-on-a-block", "mine", "eat", "inventory"));
		this.capture(100L, "m07-hints");
		this.at(100L, "a crafting table below", () -> Harness.command("execute at " + Players.name(1) + " run setblock ~ ~-1 ~ minecraft:crafting_table"));
		this.at(500L, "check them on a crafting table", () -> checkHintsInWorld("hints-on-a-table", "mine", "open", "inventory"));
	}

	/** The same turn, over a pig, without and with the aim assist. */
	private void aiming() {
		this.at(100L, "a pig in front of P2", () -> {
			Harness.command("execute as " + Players.name(1) + " at @s run tp @s ~ ~ ~ 0 0");
			Harness.command("execute at " + Players.name(1) + " run summon minecraft:pig ~ ~0.8 ~5 {NoAI:1b,NoGravity:1b,Tags:[\"couchcraft\"]}");
		});
		this.turnOverPig("without aim assist", false);
		this.at(0L, "remember how far", () -> this.turnedFreely = turned());
		this.turnOverPig("with it", true);
		this.at(0L, "check it was slower", () -> check(
			"aim-assist", turned() > 0.0F && turned() < 0.75F * this.turnedFreely, String.format("%.1f degrees with it, %.1f without", turned(), this.turnedFreely)
		));
		this.at(100L, "the pig goes", () -> Harness.command("kill @e[tag=couchcraft]"));
	}

	private void turnOverPig(final String label, final boolean assisted) {
		this.at(500L, "P2 looks at it, " + label, () -> {
			ControlSettings controls = new ControlSettings();
			controls.aimAssist = assisted;
			Profiles.get().changeControls(Players.get(1).profile(), controls);
			Players.as(1, minecraft -> {
				minecraft.player.setYRot(0.0F);
				minecraft.player.setXRot(0.0F);
			});
		});
		this.push(200L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX, 0.45F, 150L, "P2 turns a bit");
		this.at(100L, "it settles", () -> {});
	}

	private static float turned() {
		return Players.get(1).player().getYRot();
	}

	// ---------------------------------------------------------------- helpers

	private void pullUse(final String label) {
		this.at(500L, label, () -> this.pad.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, true));
		this.at(120L, label + " (released)", () -> {
			this.pad.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, false);
			Harness.holdUntil("P2's screen", 10_000L, () -> Players.get(1).gui.screen() != null);
		});
	}

	private void goToSlot(final String label, final Predicate<Slot> which) {
		this.goTo(this.pad, 1, label, widgets -> widgets.stream().filter(widget -> widget instanceof SlotWidget one && which.test(one.slot())).findFirst());
	}

	/** Goes to the text box, clicks on it, and types with the key the cursor starts on. */
	private void writeIn(final String name, final Class<? extends AbstractWidget> box, final String capture) {
		this.goTo(this.pad, 1, "P2 goes to the text", widgets -> widgets.stream().filter(box::isInstance).findFirst());
		this.tap(100L, this.pad, PadButton.A, "P2 clicks on it");
		this.tap(100L, this.pad, PadButton.A, "P2 types the h");
		this.at(100L, "check it's there", () -> {
			boolean keys = Players.get(1).controller.menu().keyboard() != null;
			String text = Players.focusedText(1);
			check(name + "-keys", keys && text.endsWith("h"), "keys = " + keys + ", it says '" + text + "'");
		});
		this.capture(100L, capture);
	}

	private static Optional<SlotWidget> slotUnderCursor() {
		return Players.widgets(1).stream().filter(widget -> widget instanceof SlotWidget && Players.isUnderCursor(1, widget)).map(SlotWidget.class::cast).findFirst();
	}

	/** In its middle, give or take a pixel. */
	private static void checkOnASlot(final String name) {
		ScreenPosition cursor = Players.cursor(1);
		boolean middle = slotUnderCursor()
			.filter(slot -> Math.abs(slot.getX() + slot.getWidth() / 2 - cursor.x()) <= 1 && Math.abs(slot.getY() + slot.getHeight() / 2 - cursor.y()) <= 1)
			.isPresent();
		check(name, middle, "P2's cursor is at " + cursor + ", on a slot = " + slotUnderCursor().isPresent());
	}

	private static boolean isHotbar(final Slot slot, final int index) {
		return slot.container instanceof Inventory && slot.getContainerSlot() == index;
	}

	private static void checkHotbar(final String name, final int expected) {
		check(name, slotUnderCursor().filter(slot -> isHotbar(slot.slot(), expected)).isPresent(), "P2's cursor should be on slot " + expected + " of the hotbar");
	}

	/** There is one more if any mod has keys, and Iris does. */
	private static void checkHintsInWorld(final String name, final String... expected) {
		boolean mods = !ModKeys.of(Minecraft.getInstance().options.keyMappings).isEmpty();
		checkHints(name, mods ? Stream.concat(Stream.of(expected), Stream.of("mod_keys")).toArray(String[]::new) : expected);
	}

	private static void checkHints(final String name, final String... expected) {
		Players.as(1, minecraft -> {
			List<String> told = ButtonHints.of(minecraft, Players.get(1)).stream().map(hint -> hint.action().getString()).toList();
			List<String> wanted = Stream.of(expected).map(action -> Component.translatable("couchcraft.does." + action).getString()).toList();
			check(name, told.equals(wanted), "P2 is told " + told + " (expected " + wanted + ")");
		});
	}
}
