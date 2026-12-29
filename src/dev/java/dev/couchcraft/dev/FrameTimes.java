package dev.couchcraft.dev;

import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** How long frames take during part of a script: one {@code PERF} line in the log. */
final class FrameTimes {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final LongArrayList NANOS = new LongArrayList();
	private static @Nullable String name;
	private static long lastFrame;

	private FrameTimes() {
	}

	static void begin(final String part) {
		NANOS.clear();
		lastFrame = System.nanoTime();
		name = part;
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
		if (!NANOS.isEmpty()) {
			NANOS.sort(null);
			double averageMillis = NANOS.longStream().average().orElseThrow() / 1.0E6;
			Runtime runtime = Runtime.getRuntime();
			LOGGER.info(
				"[Couchcraft/dev] PERF {} players={} frames={} fps={} avgMs={} p50Ms={} p95Ms={} p99Ms={} maxMs={} heapMB={}/{}",
				name,
				Couch.contexts().size(),
				NANOS.size(),
				String.format(Locale.ROOT, "%.1f", 1000.0 / averageMillis),
				String.format(Locale.ROOT, "%.2f", averageMillis),
				percentile(0.5),
				percentile(0.95),
				percentile(0.99),
				percentile(1.0),
				runtime.totalMemory() - runtime.freeMemory() >> 20,
				runtime.maxMemory() >> 20
			);
		}

		name = null;
	}

	private static String percentile(final double part) {
		int index = Math.min((int)(NANOS.size() * part), NANOS.size() - 1);
		return String.format(Locale.ROOT, "%.2f", NANOS.getLong(index) / 1.0E6);
	}
}
