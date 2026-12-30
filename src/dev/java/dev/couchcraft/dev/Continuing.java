package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.gui.ContinueButton;
import dev.couchcraft.input.PadButton;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;

/** A look at the menu to create a world, and back to the last one, with another controller waiting to come in. */
final class Continuing extends AtTheTitle {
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
		this.tap(host, PadButton.B);
		this.waitFor(SelectWorldScreen.class, 300L);
		this.tap(host, PadButton.B);
		this.waitFor(TitleScreen.class, 1_000L);
		this.tap(guest, PadButton.START);
		this.press(ContinueButton.class::isInstance);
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

	private static Predicate<AbstractWidget> says(final String key) {
		return widget -> widget.getMessage().getString().equals(Component.translatable(key).getString());
	}
}
