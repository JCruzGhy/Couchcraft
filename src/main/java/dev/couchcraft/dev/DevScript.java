package dev.couchcraft.dev;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.function.BooleanSupplier;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Timed steps that may only act on one server. The steps build, kill and change rules, so when that server is gone (someone
 * quit halfway and opened another world) the rest never run.
 */
final class DevScript {
	private static final Logger LOGGER = LogUtils.getLogger();

	private List<Step> steps = List.of();
	/** Null when no script is running. */
	private @Nullable Object server;
	private int next;
	private long startedAt;
	private @Nullable Wait wait;

	record Step(long atMillis, String label, Runnable action) {
	}

	private record Wait(String label, long since, long timeoutMillis, BooleanSupplier condition) {
	}

	void start(final List<Step> steps, final Object server, final long now) {
		this.steps = List.copyOf(steps);
		this.server = server;
		this.next = 0;
		this.startedAt = now;
		this.wait = null;
	}

	void stop() {
		this.server = null;
		this.wait = null;
	}

	boolean isRunning() {
		return this.server != null;
	}

	boolean isRunningOn(final @Nullable Object server) {
		return this.server != null && this.server == server;
	}

	/** Pauses the script until the condition holds, or the timeout passes, which is a failed check. */
	void waitUntil(final String label, final long timeoutMillis, final BooleanSupplier condition, final long now) {
		this.wait = new Wait(label, now, timeoutMillis, condition);
	}

	/**
	 * Runs the next step if it is due. One at most: after a stall, a pad press and its release must still reach the pad poll in
	 * separate frames.
	 *
	 * @param current the server the game is on now, if any
	 */
	void tick(final @Nullable Object current, final long now) {
		if (!this.isRunningOn(current)) {
			DevChecks.fail("script-world", "the test world was closed, so " + (this.steps.size() - this.next) + " steps did not run", null);
			this.stop();
			return;
		}

		if (this.wait != null) {
			if (!isOver(this.wait, now)) {
				return;
			}

			this.wait = null;
			this.continueFrom(this.steps.get(this.next - 1), now);
		}

		if (this.next == this.steps.size()) {
			this.stop();
		} else if (now - this.startedAt >= this.steps.get(this.next).atMillis()) {
			this.run(this.steps.get(this.next++), now);
		}
	}

	private void run(final Step step, final long now) {
		LOGGER.info("[Couchcraft/dev] t={}s {}", step.atMillis() / 1000, step.label());
		this.continueFrom(step, now);
		try {
			step.action().run();
		} catch (RuntimeException e) {
			DevChecks.fail("step", "'" + step.label() + "' threw", e);
		}
	}

	/** A late step pushes the later ones back, so a check still gets its full delay after the action before it. */
	private void continueFrom(final Step step, final long now) {
		this.startedAt = now - step.atMillis();
	}

	private static boolean isOver(final Wait wait, final long now) {
		long waited = now - wait.since;
		try {
			if (wait.condition.getAsBoolean()) {
				LOGGER.info("[Couchcraft/dev] Ready after {} ms: {}", waited, wait.label);
				return true;
			}
		} catch (RuntimeException e) {
			// The player it waits on may have left. That fails this wait; the script goes on.
			DevChecks.fail("wait", "'" + wait.label + "' threw after " + waited + " ms", e);
			return true;
		}

		if (waited < wait.timeoutMillis) {
			return false;
		}

		DevChecks.fail("wait", "'" + wait.label + "' timed out after " + waited + " ms", null);
		return true;
	}
}
