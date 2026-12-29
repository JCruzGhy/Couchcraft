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
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Plays the scripts of {@code src/dev}, two at a time, with each graphics backend and the mods that have to work, and writes down how it
 * went. Used by the {@code matrix} task.
 */
public final class PlayMatrix {
	private static final Duration TIMEOUT = Duration.ofMinutes(15);
	/** How many games at a time. With shaders and four players each takes 8 GB. */
	private static final int LANES = 2;
	/** So that it plays the same with other windows in front, in silence, and the frame rates can be compared. */
	private static final List<String> OPTIONS = List.of(
		"pauseOnLostFocus:false", "inactivityFpsLimit:\"minimized\"", "maxFps:260", "enableVsync:false", "fullscreen:false", "soundCategory_master:0.0"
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
		Round.of("minecraft", "profiles", "vulkan"),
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
		Round.of("allmods", "profiles", "vulkan", "withAllMods"),
		Round.of("allmods", "gameplay", "vulkan", "withAllMods"),
		Round.of("allmods", "endurance", "vulkan", "withAllMods"),
		Round.of("content", "mods", "vulkan", "withMods=content"),
		Round.of("graphics", "mods", "vulkan", "withMods=graphics", "withAllMods"),
		Round.of("extras", "mods", "vulkan", "withMods=extras")
	);

	/** The long scripts for four players. The one of shaders has four too, but nothing else plays every pack. */
	private static final Set<String> FOR_FOUR = Set.of("session", "gameplay", "endurance");

	private final Path project;
	private final String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm"));
	private final Path results;
	private final MatrixReport report;

	private final List<Round> rounds;

	private PlayMatrix(final Path project, final List<Round> rounds) throws IOException {
		this.project = project;
		this.rounds = rounds;
		this.results = Files.createDirectories(project.resolve("run/matrix").resolve(this.stamp));
		this.report = new MatrixReport(project, rounds.stream().map(Round::name).toList());
	}

	/**
	 * @param args the folder of the project; parts of the names of the rounds, separated by commas; and for how many players. Without names, all
	 *             the rounds for so many
	 */
	public static void main(final String[] args) throws IOException, InterruptedException {
		List<Round> rounds = choose(args[1], args[2].equals("4"));
		if (rounds.isEmpty()) {
			System.out.println("No round is called like that. There are:");
			ROUNDS.forEach(round -> System.out.println("  " + round.name));
			System.exit(1);
		}

		if (!new PlayMatrix(Path.of(args[0]), rounds).play()) {
			System.exit(1);
		}
	}

	static List<Round> choose(final String names, final boolean forFour) {
		List<String> parts = Arrays.stream(names.split(",")).map(String::strip).filter(part -> !part.isEmpty()).toList();
		if (parts.isEmpty()) {
			return ROUNDS.stream().filter(round -> forFour || !FOR_FOUR.contains(round.suite)).toList();
		}

		return ROUNDS.stream().filter(round -> parts.stream().anyMatch(round.name::contains)).toList();
	}

	/** @return whether all of them went well */
	private boolean play() throws IOException, InterruptedException {
		// Each game compiles for itself. This way a mistake shows up once, before opening any.
		Process compiling = this.gradle(this.results.resolve("compile.log"), List.of("devClasses"));
		if (compiling.waitFor() != 0) {
			System.out.println("It doesn't compile: see " + this.results.resolve("compile.log"));
			return false;
		}

		Queue<Round> waiting = new ConcurrentLinkedQueue<>(this.rounds);
		List<Thread> lanes = IntStream.rangeClosed(1, LANES).mapToObj(lane -> Thread.ofPlatform().start(() -> this.playLane("matrix-" + lane, waiting))).toList();
		for (Thread lane : lanes) {
			lane.join();
		}

		System.out.println("Logs and captures are in " + this.results);
		return this.report.isAllFine();
	}

	/** One after another, until there are none left. */
	private void playLane(final String folder, final Queue<Round> waiting) {
		try {
			Path game = Files.createDirectories(this.project.resolve("run").resolve(folder));
			copyShaderPacks(this.project.resolve("run/automated/shaderpacks"), Files.createDirectories(game.resolve("shaderpacks")));
			for (Round round = waiting.poll(); round != null; round = waiting.poll()) {
				this.finish(round, this.play(round, game));
			}
		} catch (IOException | InterruptedException e) {
			throw new IllegalStateException(folder + " could not go on", e);
		}
	}

	private synchronized void finish(final Round round, final MatrixResult result) throws IOException {
		this.report.add(round.name, result);
		Files.writeString(this.results.resolve("README.md"), this.report.toString());
		System.out.println(this.report.last());
	}

	private static void copyShaderPacks(final Path from, final Path to) throws IOException {
		if (Files.isDirectory(from)) {
			try (Stream<Path> packs = Files.list(from).filter(Files::isRegularFile)) {
				for (Path pack : packs.toList()) {
					Files.copy(pack, to.resolve(pack.getFileName()), StandardCopyOption.REPLACE_EXISTING);
				}
			}
		}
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

	private MatrixResult play(final Round round, final Path game) throws IOException, InterruptedException {
		Path options = game.resolve("options.txt");
		Files.write(options, optionsFor(Files.exists(options) ? Files.readAllLines(options) : List.of(), round.backend));
		delete(game.resolve("couchcraft-dev"));

		// The dragon dies only once, so every round has a world of its own.
		String world = "Matrix-" + this.stamp + "-" + round.name;
		// Gradle deletes what a task left the last time if it goes somewhere else now. With one history for both lanes, that is what the other plays.
		String history = "--project-cache-dir=.gradle/" + game.getFileName();
		List<String> arguments = new ArrayList<>(
			List.of("runClient", history, "-PcouchDev=" + world, "-PcouchSuite=" + round.suite, "-PcouchFolder=" + game.getFileName())
		);
		round.mods.forEach(mods -> arguments.add("-P" + mods));
		Path folder = Files.createDirectories(this.results.resolve(round.name));
		Path log = folder.resolve("gradle.log");
		long start = System.nanoTime();
		Process process = this.gradle(log, arguments);
		boolean finished = process.waitFor(TIMEOUT.toSeconds(), TimeUnit.SECONDS);
		if (!finished) {
			process.descendants().forEach(ProcessHandle::destroy);
			process.destroy();
		}

		Duration time = Duration.ofNanos(System.nanoTime() - start);
		move(game.resolve("couchcraft-dev"), folder.resolve("captures"));
		deleteWorld(game.resolve("saves").resolve(world));
		return MatrixResult.read(Files.readAllLines(log), time);
	}

	private Process gradle(final Path log, final List<String> arguments) throws IOException {
		boolean windows = System.getProperty("os.name").startsWith("Windows");
		List<String> command = new ArrayList<>(List.of(this.project.resolve(windows ? "gradlew.bat" : "gradlew").toString(), "--console=plain"));
		command.addAll(arguments);
		ProcessBuilder builder = new ProcessBuilder(command).directory(this.project.toFile()).redirectErrorStream(true).redirectOutput(log.toFile());
		builder.environment().put("JAVA_HOME", System.getProperty("java.home"));
		return builder.start();
	}

	/** Only one the scripts have made, which has their mark. */
	private static void deleteWorld(final Path world) throws IOException {
		if (Files.exists(world.resolve("couchcraft-arena.properties"))) {
			delete(world);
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
