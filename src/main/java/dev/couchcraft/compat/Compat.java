package dev.couchcraft.compat;

import dev.couchcraft.compat.distanthorizons.DistantHorizonsCompat;
import dev.couchcraft.compat.dynamiccrosshair.DynamicCrosshairCompat;
import dev.couchcraft.compat.iris.IrisCompat;
import dev.couchcraft.compat.radiante.RadianteCompat;
import dev.couchcraft.context.PlayerContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Optional integrations. Each one is registered only when its mod is installed, and its classes are only loaded then:
 * the guarded calls below are the only references from core code into a compat package.
 */
public final class Compat {
	private static final List<ContextCompat> CONTEXT = new ArrayList<>();

	private Compat() {
	}

	public static void init() {
		if (FabricLoader.getInstance().isModLoaded("iris")) {
			IrisCompat.register();
		}

		if (FabricLoader.getInstance().isModLoaded("dynamiccrosshair")) {
			DynamicCrosshairCompat.register();
		}

		if (FabricLoader.getInstance().isModLoaded("distanthorizons")) {
			DistantHorizonsCompat.register();
		}

		if (FabricLoader.getInstance().isModLoaded("radiante")) {
			RadianteCompat.register();
		}
	}

	/** The one everybody sees the world with, if any. */
	public static Optional<String> shaderPack() {
		return FabricLoader.getInstance().isModLoaded("iris") ? IrisCompat.shaderPack() : Optional.empty();
	}

	public static void register(final ContextCompat compat) {
		CONTEXT.add(compat);
	}

	public static void create(final PlayerContext context) {
		for (ContextCompat compat : CONTEXT) {
			compat.create(context);
		}
	}

	public static void save(final PlayerContext context) {
		for (ContextCompat compat : CONTEXT) {
			compat.save(context);
		}
	}

	public static void load(final PlayerContext context) {
		for (ContextCompat compat : CONTEXT) {
			compat.load(context);
		}
	}

	public static void destroy(final PlayerContext context) {
		for (ContextCompat compat : CONTEXT) {
			compat.destroy(context);
		}
	}
}
