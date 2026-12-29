package dev.couchcraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.device.DeviceInfo;
import dev.couchcraft.compat.Compat;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.context.Viewport;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;

/**
 * What someone needs to know to look into a problem in this game: versions, graphics, controllers and mods. It is made to be shared, so
 * it doesn't say who plays or where: no names, folders or serial numbers.
 */
public final class Report {
	/** They go on a line of their own. */
	private static final Set<String> NOT_MODS = Set.of("couchcraft", "fabricloader", "java", "minecraft");

	private Report() {
	}

	public static String of(final Minecraft minecraft) {
		List<String> lines = new ArrayList<>();
		lines.add("Couchcraft " + version("couchcraft"));
		lines.add("Minecraft " + version("minecraft") + ", Fabric Loader " + version("fabricloader") + ", Java " + System.getProperty("java.version"));
		lines.add(System.getProperty("os.name") + " " + System.getProperty("os.version") + " " + System.getProperty("os.arch"));
		lines.add("Window: " + minecraft.getWindow().getWidth() + "x" + minecraft.getWindow().getHeight());
		addGraphics(lines);
		addPlayers(lines);
		addControllers(lines);
		addMods(lines);
		return String.join("\n", lines);
	}

	private static String version(final String mod) {
		return FabricLoader.getInstance().getModContainer(mod).map(found -> found.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
	}

	private static void addGraphics(final List<String> lines) {
		DeviceInfo device = RenderSystem.getDevice().getDeviceInfo();
		lines.add("Graphics: " + device.backendName() + ", " + device.name() + ", " + device.driverInfo());
		lines.add("Shaders: " + Compat.shaderPack().orElse("none"));
	}

	private static void addPlayers(final List<String> lines) {
		lines.add("Players: " + Couch.contexts().size());
		for (PlayerContext player : ScreenLayout.players()) {
			Viewport view = player.viewport();
			String controller = player.pad == null ? "no controller" : player.pad.brand().toString();
			lines.add("- P" + (player.slot + 1) + ": " + view.width() + "x" + view.height() + ", " + controller);
		}
	}

	private static void addControllers(final List<String> lines) {
		List<Gamepad> pads = Gamepads.connected();
		lines.add("Controllers: " + pads.size());
		pads.forEach(pad -> lines.add("- " + pad.name() + ", " + pad.brand()));
	}

	/** Not the ones that come inside others. */
	private static void addMods(final List<String> lines) {
		List<String> mods = FabricLoader.getInstance()
			.getAllMods()
			.stream()
			.filter(mod -> mod.getContainingMod().isEmpty())
			.map(ModContainer::getMetadata)
			.filter(mod -> !NOT_MODS.contains(mod.getId()))
			.map(mod -> "- " + mod.getId() + " " + mod.getVersion().getFriendlyString())
			.sorted()
			.toList();
		lines.add("Other mods: " + mods.size());
		lines.addAll(mods);
	}
}
