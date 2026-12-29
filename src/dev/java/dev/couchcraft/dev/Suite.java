package dev.couchcraft.dev;

import java.util.List;

/** A whole script, from opening the world to closing the game. */
abstract class Suite extends Steps {
	private static final long CAPTURES_TIMEOUT_MILLIS = 30_000L;

	static Suite fromProperties() {
		String name = System.getProperty("couchcraft.devSuite", "session");
		return switch (name) {
			case "session" -> new SessionSuite();
			case "controllers" -> new ControllersSuite();
			case "gameplay" -> new GameplaySuite();
			case "shaders" -> new ShadersSuite();
			default -> throw new IllegalArgumentException("No suite called " + name);
		};
	}

	/** Whether it builds the {@link Arena}, which needs a world made for that. */
	abstract boolean usesArena();

	final List<Script.Step> steps() {
		this.write();
		this.at(0L, "wait for the captures", () -> Harness.holdUntil("captures written", CAPTURES_TIMEOUT_MILLIS, Capture::isIdle));
		return this.written();
	}
}
