package dev.couchcraft.dev;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** The results of a script: one {@code CHECK} line each, and a summary at the end. Some are checked on the server thread. */
final class Checks {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final AtomicInteger PASSED = new AtomicInteger();
	private static final List<String> FAILED = new CopyOnWriteArrayList<>();

	private Checks() {
	}

	static void check(final String name, final boolean ok, final String detail) {
		if (ok) {
			PASSED.incrementAndGet();
			LOGGER.info("[Couchcraft/dev] CHECK PASS {}: {}", name, detail);
		} else {
			fail(name, detail, null);
		}
	}

	static void fail(final String name, final String detail, final @Nullable Throwable cause) {
		FAILED.add(name);
		LOGGER.error("[Couchcraft/dev] CHECK FAIL {}: {}", name, detail, cause);
	}

	static boolean anyFailed() {
		return !FAILED.isEmpty();
	}

	static void logSummary() {
		LOGGER.info("[Couchcraft/dev] Script complete: {} checks passed, {} failed {}", PASSED, FAILED.size(), FAILED);
	}
}
