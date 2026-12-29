package dev.couchcraft.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DevScriptTest {
	private static final Object TEST_WORLD = new Object();
	private static final Object ANOTHER_WORLD = new Object();

	private final DevScript script = new DevScript();
	private final List<String> ran = new ArrayList<>();
	private boolean ready;

	@BeforeEach
	void start() {
		this.script.start(List.of(this.step(100L, "first"), this.step(200L, "second"), this.step(300L, "third")), TEST_WORLD, 0L);
	}

	private DevScript.Step step(final long atMillis, final String label) {
		return new DevScript.Step(atMillis, label, () -> this.ran.add(label));
	}

	@Test
	void stepsRunWhenTheyAreDue() {
		this.script.tick(TEST_WORLD, 99L);
		assertEquals(List.of(), this.ran);

		this.script.tick(TEST_WORLD, 100L);
		assertEquals(List.of("first"), this.ran);
	}

	@Test
	void nothingRunsInAnotherWorld() {
		this.script.tick(TEST_WORLD, 100L);
		this.script.tick(ANOTHER_WORLD, 10_000L);
		this.script.tick(ANOTHER_WORLD, 20_000L);

		assertEquals(List.of("first"), this.ran);
		assertFalse(this.script.isRunning());
	}

	@Test
	void leavingTheWorldEndsTheScriptForGood() {
		this.script.tick(TEST_WORLD, 100L);
		this.script.tick(null, 200L);
		this.script.tick(TEST_WORLD, 10_000L);

		assertEquals(List.of("first"), this.ran);
	}

	@Test
	void aLateStepPushesTheOthersBack() {
		this.script.tick(TEST_WORLD, 1_000L);
		this.script.tick(TEST_WORLD, 1_050L);
		assertEquals(List.of("first"), this.ran);

		this.script.tick(TEST_WORLD, 1_100L);
		assertEquals(List.of("first", "second"), this.ran);
	}

	@Test
	void aWaitPausesTheScriptAndKeepsTheSpacing() {
		this.script.tick(TEST_WORLD, 100L);
		this.script.waitUntil("ready", 60_000L, () -> this.ready, 100L);
		this.script.tick(TEST_WORLD, 5_000L);
		assertEquals(List.of("first"), this.ran);

		this.ready = true;
		this.script.tick(TEST_WORLD, 6_000L);
		assertEquals(List.of("first"), this.ran);
		this.script.tick(TEST_WORLD, 6_100L);
		assertEquals(List.of("first", "second"), this.ran);
	}

	@Test
	void aWaitThatTimesOutOrFailsDoesNotStopTheScript() {
		this.script.tick(TEST_WORLD, 100L);
		this.script.waitUntil("never", 1_000L, () -> false, 100L);
		this.script.tick(TEST_WORLD, 1_100L);
		this.script.waitUntil("broken", 1_000L, () -> {
			throw new IllegalStateException();
		}, 1_100L);
		this.script.tick(TEST_WORLD, 1_200L);
		this.script.tick(TEST_WORLD, 1_300L);

		assertEquals(List.of("first", "second"), this.ran);
	}

	@Test
	void theScriptEndsAfterTheLastStep() {
		this.script.tick(TEST_WORLD, 100L);
		this.script.tick(TEST_WORLD, 200L);
		this.script.tick(TEST_WORLD, 300L);
		assertTrue(this.script.isRunning());

		this.script.tick(TEST_WORLD, 301L);
		assertFalse(this.script.isRunning());
	}
}
