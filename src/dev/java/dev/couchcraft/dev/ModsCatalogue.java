package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.context.TwoPlayerLayout;
import dev.couchcraft.input.PadButton;
import java.util.Collection;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.sdl.SDLGamepad;

/** Both creative catalogues, then a guest looking up recipes. */
final class ModsCatalogue extends Steps {
	private final VirtualPad host;
	private final VirtualPad pad;
	private Item first = Items.AIR;
	private Screen inventory;
	private int cursorX;
	private Object category;
	private TwoPlayerLayout layout;
	private Collection<ItemStack> contents;
	private Collection<ItemStack> guestContents;

	ModsCatalogue(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		this.at(100L, "both in creative, side by side", () -> {
			this.layout = CouchConfig.get().twoPlayerLayout;
			Players.layOut(TwoPlayerLayout.SIDE_BY_SIDE);
			Harness.command("gamemode creative @a");
		});
		this.at(400L, "both open the catalogue", () -> {
			this.host.button(PadButton.Y, true);
			this.pad.button(PadButton.Y, true);
		});
		this.at(150L, "release both", () -> {
			this.host.button(PadButton.Y, false);
			this.pad.button(PadButton.Y, false);
		});
		this.at(300L, "check both", () -> {
			this.first = firstItem(0);
			check("both-creative", this.first != Items.AIR && firstItem(1) == this.first, "first item " + this.first);
			this.contents = CreativeModeTabs.searchTab().getDisplayItems();
			Players.as(1, minecraft -> this.guestContents = CreativeModeTabs.searchTab().getDisplayItems());
		});
		this.measure(100L, "both-catalogues", 4_000L);
		this.at(100L, "the catalogues stay built across ticks", () -> this.checkCatalogues("creative-cache"));
		this.tap(100L, this.pad, PadButton.RB, "P2 changes tab");
		this.at(200L, "only P2 changed", () -> check("creative-rb", firstItem(0) == this.first && firstItem(1) != this.first,
			"P1 " + firstItem(0) + ", P2 " + firstItem(1)));
		this.capture(100L, "two-catalogues");
		this.at(100L, "empty P2's hotbar", () -> Harness.command("clear " + Players.name(1)));
		this.tap(300L, this.pad, PadButton.Y, "P2 copies a stack to the hotbar");
		this.at(300L, "check the creative shortcut", () -> check("creative-hotbar", !Players.get(1).player().getInventory().getItem(0).isEmpty()
			&& Players.get(1).player().containerMenu.getCarried().isEmpty(), "P2 " + Players.get(1).player().getInventory().getItem(0)));
		this.tap(100L, this.pad, PadButton.LB, "P2 goes back");
		this.at(200L, "back to the first", () -> check("creative-lb", firstItem(1) == this.first, "P2 " + firstItem(1)));
		this.tap(100L, this.host, PadButton.B, "P1 closes the catalogue");
		this.at(300L, "P2 keeps browsing", () -> check("creative-close", Players.get(0).gui.screen() == null && firstItem(1) == this.first, "P2 " + firstItem(1)));
		this.tap(200L, this.host, PadButton.Y, "P1 opens the catalogue again while P2 is in it");
		this.tap(300L, this.host, PadButton.RB, "P1 changes tab");
		this.measure(200L, "reopened-catalogue", 3_000L);
		this.at(100L, "P1 and P2 can still browse independently", () -> {
			check("creative-reopen", firstItem(0) != Items.AIR && firstItem(0) != this.first && firstItem(1) == this.first, "P1 " + firstItem(0) + ", P2 " + firstItem(1));
			this.checkCatalogues("creative-reopen-cache");
		});
		this.tap(100L, this.host, PadButton.LB, "P1 returns to the first tab");
		this.tap(100L, this.host, PadButton.B, "P1 closes it again");
		if (FabricLoader.getInstance().isModLoaded("roughlyenoughitems")) {
			this.at(200L, "P2 opens REI", () -> Players.as(1, minecraft -> {
				this.inventory = minecraft.gui.screen();
				Object runtime = InsideMods.call(InsideMods.type("me.shedaniel.rei.impl.client.REIRuntimeImpl"), "getInstance");
				Object previous = InsideMods.call(runtime, "getPreviousScreen");
				check("rei-owner", previous == this.inventory, "REI remembers " + previous + ", P2 has " + this.inventory);
				Class<?> type = InsideMods.type("me.shedaniel.rei.api.client.view.ViewSearchBuilder");
				try {
					Object builder = type.getMethod("builder").invoke(null);
					type.getMethod("addAllCategories").invoke(builder);
					type.getMethod("open").invoke(builder);
				} catch (ReflectiveOperationException e) {
					throw new IllegalStateException(e);
				}
			}));
			this.at(400L, "only P2 sees recipes", () -> check("rei-open", Players.get(0).gui.screen() == null
				&& Players.get(1).gui.screen() != null && Players.get(1).gui.screen() != this.inventory, "P2 " + Players.get(1).gui.screen()));
			this.capture(100L, "guest-recipes");
			this.at(100L, "remember the recipe and cursor", () -> {
				this.cursorX = Players.cursor(1).x();
				this.category = InsideMods.call(Players.get(1).gui.screen(), "getCurrentCategory");
			});
			this.push(100L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.8F, 300L, "P2 moves over recipes");
			this.at(100L, "check the cursor moved", () -> check("rei-stick", Players.cursor(1).x() > this.cursorX, "P2 " + Players.cursor(1)));
			this.tap(100L, this.pad, PadButton.RB, "P2 changes recipe category");
			this.at(150L, "check the category", () -> check("rei-rb", InsideMods.call(Players.get(1).gui.screen(), "getCurrentCategory") != this.category,
				"started at " + this.category));
			this.tap(100L, this.pad, PadButton.LB, "P2 goes back a category");
			this.at(150L, "check the original category", () -> check("rei-lb", InsideMods.call(Players.get(1).gui.screen(), "getCurrentCategory") == this.category,
				"started at " + this.category));
			this.tap(100L, this.pad, PadButton.B, "P2 returns from recipes");
			this.at(250L, "check P2's inventory", () -> check("rei-return", Players.get(1).gui.screen() == this.inventory, "P2 " + Players.get(1).gui.screen()));
		}

		this.tap(100L, this.pad, PadButton.B, "P2 closes the catalogue");
		this.at(100L, "restore the layout", () -> Players.layOut(this.layout));
	}

	private void checkCatalogues(final String name) {
		boolean same = this.contents == CreativeModeTabs.searchTab().getDisplayItems()
			&& Players.is(1, minecraft -> this.guestContents == CreativeModeTabs.searchTab().getDisplayItems());
		check(name, same && this.contents != this.guestContents && !this.guestContents.isEmpty(),
			"search catalogues with " + this.contents.size() + " and " + this.guestContents.size() + " items");
	}

	private static Item firstItem(final int slot) {
		return Players.get(slot).gui.screen() instanceof CreativeModeInventoryScreen screen ? screen.getMenu().getSlot(0).getItem().getItem() : Items.AIR;
	}
}
