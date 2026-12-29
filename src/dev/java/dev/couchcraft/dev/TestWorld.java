package dev.couchcraft.dev;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelResource;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Every script changes saves. Only reopen a world marked for this kind of script, including the session's second visit.
 */
final class TestWorld {
	private static final Logger LOGGER = LogUtils.getLogger();
	/** Always the same, so captures from different runs show the same terrain. */
	private static final long ARENA_SEED = 26041L;
	private static final String MARKER = "couchcraft-arena.properties";
	/** Over the trees and hills around the host. */
	private static final int ARENA_HEIGHT = 30;

	private final String name;
	private boolean created;
	private boolean arena;

	private TestWorld(final String name) {
		if (name.isBlank() || name.equals(".") || name.equals("..") || name.contains("/") || name.contains("\\") || name.contains(":")) {
			throw new IllegalArgumentException("Expected a single test world name");
		}

		this.name = name;
	}

	static @Nullable TestWorld fromProperties() {
		String name = System.getProperty("couchcraft.devWorld");
		return name == null ? null : new TestWorld(name);
	}

	static boolean canOpen(final Path folder, final boolean arena) {
		Path marker = folder.resolve(MARKER);
		if (Files.isSymbolicLink(folder) || !Files.isRegularFile(marker, LinkOption.NOFOLLOW_LINKS)) {
			return false;
		}

		try (Reader reader = Files.newBufferedReader(marker)) {
			Properties properties = new Properties();
			properties.load(reader);
			// Older arena markers contained only the three coordinates.
			String kind = properties.getProperty("suite", "arena");
			if (!arena) {
				return kind.equals("session");
			}

			origin(properties);
			return kind.equals("arena");
		} catch (IOException | IllegalArgumentException e) {
			return false;
		}
	}

	/** Opens the world, or creates it. False if the suite can't use the one there is. */
	boolean open(final Minecraft minecraft, final Suite suite) {
		if (Files.notExists(this.folder(minecraft), LinkOption.NOFOLLOW_LINKS)) {
			this.create(minecraft, suite);
			return true;
		}

		this.arena = suite.usesArena();
		if (!canOpen(this.folder(minecraft), this.arena)) {
			Checks.fail("dev-world", "'" + this.name + "' is not marked for this suite. Use a new world name.", null);
			return false;
		}

		LOGGER.info("[Couchcraft/dev] Opening test world '{}'", this.name);
		minecraft.createWorldOpenFlows().openWorld(this.name, () -> minecraft.gui.setScreen(new TitleScreen()));
		return true;
	}

	private void create(final Minecraft minecraft, final Suite suite) {
		LOGGER.info("[Couchcraft/dev] Creating test world '{}'", this.name);
		this.created = true;
		this.arena = suite.usesArena();
		LevelSettings settings = new LevelSettings(
			this.name, GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT
		);
		WorldOptions options = suite.usesArena() ? new WorldOptions(ARENA_SEED, true, false) : WorldOptions.defaultWithRandomSeed();
		minecraft.createWorldOpenFlows().createFreshLevel(this.name, settings, options, WorldPresets::createNormalWorldDimensions, new TitleScreen());
	}

	private Path folder(final Minecraft minecraft) {
		return minecraft.getLevelSource().getLevelPath(this.name).toAbsolutePath().normalize();
	}

	boolean isOpenOn(final IntegratedServer server) {
		return folder(server).equals(this.folder(Minecraft.getInstance()));
	}

	private static Path folder(final IntegratedServer server) {
		return server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
	}

	/** Now that the host is in the world, there is a place for the arena. */
	boolean markIfNew(final BlockPos host) {
		if (!this.created) {
			return canOpen(this.folder(Minecraft.getInstance()), this.arena);
		}

		this.created = false;
		Properties marker = new Properties();
		marker.setProperty("suite", this.arena ? "arena" : "session");
		marker.setProperty("x", String.valueOf(host.getX()));
		marker.setProperty("y", String.valueOf(host.getY() + ARENA_HEIGHT));
		marker.setProperty("z", String.valueOf(host.getZ()));
		try (Writer writer = Files.newBufferedWriter(this.folder(Minecraft.getInstance()).resolve(MARKER), StandardOpenOption.CREATE_NEW)) {
			marker.store(writer, "A test world made by Couchcraft's dev tools, which may build over it. The arena is here:");
			return true;
		} catch (IOException e) {
			Checks.fail("dev-world", "could not mark '" + this.name + "' as a test world", e);
			return false;
		}
	}

	/** The middle of the arena in the open world, at the height of its floor. Always the same for a world. */
	static BlockPos arenaOrigin() throws IOException {
		Properties marker = new Properties();
		try (Reader reader = Files.newBufferedReader(folder(Minecraft.getInstance().getSingleplayerServer()).resolve(MARKER))) {
			marker.load(reader);
		}

		return origin(marker);
	}

	private static BlockPos origin(final Properties marker) {
		return new BlockPos(Integer.parseInt(marker.getProperty("x")), Integer.parseInt(marker.getProperty("y")), Integer.parseInt(marker.getProperty("z")));
	}
}
