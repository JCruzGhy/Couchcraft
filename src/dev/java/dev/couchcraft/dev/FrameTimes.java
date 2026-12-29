package dev.couchcraft.dev;

import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Locale;
import java.util.OptionalInt;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** How long frames take during part of a script: one {@code PERF} line in the log. */
final class FrameTimes {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final LongArrayList NANOS = new LongArrayList();
	private static @Nullable String name;
	private static long lastFrame;
	private static @Nullable GpuLoad graphics;

	private FrameTimes() {
	}

	static void begin(final String part) {
		NANOS.clear();
		lastFrame = System.nanoTime();
		name = part;
		graphics = GpuLoad.measure();
	}

	/** Called every frame. */
	static void record() {
		if (name != null) {
			long now = System.nanoTime();
			NANOS.add(now - lastFrame);
			lastFrame = now;
		}
	}

	static void end() {
		OptionalInt load = graphics == null ? OptionalInt.empty() : graphics.end();
		graphics = null;
		if (!NANOS.isEmpty()) {
			NANOS.sort(null);
			double averageMillis = NANOS.longStream().average().orElseThrow() / 1.0E6;
			Runtime runtime = Runtime.getRuntime();
			LOGGER.info(
				"[Couchcraft/dev] PERF {} players={} frames={} fps={} avgMs={} p50Ms={} p95Ms={} p99Ms={} maxMs={} slowest5Ms={} gpu={} heapMB={}/{}",
				name,
				Couch.contexts().size(),
				NANOS.size(),
				String.format(Locale.ROOT, "%.1f", 1000.0 / averageMillis),
				String.format(Locale.ROOT, "%.2f", averageMillis),
				percentile(0.5),
				percentile(0.95),
				percentile(0.99),
				percentile(1.0),
				slowest(0.05),
				load.isPresent() ? load.getAsInt() + "%" : "?",
				runtime.totalMemory() - runtime.freeMemory() >> 20,
				runtime.maxMemory() >> 20
			);
		}

		name = null;
	}

	/** The average of that part of the frames, the ones that a player notices. */
	private static String slowest(final double part) {
		long skipped = NANOS.size() - Math.max(1L, Math.round(NANOS.size() * part));
		return String.format(Locale.ROOT, "%.2f", NANOS.longStream().skip(skipped).average().orElseThrow() / 1.0E6);
	}

	private static String percentile(final double part) {
		int index = Math.min((int)(NANOS.size() * part), NANOS.size() - 1);
		return String.format(Locale.ROOT, "%.2f", NANOS.getLong(index) / 1.0E6);
	}
}
