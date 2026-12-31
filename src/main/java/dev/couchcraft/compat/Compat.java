package dev.couchcraft.compat;

import dev.couchcraft.compat.distanthorizons.DistantHorizonsCompat;
import dev.couchcraft.compat.iris.IrisCompat;
import dev.couchcraft.compat.radiante.RadianteCompat;
import dev.couchcraft.compat.reviveteammates.WhileDown;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.input.PadAction;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;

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

		if (FabricLoader.getInstance().isModLoaded("distanthorizons")) {
			DistantHorizonsCompat.register();
		}

		if (FabricLoader.getInstance().isModLoaded("radiante")) {
			RadianteCompat.register();
		}

		SharedState.register();
	}

	/** The one everybody sees the world with, if any. */
	public static Optional<String> shaderPack() {
		return FabricLoader.getInstance().isModLoaded("iris") ? IrisCompat.shaderPack() : Optional.empty();
	}

	/** The key of another mod that {@code action} is for right now, instead of what it always does. For whoever is live. */
	public static Optional<KeyMapping> keyInsteadOf(final PadAction action, final LocalPlayer player) {
		return FabricLoader.getInstance().isModLoaded("reviveteammates") ? WhileDown.keyFor(action, player) : Optional.empty();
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
