package dev.couchcraft.dev;

import dev.couchcraft.input.PadButton;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.util.Util;

/**
 * From the title screen back into a world, with P1's controller. A script needs a world to run in, and here there is none, so this goes
 * on frame by frame.
 */
abstract class AtTheTitle implements Runnable {
	private static final long TIMEOUT_MILLIS = 20_000L;
	private static final long PRESS_MILLIS = 100L;

	private final VirtualPad host;
	private final List<BooleanSupplier> stages = new ArrayList<>();
	private int stage;
	private long stageSince = Util.getMillis();

	/** @param host whose A left the world, and is still down */
	AtTheTitle(final VirtualPad host) {
		this.host = host;
		this.waitFor(TitleScreen.class, 1_500L);
		this.stage(() -> {
			host.button(PadButton.A, false);
			return this.elapsed(300L);
		});
	}

	/** Every frame until the world is open. */
	@Override
	public final void run() {
		if (this.stage == this.stages.size()) {
			return;
		}

		if (this.stages.get(this.stage).getAsBoolean()) {
			this.stage++;
			this.stageSince = Util.getMillis();
		} else if (this.elapsed(TIMEOUT_MILLIS)) {
			Checks.fail("title", "stage " + this.stage + " at the title screen never ended", null);
			this.stage = this.stages.size();
		}
	}

	private boolean elapsed(final long millis) {
		return Util.getMillis() - this.stageSince >= millis;
	}

	/** @param stage asked every frame, until it says that it has ended */
	private void stage(final BooleanSupplier stage) {
		this.stages.add(stage);
	}

	/** Something that takes no time, like a check. */
	final void then(final Runnable action) {
		this.stage(() -> {
			action.run();
			return true;
		});
	}

	final void waitFor(final Class<? extends Screen> screen, final long millis) {
		this.stage(() -> screen.isInstance(Minecraft.getInstance().gui.screen()) && this.elapsed(millis));
	}

	final void tap(final VirtualPad pad, final PadButton button) {
		this.stage(() -> {
			pad.button(button, !this.elapsed(PRESS_MILLIS));
			return this.elapsed(2L * PRESS_MILLIS);
		});
	}

	final void goTo(final Predicate<AbstractWidget> which) {
		this.stage(new Pilot(this.host, 0, widgets -> widgets.stream().filter(which).findFirst())::hasArrived);
	}

	final void press(final Predicate<AbstractWidget> which) {
		this.goTo(which);
		this.tap(this.host, PadButton.A);
	}
}
