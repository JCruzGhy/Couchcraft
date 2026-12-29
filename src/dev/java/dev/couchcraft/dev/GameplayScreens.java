package dev.couchcraft.dev;

import dev.couchcraft.context.PadOwners;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.context.ScreenPart;
import dev.couchcraft.input.PadButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Moving players between screens: only the viewports change hands; everyone keeps their slot, color and inputs. */
final class GameplayScreens extends Steps {
	private final Viewports viewports = new Viewports();
	private final VirtualPad host = new VirtualPad("Virtual Pad B");

	@Override
	void write() {
		this.at(300L, "P1 moves to the bottom right", () -> {
			this.viewports.remember();
			ScreenLayout.move(Players.get(0), 3);
		});
		this.capture(1_500L, "g01b-4p-p1-p4-swapped");
		this.at(100L, "check who has what", () -> {
			this.viewports.check("swap-P1", 0, 3);
			this.viewports.check("swap-P4", 3, 0);
			this.viewports.check("swap-P2-stays", 1, 1);
			this.viewports.check("swap-P3-stays", 2, 2);
		});
		this.at(300L, "a pad for P1", this.host::attach);
		this.tap(1_000L, this.host, PadButton.BACK, "it presses BACK (P1 plays with it)");
		this.tap(500L, this.host, PadButton.START, "P1 pauses");
		this.press(this.host, 0, Component.translatable("couchcraft.menu.open"));
		this.capture(1_000L, "g01c-couch-screen-swapped");
		this.press(this.host, 0, CommonComponents.optionNameValue(Component.translatable("couchcraft.settings.screen"), ScreenPart.BOTTOM_RIGHT.label()));
		this.capture(1_000L, "g01d-screen-select");
		this.at(100L, "check nothing moved yet", () -> this.viewports.check("choosing-changes-nothing", 0, 3));
		for (int menu = 1; menu <= 3; menu++) {
			this.tap(200L, this.host, PadButton.B, "P1 goes back");
		}

		this.at(300L, "check P1 is in the world", () -> {
			Players.checkNoScreen("p1-back-in-the-world", 0);
			PadOwners.assign(Players.get(0), null);
			this.host.detach();
		});
		this.at(300L, "P1 moves back to the top left", () -> ScreenLayout.move(Players.get(0), 0));
		this.at(1_500L, "check the layout is back", () -> Players.forEach(slot -> this.viewports.check("swap-back-" + Players.tag(slot), slot, slot)));
	}
}
