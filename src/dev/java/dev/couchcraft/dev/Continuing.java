package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.config.SharedWorld;
import dev.couchcraft.gui.ContinueButton;
import dev.couchcraft.gui.WhoPlaysScreen;
import dev.couchcraft.input.PadButton;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.EditWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** A look at the menu to create a world, and back to the last one, with another controller waiting to come in. */
final class Continuing extends AtTheTitle {
	private static final String SHARED = "couchcraft.worlds.shared";

	Continuing(final VirtualPad host, final VirtualPad guest) {
		super(host);
		this.then(Continuing::checkCursor);
		this.press(says("menu.singleplayer"));
		this.waitFor(SelectWorldScreen.class, 500L);
		this.press(says("selectWorld.create"));
		this.waitFor(CreateWorldScreen.class, 500L);
		this.press(EditBox.class::isInstance);
		this.tap(host, PadButton.A);
		this.then(Continuing::checkName);
		this.tap(host, PadButton.B);
		this.shareNew(host);
		this.tap(host, PadButton.B);
		this.waitFor(SelectWorldScreen.class, 300L);
		this.shareOld(host);
		this.tap(host, PadButton.B);
		this.waitFor(TitleScreen.class, 1_000L);
		this.tap(guest, PadButton.START);
		this.press(ContinueButton.class::isInstance);
	}

	/** A shared world asks who plays from the first time, whatever the settings say. Nobody goes on to create it. */
	private void shareNew(final VirtualPad host) {
		this.press(is(SHARED, false));
		this.then(() -> Capture.request("r01c-new-shared-world"));
		this.press(says("selectWorld.create"));
		this.waitFor(WhoPlaysScreen.class, 500L);
		this.tap(host, PadButton.B);
		this.waitFor(CreateWorldScreen.class, 300L);
		this.goTo(is(SHARED, true));
	}

	/** The one this script plays in, which ends as it was. */
	private void shareOld(final VirtualPad host) {
		this.then(Continuing::selectNewest);
		this.press(says("selectWorld.edit"));
		this.waitFor(EditWorldScreen.class, 500L);
		this.press(is(SHARED, false));
		this.then(() -> checkMark("shared-from-the-menu", true));
		this.then(() -> Capture.request("r01d-edit-world"));
		this.press(is(SHARED, true));
		this.then(() -> checkMark("no-longer-shared", false));
		this.tap(host, PadButton.B);
		this.waitFor(SelectWorldScreen.class, 500L);
	}

	/** With the stick a world is chosen from the list, which has no buttons for a script to look for. */
	private static void selectNewest() {
		newestInList().ifPresent(world -> worlds().setSelected(world));
	}

	private static Optional<WorldSelectionList.WorldListEntry> newestInList() {
		return worlds().children().stream().filter(WorldSelectionList.WorldListEntry.class::isInstance).map(WorldSelectionList.WorldListEntry.class::cast).findFirst();
	}

	private static WorldSelectionList worlds() {
		return Minecraft.getInstance().gui.screen().children().stream().filter(WorldSelectionList.class::isInstance).map(WorldSelectionList.class::cast).findFirst().orElseThrow();
	}

	private static void checkMark(final String name, final boolean expected) {
		boolean marked = SharedWorld.isMarked(Minecraft.getInstance().getLevelSource().getLevelPath(System.getProperty("couchcraft.devWorld")));
		check(name, marked == expected, "the world asks who plays = " + marked);
	}

	private static void checkCursor() {
		boolean onIt = Players.widgets(0).stream().anyMatch(widget -> widget instanceof ContinueButton && Players.isUnderCursor(0, widget));
		check("title-cursor", onIt, "P1's cursor starts on '" + Players.textUnderCursor(0) + "'");
		Capture.request("r01-title");
	}

	/** The keys are up, and the cursor started on the h. */
	private static void checkName() {
		boolean keys = Players.get(0).controller.menu().keyboard() != null;
		String name = Minecraft.getInstance().gui.screen().getCurrentFocusPath().leafComponent() instanceof EditBox box ? box.getValue() : "";
		check("world-name-keys", keys && name.endsWith("h"), "keys = " + keys + ", the world is called '" + name + "'");
		Capture.request("r01b-new-world");
	}

	private static Predicate<AbstractWidget> is(final String key, final boolean on) {
		String text = CommonComponents.optionStatus(Component.translatable(key), on).getString();
		return widget -> widget.getMessage().getString().equals(text);
	}

	private static Predicate<AbstractWidget> says(final String key) {
		return widget -> widget.getMessage().getString().equals(Component.translatable(key).getString());
	}
}
