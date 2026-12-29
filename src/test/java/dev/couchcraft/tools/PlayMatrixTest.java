package dev.couchcraft.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlayMatrixTest {
	private static MatrixResult read(final String... log) {
		return MatrixResult.read(List.of(log), Duration.ZERO);
	}

	@Test
	void theLogSaysHowItWent() {
		MatrixResult result = read(
			"[17:07:38] [Render thread/INFO] (Minecraft) Using graphics backend Vulkan, using drivers: 1.4.357 NVIDIA 621.14",
			"[17:08:00] [Render thread/INFO] (FrameTimes) [Couchcraft/dev] PERF 4p-arena players=4 frames=642 fps=128.4 avgMs=7.79",
			"[17:09:01] [Render thread/INFO] (Checks) [Couchcraft/dev] Script complete: 18 checks passed, 0 failed []"
		);

		assertTrue(result.isFine());
		assertEquals(18, result.passed());
		assertEquals("128.4", result.framesPerSecond());
		assertEquals("Vulkan, using drivers: 1.4.357 NVIDIA 621.14", result.graphics());
	}

	@Test
	void whatFailedIsKept() {
		MatrixResult result = read("Script complete: 16 checks passed, 2 failed [pad-walks, wait]");

		assertFalse(result.isFine());
		assertEquals(List.of("pad-walks", "wait"), result.failed());
	}

	@Test
	void aGameThatClosesHalfwayHasFailed() {
		assertFalse(read("CHECK PASS pad-walks: P2 moved 4.82 blocks").isFine());
	}

	@Test
	void theOtherSettingsAreNotTouched() {
		List<String> options = PlayMatrix.optionsFor(List.of("lang:es_es", "preferredGraphicsBackend:\"vulkan\"", "maxFps:60"), "opengl");

		assertTrue(options.containsAll(List.of("lang:es_es", "preferredGraphicsBackend:\"opengl\"", "maxFps:260")));
		assertFalse(options.contains("preferredGraphicsBackend:\"vulkan\""));
		assertFalse(options.contains("maxFps:60"));
	}

	@Test
	void someRoundsCanBeChosen() {
		assertEquals(PlayMatrix.ROUNDS, PlayMatrix.choose("", true));
		assertEquals(List.of("minecraft-menus-vulkan"), PlayMatrix.choose("menus", false).stream().map(PlayMatrix.Round::name).toList());
		assertTrue(PlayMatrix.choose("nothing", false).isEmpty());
	}

	@Test
	void theLongRoundsForFourWaitUntilAskedFor() {
		List<String> suites = PlayMatrix.choose("", false).stream().map(PlayMatrix.Round::suite).toList();

		assertTrue(suites.containsAll(List.of("controllers", "menus", "together", "shaders", "mods")));
		assertFalse(suites.contains("gameplay"));
		assertFalse(PlayMatrix.choose("gameplay", false).isEmpty());
	}

	@Test
	void everyRoundHasItsOwnName() {
		assertEquals(PlayMatrix.ROUNDS.size(), PlayMatrix.ROUNDS.stream().map(PlayMatrix.Round::name).distinct().count());
	}
}
