package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.gui.CraftScreen;
import dev.couchcraft.input.PadButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.lwjgl.sdl.SDLGamepad;

/** Making things from the list, from the first logs to a pickaxe, without touching a slot. */
final class CraftingSuite extends Suite {
	private final VirtualPad pad = new VirtualPad("Virtual Pad A").withStick();

	@Override
	void write() {
		this.join(this.pad);
		this.withoutATable();
		this.atATable();
		this.changingCategory();
		this.goingToTheSlots();
	}

	private void withoutATable() {
		this.at(300L, "P2 in survival with six logs", () -> {
			Harness.command("gamemode survival " + Players.name(1));
			Harness.command("clear " + Players.name(1));
			Harness.command("recipe take " + Players.name(1) + " *");
			// Everyone knows this one from the start.
			Harness.command("recipe give " + Players.name(1) + " minecraft:crafting_table");
			Harness.command("give " + Players.name(1) + " minecraft:oak_log 6");
		});
		this.tap(700L, this.pad, PadButton.DPAD_LEFT, "P2 opens the list");
		this.at(500L, "check it's the list", () -> checkList("craft-button"));
		this.capture(100L, "f01-first-logs");
		this.press(this.pad, 1, name(Items.OAK_PLANKS));
		this.at(300L, "check there are planks", () -> checkCount("makes-one", Items.OAK_PLANKS, 4));
		this.at(0L, "check the cursor hasn't moved", () -> {
			String on = Players.textUnderCursor(1);
			String planks = name(Items.OAK_PLANKS).getString();
			check("cursor-stays", on.equals(planks), "P2's cursor is on '" + on + "'");
		});
		this.tap(100L, this.pad, PadButton.X, "P2 presses X on them");
		this.at(300L, "check there are no logs left", () -> {
			checkCount("makes-all", Items.OAK_PLANKS, 24);
			checkCount("uses-everything", Items.OAK_LOG, 0);
		});
		this.at(100L, "forget how to make sticks", () -> Harness.command("recipe take " + Players.name(1) + " minecraft:stick"));
		this.at(100L, "wait for the stick to disappear", () -> Harness.holdUntil("recipe removed", 5_000L, () -> !hasStick()));
		this.at(100L, "learn to make sticks from bamboo", () ->
			Harness.command("recipe give " + Players.name(1) + " minecraft:stick_from_bamboo_item"));
		this.at(100L, "wait for the stick to return", () -> Harness.holdUntil("recipe added", 5_000L, CraftingSuite::hasStick));
		this.at(100L, "also learn to use planks", () -> Harness.command("recipe give " + Players.name(1) + " minecraft:stick"));
		this.press(this.pad, 1, name(Items.STICK));
		this.press(this.pad, 1, name(Items.CRAFTING_TABLE));
		this.at(300L, "check there is a table", () -> checkCount("makes-a-table", Items.CRAFTING_TABLE, 1));
		this.capture(100L, "f02-first-table");
		this.tap(100L, this.pad, PadButton.B, "P2 closes the list");
		this.at(300L, "check nothing was left behind", () -> {
			Players.checkNoScreen("craft-closes", 1);
			checkCount("planks-left", Items.OAK_PLANKS, 18);
			checkCount("sticks", Items.STICK, 4);
		});
	}

	private static boolean hasStick() {
		String stick = name(Items.STICK).getString();
		return Players.widgets(1).stream().anyMatch(widget -> widget.getMessage().getString().equals(stick));
	}

	private void atATable() {
		this.at(100L, "P2 looks at a table", () -> {
			Harness.command("execute as " + Players.name(1) + " at @s run tp @s ~ ~ ~ 0 90");
			Harness.command("execute at " + Players.name(1) + " run fill ~-1 ~ ~-1 ~1 ~2 ~1 air");
			Harness.command("execute at " + Players.name(1) + " run setblock ~ ~-1 ~ crafting_table");
			Harness.command("give " + Players.name(1) + " minecraft:cobblestone 3");
		});
		this.openTable();
		this.at(300L, "check it's the list", () -> checkList("table-opens-list"));
		this.press(this.pad, 1, name(Items.STONE_PICKAXE));
		this.capture(300L, "f03-pickaxe");
		this.at(0L, "check there is a pickaxe", () -> {
			checkCount("makes-a-pickaxe", Items.STONE_PICKAXE, 1);
			checkCount("takes-the-stone", Items.COBBLESTONE, 0);
		});
		this.tap(100L, this.pad, PadButton.A, "P2 presses A again, without stone");
		this.at(300L, "check there is still one", () -> checkCount("needs-enough", Items.STONE_PICKAXE, 1));
	}

	private void changingCategory() {
		this.at(100L, "P2 knows every recipe", () -> Harness.command("recipe give " + Players.name(1) + " *"));
		this.tap(700L, this.pad, PadButton.RB, "P2 presses RB");
		this.at(300L, "check the cursor is on something to make", () -> check(
			"tab-cursor", Players.get(1).gui.screen() instanceof CraftScreen list && list.pointed().isPresent(), "P2's cursor is on '" + Players.textUnderCursor(1) + "'"
		));
		this.capture(100L, "f04-tools");
		this.press(this.pad, 1, name(Items.DIAMOND_PICKAXE));
		this.capture(100L, "f05-missing-diamonds");
		this.tap(100L, this.pad, PadButton.LB, "P2 presses LB");
	}

	private void goingToTheSlots() {
		this.press(this.pad, 1, Component.translatable("couchcraft.craft.by_hand"));
		this.at(300L, "check they are the slots", () ->
			check("by-hand", Players.get(1).gui.screen() instanceof CraftingScreen, "P2 screen " + Players.get(1).gui.screen()));
		this.tap(100L, this.pad, PadButton.B, "P2 closes them");
		this.tap(300L, this.pad, PadButton.DPAD_LEFT, "P2 opens the list again");
		this.press(this.pad, 1, Component.translatable("couchcraft.craft.by_hand"));
		this.at(300L, "check it's the inventory", () ->
			check("inventory-by-hand", Players.get(1).gui.screen() instanceof InventoryScreen, "P2 screen " + Players.get(1).gui.screen()));
		this.tap(100L, this.pad, PadButton.B, "P2 closes it");
	}

	private void openTable() {
		this.at(700L, "P2 pulls LT (use)", () -> this.pad.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, true));
		this.at(120L, "wait for the table", () -> {
			this.pad.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, false);
			Harness.holdUntil("P2's table", 10_000L, () -> Players.get(1).gui.screen() != null);
		});
	}

	private static void checkList(final String name) {
		Screen screen = Players.get(1).gui.screen();
		check(name, screen instanceof CraftScreen, "P2 screen " + screen);
	}

	private static Component name(final Item item) {
		return item.getDefaultInstance().getHoverName();
	}

	private static void checkCount(final String name, final Item item, final int expected) {
		int count = Players.get(1).player().getInventory().countItem(item);
		check(name, count == expected, "P2 has " + count + " of " + name(item).getString() + " (expected " + expected + ")");
	}
}
