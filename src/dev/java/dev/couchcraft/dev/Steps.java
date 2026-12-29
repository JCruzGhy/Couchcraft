package dev.couchcraft.dev;

import dev.couchcraft.input.PadButton;
import java.util.ArrayList;
import java.util.List;

/** Part of a script, written as steps that each wait for some time after the one before. */
abstract class Steps {
	/** Long enough for the game to see a press at any frame rate worth testing. */
	private static final long PRESS_MILLIS = 200L;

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

	/** Presses a button and lets go. */
	final void tap(final long delay, final VirtualPad pad, final PadButton button, final String label) {
		this.at(delay, label, () -> pad.button(button, true));
		this.at(PRESS_MILLIS, label + " (released)", () -> pad.button(button, false));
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
