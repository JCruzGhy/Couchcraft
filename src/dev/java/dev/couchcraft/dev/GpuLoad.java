package dev.couchcraft.dev;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import org.jspecify.annotations.Nullable;

/** How busy the graphics card is during part of a script, in percent. Only NVIDIA's says it, with a program of its own. */
final class GpuLoad {
	private static final String[] ASK_TWICE_A_SECOND = {
		"nvidia-smi", "--query-gpu=utilization.gpu", "--format=csv,noheader,nounits", "--loop-ms=500"
	};

	private final Process process;

	private GpuLoad(final Process process) {
		this.process = process;
	}

	/** Null without that program. */
	static @Nullable GpuLoad measure() {
		try {
			return new GpuLoad(new ProcessBuilder(ASK_TWICE_A_SECOND).redirectErrorStream(true).start());
		} catch (IOException e) {
			return null;
		}
	}

	/** The average until now. */
	OptionalInt end() {
		this.process.destroy();
		try (BufferedReader reader = this.process.inputReader()) {
			IntStream loads = reader.lines().map(String::strip).filter(line -> line.matches("\\d+")).mapToInt(Integer::parseInt);
			double average = loads.average().orElse(-1.0);
			return average < 0.0 ? OptionalInt.empty() : OptionalInt.of((int)Math.round(average));
		} catch (IOException e) {
			return OptionalInt.empty();
		}
	}
}
