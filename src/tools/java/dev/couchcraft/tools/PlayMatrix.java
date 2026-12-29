package dev.couchcraft.tools;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * Plays the scripts of {@code src/dev} one after another, with each graphics backend and the mods that have to work, and writes down how
 * it went. Used by the {@code matrix} task.
 */
public final class PlayMatrix {
	private static final Duration TIMEOUT = Duration.ofMinutes(15);
	/** So that it plays the same with other windows in front, and the frame rates can be compared. */
	private static final List<String> OPTIONS = List.of(
		"pauseOnLostFocus:false", "inactivityFpsLimit:\"minimized\"", "maxFps:260", "enableVsync:false", "fullscreen:false"
	);

	/** @param mods the properties of {@code build.gradle} that add them */
	record Round(String name, String suite, String backend, List<String> mods) {
		private static Round of(final String with, final String suite, final String backend, final String... mods) {
			return new Round(with + "-" + suite + "-" + backend, suite, backend, List.of(mods));
		}
	}

	static final List<Round> ROUNDS = List.of(
		Round.of("minecraft", "session", "vulkan"),
		Round.of("minecraft", "controllers", "vulkan"),
		Round.of("minecraft", "menus", "vulkan"),
		Round.of("minecraft", "return", "vulkan"),
		Round.of("minecraft", "crafting", "vulkan"),
		Round.of("minecraft", "together", "vulkan"),
		Round.of("minecraft", "gameplay", "vulkan"),
		Round.of("minecraft", "endurance", "vulkan"),
		Round.of("minecraft", "session", "opengl"),
		Round.of("minecraft", "gameplay", "opengl"),
		Round.of("sodium", "gameplay", "vulkan", "withSodium"),
		Round.of("sodium", "gameplay", "opengl", "withSodium"),
		Round.of("iris", "gameplay", "vulkan", "withIris"),
		Round.of("iris", "shaders", "vulkan", "withIris"),
		Round.of("iris", "shaders", "opengl", "withIris"),
		Round.of("allmods", "session", "vulkan", "withAllMods"),
		Round.of("allmods", "gameplay", "vulkan", "withAllMods"),
		Round.of("allmods", "endurance", "vulkan", "withAllMods")
	);

	private final Path project;
	private final Path automated;
	private final String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm"));

	private PlayMatrix(final Path project) {
		this.project = project;
		this.automated = project.resolve("run/automated");
	}

	/** @param args the folder of the project, and which rounds: parts of their names, separated by commas. All of them without any. */
	public static void main(final String[] args) throws IOException, InterruptedException {
		List<Round> rounds = choose(args.length > 1 ? args[1] : "");
		if (rounds.isEmpty()) {
			System.out.println("No round is called like that. There are:");
			ROUNDS.forEach(round -> System.out.println("  " + round.name));
			System.exit(1);
		}

		if (!new PlayMatrix(Path.of(args[0])).play(rounds)) {
			System.exit(1);
		}
	}

	static List<Round> choose(final String names) {
		List<String> parts = Arrays.stream(names.split(",")).map(String::strip).filter(part -> !part.isEmpty()).toList();
		return ROUNDS.stream().filter(round -> parts.isEmpty() || parts.stream().anyMatch(round.name::contains)).toList();
	}

	/** @return whether all of them went well */
	private boolean play(final List<Round> rounds) throws IOException, InterruptedException {
		Path folder = this.project.resolve("run/matrix").resolve(this.stamp);
		Path options = this.automated.resolve("options.txt");
		List<String> before = Files.exists(options) ? Files.readAllLines(options) : List.of();
		MatrixReport report = new MatrixReport(this.project);
		Files.createDirectories(options.getParent());
		try {
			for (Round round : rounds) {
				System.out.println(round.name + "...");
				Files.write(options, optionsFor(before, round.backend));
				Path results = Files.createDirectories(folder.resolve(round.name));
				report.add(round.name, this.play(round, results));
				Files.writeString(folder.resolve("README.md"), report.toString());
				System.out.println("  " + report.last());
			}
		} finally {
			Files.write(options, before);
		}

		System.out.println("Logs and captures are in " + folder);
		return report.isAllFine();
	}

	/** The settings there were, with those that every round needs. */
	static List<String> optionsFor(final List<String> before, final String backend) {
		List<String> wanted = new ArrayList<>(OPTIONS);
		wanted.add("preferredGraphicsBackend:\"" + backend + "\"");
		List<String> keys = wanted.stream().map(PlayMatrix::key).toList();
		return Stream.concat(before.stream().filter(line -> !keys.contains(key(line))), wanted.stream()).toList();
	}

	private static String key(final String option) {
		return option.substring(0, Math.max(0, option.indexOf(':')));
	}

	private MatrixResult play(final Round round, final Path results) throws IOException, InterruptedException {
		// The dragon dies only once, so every round has a world of its own.
		String world = "Matrix-" + this.stamp + "-" + round.name;
		boolean windows = System.getProperty("os.name").startsWith("Windows");
		List<String> command = new ArrayList<>(List.of(this.project.resolve(windows ? "gradlew.bat" : "gradlew").toString(), "runClient", "--console=plain"));
		command.addAll(List.of("-PcouchDev=" + world, "-PcouchSuite=" + round.suite));
		round.mods.forEach(mods -> command.add("-P" + mods));
		ProcessBuilder builder = new ProcessBuilder(command).directory(this.project.toFile())
			.redirectErrorStream(true)
			.redirectOutput(results.resolve("gradle.log").toFile());
		builder.environment().put("JAVA_HOME", System.getProperty("java.home"));
		delete(this.automated.resolve("couchcraft-dev"));

		long start = System.nanoTime();
		Process process = builder.start();
		boolean finished = process.waitFor(TIMEOUT.toSeconds(), TimeUnit.SECONDS);
		if (!finished) {
			process.descendants().forEach(ProcessHandle::destroy);
			process.destroy();
		}

		Duration time = Duration.ofNanos(System.nanoTime() - start);
		move(this.automated.resolve("couchcraft-dev"), results.resolve("captures"));
		this.deleteWorld(world);
		return MatrixResult.read(Files.readAllLines(results.resolve("gradle.log")), time);
	}

	/** Only one the scripts have made, which has their mark. */
	private void deleteWorld(final String world) throws IOException {
		Path folder = this.automated.resolve("saves").resolve(world);
		if (Files.exists(folder.resolve("couchcraft-arena.properties"))) {
			delete(folder);
		}
	}

	private static void move(final Path from, final Path to) throws IOException {
		if (Files.exists(from)) {
			Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	private static void delete(final Path folder) throws IOException {
		if (Files.notExists(folder)) {
			return;
		}

		Files.walkFileTree(folder, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(final Path file, final BasicFileAttributes attributes) throws IOException {
				Files.delete(file);
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult postVisitDirectory(final Path directory, final IOException problem) throws IOException {
				Files.delete(directory);
				return FileVisitResult.CONTINUE;
			}
		});
	}
}
