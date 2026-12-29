package dev.couchcraft.tools;

import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * How a script went, from what it wrote in the log.
 *
 * @param failed the checks that failed, or why it didn't get to the end
 * @param graphics the backend and the driver it really used
 * @param framesPerSecond with four players, if the script measures it
 */
record MatrixResult(int passed, List<String> failed, String graphics, String framesPerSecond, Duration time) {
	private static final Pattern COMPLETE = Pattern.compile("Script complete: (\\d+) checks passed, \\d+ failed \\[(.*)]");
	private static final Pattern GRAPHICS = Pattern.compile("Using graphics backend (.+)");
	private static final Pattern FRAMES = Pattern.compile("PERF 4p-arena .* fps=([\\d.]+)");

	static MatrixResult read(final List<String> log, final Duration time) {
		int passed = 0;
		List<String> failed = List.of("the game closed before the end");
		String graphics = "";
		String framesPerSecond = "";
		for (String line : log) {
			Matcher complete = COMPLETE.matcher(line);
			Matcher backend = GRAPHICS.matcher(line);
			Matcher frames = FRAMES.matcher(line);
			if (complete.find()) {
				passed = Integer.parseInt(complete.group(1));
				failed = complete.group(2).isEmpty() ? List.of() : List.of(complete.group(2).split(", "));
			} else if (backend.find()) {
				graphics = backend.group(1);
			} else if (frames.find()) {
				framesPerSecond = frames.group(1);
			}
		}

		return new MatrixResult(passed, failed, graphics, framesPerSecond, time);
	}

	boolean isFine() {
		return this.failed.isEmpty();
	}
}
