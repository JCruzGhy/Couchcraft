package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.gui.ContinueButton;
import dev.couchcraft.input.PadButton;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

/**
 * From the title screen back to the last world, with P1's controller and another one waiting to come in. A script needs a world to run
 * in, and here there is none, so this goes on frame by frame.
 */
final class Continuing implements Runnable {
	private static final long TIMEOUT_MILLIS = 20_000L;
	private static final long PRESS_MILLIS = 100L;

	private final VirtualPad host;
	private final List<BooleanSupplier> stages;
	private int stage;
	private long stageSince = Util.getMillis();

	Continuing(final VirtualPad host, final VirtualPad guest) {
		this.host = host;
		this.stages = List.of(
			() -> Minecraft.getInstance().gui.screen() instanceof TitleScreen && this.elapsed(1_500L),
			() -> this.letGo(PadButton.A),
			this::isOnContinue,
			this.goTo(widget -> says(widget, "menu.singleplayer")),
			() -> this.tap(host, PadButton.A),
			() -> Minecraft.getInstance().gui.screen() instanceof SelectWorldScreen && this.elapsed(500L),
			this.goTo(widget -> says(widget, "selectWorld.create")),
			() -> this.tap(host, PadButton.A),
			() -> Minecraft.getInstance().gui.screen() instanceof CreateWorldScreen && this.elapsed(500L),
			this.goTo(EditBox.class::isInstance),
			() -> this.tap(host, PadButton.A),
			() -> this.tap(host, PadButton.A),
			this::hasWrittenAName,
			() -> this.tap(host, PadButton.B),
			() -> this.tap(host, PadButton.B),
			() -> Minecraft.getInstance().gui.screen() instanceof SelectWorldScreen && this.elapsed(300L),
			() -> this.tap(host, PadButton.B),
			() -> Minecraft.getInstance().gui.screen() instanceof TitleScreen && this.elapsed(1_000L),
			() -> this.tap(guest, PadButton.START),
			this.goTo(ContinueButton.class::isInstance),
			() -> this.tap(host, PadButton.A)
		);
	}

	/** Every frame until the world is open. */
	@Override
	public void run() {
		if (this.stage == this.stages.size()) {
			return;
		}

		if (this.stages.get(this.stage).getAsBoolean()) {
			this.stage++;
			this.stageSince = Util.getMillis();
		} else if (this.elapsed(TIMEOUT_MILLIS)) {
			Checks.fail("continuing", "stage " + this.stage + " at the title screen never ended", null);
			this.stage = this.stages.size();
		}
	}

	private boolean elapsed(final long millis) {
		return Util.getMillis() - this.stageSince >= millis;
	}

	/** Of the button that left the world. */
	private boolean letGo(final PadButton button) {
		this.host.button(button, false);
		return this.elapsed(300L);
	}

	private boolean tap(final VirtualPad pad, final PadButton button) {
		pad.button(button, !this.elapsed(PRESS_MILLIS));
		return this.elapsed(2L * PRESS_MILLIS);
	}

	private boolean isOnContinue() {
		boolean onIt = Players.widgets(0).stream().anyMatch(widget -> widget instanceof ContinueButton && Players.isUnderCursor(0, widget));
		check("title-cursor", onIt, "P1's cursor starts on '" + Players.textUnderCursor(0) + "'");
		Capture.request("r01-title");
		return true;
	}

	/** The keys are up, and the cursor started on the h. */
	private boolean hasWrittenAName() {
		boolean keys = Players.get(0).controller.menu().keyboard() != null;
		String name = Minecraft.getInstance().gui.screen().getCurrentFocusPath().leafComponent() instanceof EditBox box ? box.getValue() : "";
		check("world-name-keys", keys && name.endsWith("h"), "keys = " + keys + ", the world is called '" + name + "'");
		Capture.request("r01b-new-world");
		return true;
	}

	private static boolean says(final AbstractWidget widget, final String key) {
		return widget.getMessage().getString().equals(Component.translatable(key).getString());
	}

	private BooleanSupplier goTo(final Predicate<AbstractWidget> which) {
		return new Pilot(this.host, 0, widgets -> widgets.stream().filter(which).findFirst())::hasArrived;
	}
}
