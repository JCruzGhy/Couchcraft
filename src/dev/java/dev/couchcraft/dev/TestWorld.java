package dev.couchcraft.dev;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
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
 * The world a script runs in. The suites with an {@link Arena} clear a large area and change world rules, so they only open a world
 * that was created for them: the name may be that of a world someone plays in. A file inside it says so, and where the arena is.
 */
final class TestWorld {
	private static final Logger LOGGER = LogUtils.getLogger();
	/** Always the same, so captures from different runs show the same terrain. */
	private static final long ARENA_SEED = 26041L;
	private static final String MARKER = "couchcraft-arena.properties";
	/** Over the trees and hills around the host. */
	private static final int ARENA_HEIGHT = 30;

	private final String name;
	private boolean createdForArena;

	private TestWorld(final String name) {
		this.name = name;
	}

	static @Nullable TestWorld fromProperties() {
		String name = System.getProperty("couchcraft.devWorld");
		return name == null ? null : new TestWorld(name);
	}

	/** Opens the world, or creates it. False if the suite can't use the one there is. */
	boolean open(final Minecraft minecraft, final Suite suite) {
		if (!minecraft.getLevelSource().levelExists(this.name)) {
			this.create(minecraft, suite);
			return true;
		}

		if (suite.usesArena() && Files.notExists(this.folder(minecraft).resolve(MARKER))) {
			Checks.fail("dev-world", "'" + this.name + "' was not created for the arena, and this suite would build over it. Use a new world name.", null);
			return false;
		}

		LOGGER.info("[Couchcraft/dev] Opening test world '{}'", this.name);
		minecraft.createWorldOpenFlows().openWorld(this.name, () -> minecraft.gui.setScreen(new TitleScreen()));
		return true;
	}

	private void create(final Minecraft minecraft, final Suite suite) {
		LOGGER.info("[Couchcraft/dev] Creating test world '{}'", this.name);
		this.createdForArena = suite.usesArena();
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
	void markIfNew(final BlockPos host) {
		if (!this.createdForArena) {
			return;
		}

		this.createdForArena = false;
		Properties marker = new Properties();
		marker.setProperty("x", String.valueOf(host.getX()));
		marker.setProperty("y", String.valueOf(host.getY() + ARENA_HEIGHT));
		marker.setProperty("z", String.valueOf(host.getZ()));
		try (Writer writer = Files.newBufferedWriter(this.folder(Minecraft.getInstance()).resolve(MARKER))) {
			marker.store(writer, "A test world made by Couchcraft's dev tools, which may build over it. The arena is here:");
		} catch (IOException e) {
			Checks.fail("dev-world", "could not mark '" + this.name + "' as a test world", e);
		}
	}

	/** The middle of the arena in the open world, at the height of its floor. Always the same for a world. */
	static BlockPos arenaOrigin() throws IOException {
		Properties marker = new Properties();
		try (Reader reader = Files.newBufferedReader(folder(Minecraft.getInstance().getSingleplayerServer()).resolve(MARKER))) {
			marker.load(reader);
		}

		return new BlockPos(Integer.parseInt(marker.getProperty("x")), Integer.parseInt(marker.getProperty("y")), Integer.parseInt(marker.getProperty("z")));
	}
}
