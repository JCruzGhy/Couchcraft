package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Four players in the {@link Arena} (two in the overworld, one in the End, one in the Nether), then every pack in {@code shaderpacks/}
 * is selected in turn while they play, as from Iris's pack screen, and the {@link HalfBrokenPack} after them. Ends with shaders off and
 * on again, a reload started from a guest's context, and the Iris settings from the start. Needs Iris; Iris classes are only touched in
 * {@link IrisControl}.
 */
final class ShadersSuite extends Suite {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final long PIPELINES_TIMEOUT_MILLIS = 240_000L;

	private String startPack = "";
	private boolean startEnabled;

	@Override
	boolean usesArena() {
		return true;
	}

	@Override
	void write() {
		List<String> packs = packs();
		// Before anything touches the world.
		if (!FabricLoader.getInstance().isModLoaded("iris") || packs.isEmpty()) {
			this.at(500L, "nothing to test", () -> check("shaders-ready", false, "needs Iris (-PwithIris or run/automated/mods) and a pack in run/automated/shaderpacks"));
			return;
		}

		LOGGER.info("[Couchcraft/dev] Shader packs to cycle: {}", packs);
		this.at(0L, "remember the Iris settings", this::rememberSettings);
		this.fourPlayersInThreeDimensions();
		for (int i = 0; i < packs.size(); i++) {
			String pack = packs.get(i);
			this.at(500L, "select " + pack, () -> IrisControl.select(pack, true));
			this.checkAndCapture("pack-" + slug(pack), pack, String.format(Locale.ROOT, "s%02d-%s", i + 1, slug(pack)));
			this.measure(200L, "4p-" + slug(pack), 3_000L);
		}

		this.at(500L, "select a pack that fails in one dimension", () -> {
			HalfBrokenPack.writeIn(directory());
			IrisControl.select(HalfBrokenPack.NAME, true);
		});
		this.checkAndCapture("half-broken", HalfBrokenPack.NAME, HalfBrokenPack.BROKEN_IN, "s89-half-broken");
		this.at(500L, "shaders off (K)", () -> IrisControl.setEnabled(false));
		this.checkAndCapture("shaders-off", null, "s90-shaders-off");
		this.at(500L, "shaders on again", () -> IrisControl.select(packs.getFirst(), true));
		this.checkAndCapture("shaders-on", packs.getFirst(), "s91-shaders-on");
		this.at(500L, "reload (R) from P2's context", () -> Players.as(1, minecraft -> IrisControl.reload()));
		this.checkAndCapture("guest-reload", packs.getFirst(), "s92-guest-reload");
		this.at(500L, "restore the Iris settings", () -> {
			IrisControl.select(this.startPack, this.startEnabled);
			boolean restored = IrisControl.selectedPack().equals(this.startPack) && IrisControl.shadersEnabled() == this.startEnabled;
			check("iris-settings-restored", restored, "pack '" + IrisControl.selectedPack() + "' enabled=" + IrisControl.shadersEnabled());
		});
	}

	private void fourPlayersInThreeDimensions() {
		this.at(500L, "world rules", Arena::prepareWorld);
		this.at(1_500L, "build the arena", Arena::build);
		this.at(2_500L, "P1 to their viewpoint", () -> Arena.toViewpoint(0));
		for (int slot = 1; slot < 4; slot++) {
			this.at(100L, "P" + (slot + 1) + " joins", Players::addGuest);
		}

		this.at(1_000L, "wait for four players", () -> Harness.holdUntil("4 players in the world", 120_000L, () -> Players.areIn(4)));
		this.at(500L, "P2 to their viewpoint, P3 to the End, P4 to a room in the Nether", () -> {
			Arena.toViewpoint(1);
			Harness.command("execute in minecraft:the_nether run fill -6 60 -6 6 66 6 minecraft:air");
			Harness.command("execute in minecraft:the_nether run fill -6 59 -6 6 59 6 minecraft:glowstone");
			Harness.command("execute in minecraft:the_end run tp " + Players.name(2) + " 15.5 80 25.5 facing 0 70 0");
			Harness.command("execute in minecraft:the_nether run tp " + Players.name(3) + " 0.5 60 0.5 facing 10 63 0.5");
		});
		this.at(1_000L, "wait for every pipeline", () -> Harness.holdUntilStable("four players, three dimensions", PIPELINES_TIMEOUT_MILLIS));
		this.capture(3_000L, "s00-start");
		this.at(100L, "check where everyone is", () -> {
			Players.checkDimension(2, Level.END);
			Players.checkDimension(3, Level.NETHER);
		});
	}

	/** Waits for every player's pipeline, then checks they all use {@code pack}, or none with null. */
	private void checkAndCapture(final String name, final @Nullable String pack, final String capture) {
		this.checkAndCapture(name, pack, null, capture);
	}

	private void checkAndCapture(final String name, final @Nullable String pack, final @Nullable ResourceKey<Level> brokenIn, final String capture) {
		this.at(1_000L, "wait for every pipeline", () -> Harness.holdUntilStable(name, PIPELINES_TIMEOUT_MILLIS));
		this.at(3_000L, "check " + name, () -> IrisControl.checkActive(name, pack, brokenIn));
		this.capture(0L, capture);
	}

	/** The suite selects packs through Iris's settings file, so closing or crashing halfway must put the user's choice back too. */
	private void rememberSettings() {
		this.startPack = IrisControl.selectedPack();
		this.startEnabled = IrisControl.shadersEnabled();
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			try {
				IrisControl.saveSettings(this.startPack, this.startEnabled);
			} catch (IOException e) {
				LOGGER.warn("[Couchcraft/dev] Could not restore the Iris settings (pack '{}', enabled={})", this.startPack, this.startEnabled, e);
			}
		}, "couchcraft-dev-iris-settings"));
	}

	private static Path directory() {
		return FabricLoader.getInstance().getGameDir().resolve("shaderpacks");
	}

	/** Zips and folders in {@code shaderpacks/}, by name. */
	private static List<String> packs() {
		try (Stream<Path> files = Files.list(directory())) {
			return files.filter(path -> Files.isDirectory(path) || path.getFileName().toString().endsWith(".zip"))
				.map(path -> path.getFileName().toString())
				.filter(name -> !name.equals(HalfBrokenPack.NAME))
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.toList();
		} catch (IOException e) {
			LOGGER.warn("[Couchcraft/dev] Could not list {}", directory(), e);
			return List.of();
		}
	}

	private static String slug(final String pack) {
		String slug = pack.replaceAll("\\.zip$", "").replaceAll("[^A-Za-z0-9.]+", "-");
		return slug.length() > 40 ? slug.substring(0, 40) : slug;
	}
}
