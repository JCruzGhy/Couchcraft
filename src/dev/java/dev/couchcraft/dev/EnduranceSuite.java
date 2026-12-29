package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.logging.LogUtils;
import com.sun.management.OperatingSystemMXBean;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Guests;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;

/**
 * Three guests join, go to other dimensions, come back and leave, again and again. What they leave behind each time would end up filling
 * the memory in a long evening. The log has a {@code MEMORY} line for each lap, always with P1 alone.
 */
final class EnduranceSuite extends Suite {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int LAPS = 8;
	/** In the first one things are loaded that stay for good. */
	private static final int SETTLING_LAPS = 1;
	/** What is about to be freed comes and goes, so the least of several laps says more than any of them. */
	private static final int COMPARED_LAPS = 3;
	/** One world for each lap in between would be more. */
	private static final long ALLOWED_GROWTH_MB = 150L;

	/** What is in use after each lap, in MB. */
	private final List<Long> heap = new ArrayList<>();

	@Override
	boolean usesArena() {
		return true;
	}

	@Override
	void write() {
		this.at(500L, "world rules", Arena::prepareWorld);
		this.at(1_500L, "build the arena", Arena::build);
		this.at(2_500L, "P1 to their viewpoint", () -> Arena.toViewpoint(0));
		for (int lap = 1; lap <= LAPS; lap++) {
			this.play("lap " + lap);
		}

		this.at(100L, "check the memory", () -> {
			long settled = Collections.min(this.heap.subList(SETTLING_LAPS, SETTLING_LAPS + COMPARED_LAPS));
			long last = Collections.min(this.heap.subList(LAPS - COMPARED_LAPS, LAPS));
			check("memory-settles", last - settled <= ALLOWED_GROWTH_MB, "MB in use after each lap: " + this.heap);
		});
	}

	private void play(final String lap) {
		// The longest frame of these two is the freeze that whoever was already playing notices.
		this.at(100L, "measure how they join, " + lap, () -> FrameTimes.begin("4p-joining"));
		for (int slot = 1; slot < Couch.MAX_PLAYERS; slot++) {
			this.at(100L, Players.tag(slot) + " joins, " + lap, Players::addGuest);
		}

		this.at(500L, "wait for four players", () -> Harness.holdUntil("4 players in the world", 90_000L, () -> Players.areIn(4)));
		this.at(300L, "P3 to the End and P4 to the Nether", () -> {
			FrameTimes.end();
			FrameTimes.begin("4p-travelling");
			Arena.toViewpoint(1);
			Harness.command("execute in minecraft:the_end run tp " + Players.name(2) + " 15.5 80 25.5 facing 0 70 0");
			Harness.command("execute in minecraft:the_nether run tp " + Players.name(3) + " 0.5 60 0.5 facing 10 63 0.5");
		});
		this.at(1_000L, "wait for the dimensions", () -> Harness.holdUntilStable("three dimensions", 90_000L));
		this.at(0L, "measured", FrameTimes::end);
		this.measure(100L, lap.replace(' ', '-'), 3_000L);
		this.at(100L, "everyone back", Arena::toViewpoints);
		this.at(1_000L, "wait for the overworld", () -> Harness.holdUntilStable("back in the overworld", 90_000L));
		this.at(100L, "the guests leave", () -> Couch.contexts().stream().filter(player -> !player.primary).forEach(Guests::requestRemove));
		this.at(3_000L, "free the memory", System::gc);
		this.at(500L, "remember what is left", () -> this.remember(lap));
	}

	private void remember(final String lap) {
		Players.checkCount(lap.replace(' ', '-') + "-players", 1);
		Runtime runtime = Runtime.getRuntime();
		long used = runtime.totalMemory() - runtime.freeMemory() >> 20;
		long committed = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class).getCommittedVirtualMemorySize() >> 20;
		this.heap.add(used);
		LOGGER.info("[Couchcraft/dev] MEMORY {} heapMB={} processMB={}", lap, used, committed);
	}
}
