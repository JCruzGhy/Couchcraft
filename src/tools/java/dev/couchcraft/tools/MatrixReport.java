package dev.couchcraft.tools;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Properties;
import java.util.SequencedMap;
import java.util.stream.Collectors;

/** What was played, with which versions, and how it went, to read or to paste somewhere. */
final class MatrixReport {
	private final Properties versions = new Properties();
	private final List<String> rounds;
	private final SequencedMap<String, MatrixResult> results = new LinkedHashMap<>();

	/** @param rounds the ones that have to be played, in the order to list them */
	MatrixReport(final Path project, final List<String> rounds) throws IOException {
		this.rounds = rounds;
		try (Reader reader = Files.newBufferedReader(project.resolve("gradle.properties"))) {
			this.versions.load(reader);
		}
	}

	void add(final String round, final MatrixResult result) {
		this.results.put(round, result);
	}

	/** Also that none is missing. */
	boolean isAllFine() {
		return this.rounds.stream().allMatch(round -> this.results.containsKey(round) && this.results.get(round).isFine());
	}

	/** The line of the last one. */
	String last() {
		return this.row(this.results.lastEntry().getKey());
	}

	private String row(final String round) {
		MatrixResult result = this.results.get(round);
		String outcome = result.isFine() ? "All " + result.passed() : result.passed() + ", but not " + String.join(", ", result.failed());
		return "| " + String.join(" | ", round, outcome, result.framesPerSecond(), result.time().toSeconds() + " s", result.graphics()) + " |";
	}

	@Override
	public String toString() {
		String system = System.getProperty("os.name") + " " + System.getProperty("os.version") + ", Java " + System.getProperty("java.version");
		String mods = this.versions.stringPropertyNames().stream()
			.filter(name -> name.endsWith("_version"))
			.sorted()
			.map(name -> "- " + name.replace("_version", "") + " " + this.versions.getProperty(name))
			.collect(Collectors.joining("\n"));
		String rows = this.rounds.stream().filter(this.results::containsKey).map(this::row).collect(Collectors.joining("\n"));
		return """
			# Couchcraft %s

			%s

			The frame rates are with another game running beside it.

			| Round | Checks | FPS, four players | Time | Graphics |
			| --- | --- | --- | --- | --- |
			%s

			%s
			""".formatted(this.versions.getProperty("version"), system, rows, mods);
	}
}
