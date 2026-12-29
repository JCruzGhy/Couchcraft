package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.gui.ContinueButton;
import dev.couchcraft.input.PadButton;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

/**
 * From the title screen back to the last world, with a controller for P1 and another one waiting to come in. A script needs a world
 * to run in, and here there is none, so this goes on frame by frame.
 */
final class Continuing implements Runnable {
	private static final long TIMEOUT_MILLIS = 20_000L;
	private static final long PRESS_MILLIS = 100L;

	private final VirtualPad host;
	private final VirtualPad guest;
	private final List<BooleanSupplier> stages;
	private int stage;
	private long stageSince = Util.getMillis();
	private @Nullable Pilot pilot;

	Continuing(final VirtualPad host, final VirtualPad guest) {
		this.host = host;
		this.guest = guest;
		this.stages = List.of(
			() -> Minecraft.getInstance().gui.screen() instanceof TitleScreen && this.elapsed(1_500L),
			() -> this.tap(host, PadButton.A),
			() -> Players.get(0).pad != null && this.elapsed(1_000L),
			this::isOnContinue,
			() -> this.tap(guest, PadButton.START),
			this::goToContinue,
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

	private boolean tap(final VirtualPad pad, final PadButton button) {
		pad.button(button, !this.elapsed(PRESS_MILLIS));
		return this.elapsed(2L * PRESS_MILLIS);
	}

	private boolean isOnContinue() {
		boolean onIt = Players.widgets(0).stream().anyMatch(widget -> widget instanceof ContinueButton && Players.isUnderCursor(0, widget));
		check("title-cursor", onIt, "P1's cursor starts on '" + Players.textUnderCursor(0) + "'");
		Capture.request("09a-title");
		return true;
	}

	private boolean goToContinue() {
		if (this.pilot == null) {
			this.pilot = new Pilot(this.host, 0, widgets -> widgets.stream().filter(ContinueButton.class::isInstance).map(AbstractWidget.class::cast).findFirst());
		}

		return this.pilot.hasArrived();
	}
}
