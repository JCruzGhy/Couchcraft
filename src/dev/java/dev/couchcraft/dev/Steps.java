package dev.couchcraft.dev;

import dev.couchcraft.input.PadButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

/** Part of a script, written as steps that each wait for some time after the one before. */
abstract class Steps {
	/** Long enough for the game to see a press at any frame rate worth testing. */
	private static final long PRESS_MILLIS = 100L;
	private static final long REACH_TIMEOUT_MILLIS = 15_000L;
	/** With shaders, four players joining take a while. */
	private static final long JOIN_TIMEOUT_MILLIS = 120_000L;

	private final List<Script.Step> steps = new ArrayList<>();
	private long time;

	abstract void write();

	/** Adds everything {@code part} does. */
	final void include(final Steps part) {
		part.write();
		part.steps.forEach(step -> this.steps.add(new Script.Step(this.time + step.atMillis(), step.label(), step.action())));
		this.time += part.time;
	}

	final List<Script.Step> written() {
		return this.steps;
	}

	/** @param delay milliseconds since the step before */
	final void at(final long delay, final String label, final Runnable action) {
		this.time += delay;
		this.steps.add(new Script.Step(this.time, label, action));
	}

	final void padForHost(final VirtualPad pad) {
		this.at(300L, "a pad for P1", pad::connect);
		this.tap(300L, pad, PadButton.BACK, "P1 claims the pad");
	}

	/** Until that many are in the world, with no menus open. */
	final void waitForPlayers(final int count) {
		this.at(100L, "wait for " + count + " players", () -> Harness.holdUntil(count + " players in the world", JOIN_TIMEOUT_MILLIS, () -> Players.areIn(count)));
	}

	/** Presses a button and lets go. */
	final void tap(final long delay, final VirtualPad pad, final PadButton button, final String label) {
		this.at(delay, label, () -> pad.button(button, true));
		this.at(PRESS_MILLIS, label + " (released)", () -> pad.button(button, false));
	}

	/** Takes the cursor of the player in {@code slot} there with the D-pad. */
	final void goTo(final VirtualPad pad, final int slot, final String label, final Function<List<AbstractWidget>, Optional<AbstractWidget>> choice) {
		this.at(100L, label, () -> {
			Pilot pilot = new Pilot(pad, slot, choice);
			Harness.holdUntil(label, REACH_TIMEOUT_MILLIS, pilot::hasArrived);
		});
	}

	/** To the first thing that says that. */
	final void goTo(final VirtualPad pad, final int slot, final Component text) {
		this.goTo(pad, slot, text, 0);
	}

	private void goTo(final VirtualPad pad, final int slot, final Component text, final int index) {
		String wanted = text.getString();
		this.goTo(pad, slot, Players.tag(slot) + " goes to '" + wanted + "'", widgets ->
			widgets.stream().filter(widget -> widget.getMessage().getString().equals(wanted)).skip(index).findFirst());
	}

	/** Goes to the first thing that says that, and presses A on it. */
	final void press(final VirtualPad pad, final int slot, final Component text) {
		this.press(pad, slot, text, 0);
	}

	/** @param index which one, if there are several that say the same */
	final void press(final VirtualPad pad, final int slot, final Component text, final int index) {
		this.goTo(pad, slot, text, index);
		this.tap(50L, pad, PadButton.A, Players.tag(slot) + " presses A on it");
	}

	/** With the keys on screen, one by one. */
	final void type(final VirtualPad pad, final int slot, final String... keys) {
		for (String key : keys) {
			this.press(pad, slot, Component.literal(key));
		}
	}

	/** Pushes a stick's axis for some time. */
	final void push(final long delay, final VirtualPad pad, final int axis, final float value, final long millis, final String label) {
		this.at(delay, label, () -> pad.axis(axis, value));
		this.at(millis, label + " (released)", () -> pad.axis(axis, 0.0F));
	}

	final void capture(final long delay, final String name) {
		this.at(delay, "capture " + name, () -> Capture.request(name));
	}

	/** Measures the frame rate for some time. */
	final void measure(final long delay, final String name, final long millis) {
		this.at(delay, "measure " + name, () -> FrameTimes.begin(name));
		this.at(millis, "measured " + name, FrameTimes::end);
	}
}
