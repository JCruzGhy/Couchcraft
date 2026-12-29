package dev.couchcraft.dev;

import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.gui.CouchScreen;
import dev.couchcraft.gui.ScreenSelectScreen;

/** Moving players between screens: only the viewports change hands; everyone keeps their slot, color and inputs. */
final class GameplayScreens extends Steps {
	private final Viewports viewports = new Viewports();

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
		this.at(300L, "P1 opens the Couch Co-op screen", () -> Players.openScreen(0, new CouchScreen(null)));
		this.capture(1_500L, "g01c-couch-screen-swapped");
		this.at(300L, "P1 looks at the choices", () -> Players.openScreen(0, new ScreenSelectScreen(Players.get(0).gui.screen(), Players.get(0))));
		this.capture(1_500L, "g01d-screen-select");
		this.at(100L, "check nothing moved yet", () -> this.viewports.check("choosing-changes-nothing", 0, 3));
		this.at(300L, "P1 closes it", () -> Players.openScreen(0, null));
		this.at(300L, "P1 moves back to the top left", () -> ScreenLayout.move(Players.get(0), 0));
		this.at(1_500L, "check the layout is back", () -> Players.forEach(slot -> this.viewports.check("swap-back-" + Players.tag(slot), slot, slot)));
	}
}
