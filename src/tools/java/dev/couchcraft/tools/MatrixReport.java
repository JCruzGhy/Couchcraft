package dev.couchcraft.tools;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.SequencedMap;
import java.util.stream.Collectors;

/** What was played, with which versions, and how it went, to read or to paste somewhere. */
final class MatrixReport {
	private final Properties versions = new Properties();
	private final SequencedMap<String, MatrixResult> results = new LinkedHashMap<>();

	MatrixReport(final Path project) throws IOException {
		try (Reader reader = Files.newBufferedReader(project.resolve("gradle.properties"))) {
			this.versions.load(reader);
		}
	}

	void add(final String round, final MatrixResult result) {
		this.results.put(round, result);
	}

	boolean isAllFine() {
		return this.results.values().stream().allMatch(MatrixResult::isFine);
	}

	/** The line of the last one. */
	String last() {
		return row(this.results.lastEntry());
	}

	private static String row(final Map.Entry<String, MatrixResult> entry) {
		MatrixResult result = entry.getValue();
		String outcome = result.isFine() ? "All " + result.passed() : result.passed() + ", but not " + String.join(", ", result.failed());
		return "| " + String.join(" | ", entry.getKey(), outcome, result.framesPerSecond(), result.time().toSeconds() + " s", result.graphics()) + " |";
	}

	@Override
	public String toString() {
		String system = System.getProperty("os.name") + " " + System.getProperty("os.version") + ", Java " + System.getProperty("java.version");
		String mods = this.versions.stringPropertyNames().stream()
			.filter(name -> name.endsWith("_version"))
			.sorted()
			.map(name -> "- " + name.replace("_version", "") + " " + this.versions.getProperty(name))
			.collect(Collectors.joining("\n"));
		String rows = this.results.entrySet().stream().map(MatrixReport::row).collect(Collectors.joining("\n"));
		return """
			# Couchcraft %s

			%s

			| Round | Checks | FPS, four players | Time | Graphics |
			| --- | --- | --- | --- | --- |
			%s

			%s
			""".formatted(this.versions.getProperty("version"), system, rows, mods);
	}
}
