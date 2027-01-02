package dev.couchcraft.dev;

import dev.couchcraft.input.ModKeys;
import dev.couchcraft.input.PadButton;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.resources.Identifier;

/**
 * Two players on controllers with whatever mods are installed, see {@code config/mods/}. It finds what they add by itself, and checks
 * that each player only gets their own. That it also looks right has to be seen in the captures.
 */
final class ModsSuite extends Suite {
	/** Where each player stands in the arena, both looking south. The blocks they use go in front of them. */
	private static final double[] STANDS_AT = {0.5, 7.5};

	private final VirtualPad host = new VirtualPad("Virtual Pad A");
	private final VirtualPad pad = new VirtualPad("Virtual Pad B");
	private final Map<String, Steps> parts = new LinkedHashMap<>();

	ModsSuite() {
		this.parts.put("catalogue", new ModsCatalogue(this.host, this.pad));
		this.parts.put("menus", new ModsMenus(this.host, this.pad));
		this.parts.put("belongings", new ModsBelongings(this.host, this.pad));
		this.parts.put("doing", new ModsDoing(this.host, this.pad));
		this.parts.put("maps", new ModsMaps(this.host, this.pad));
		this.parts.put("arms", new ModsArms(this.host, this.pad));
		this.parts.put("turning", new ModsTurning(this.host, this.pad));
		this.parts.put("creatures", new ModsCreatures());
		this.parts.put("worlds", new ModsWorlds());
		this.parts.put("biomes", new ModsBiomes());
		this.parts.put("counting", new ModsCounting());
		this.parts.put("dungeons", new ModsDungeons());
		this.parts.put("horizon", new ModsHorizon());
		// The last one: some change how everything looks, like the one that turns the shaders off.
		this.parts.put("keys", new KeysInTheMenu(this.pad, () -> ModKeys.of(Minecraft.getInstance().options.keyMappings)));
	}

	static boolean isFromAMod(final Identifier id) {
		return !id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE);
	}

	/** @param height of the point they look at, two blocks away */
	static void toTheirPlaces(final double height) {
		for (int slot = 0; slot < STANDS_AT.length; slot++) {
			Arena.teleport(slot, STANDS_AT[slot], 0.0, 0.5, STANDS_AT[slot], height, 2.5);
		}
	}

	@Override
	boolean usesArena() {
		return true;
	}

	@Override
	void write() {
		this.at(0L, "remember the settings of the mods", () -> KeptFiles.restoreOnExit("config"));
		this.at(500L, "world rules", Arena::prepareWorld);
		this.at(500L, "an empty arena", Arena::clear);
		this.padForHost(this.host);
		this.at(500L, "wait for a smooth frame rate", () -> Harness.holdUntilStable("1p with mods", 60_000L));
		this.measure(100L, "1p-with-mods", 3_000L);
		this.capture(100L, "alone");
		this.join(this.pad);
		this.at(100L, "both to their places", () -> toTheirPlaces(1.0));
		this.at(500L, "wait for a smooth frame rate", () -> Harness.holdUntilStable("2p with mods", 60_000L));
		this.measure(100L, "2p-with-mods", 3_000L);
		this.capture(100L, "together");
		this.includeChosen(this.parts);
		this.tap(100L, this.pad, PadButton.START, "P2 can still pause");
		this.at(300L, "check it", () -> Checks.check("still-playing", Players.get(1).gui.screen() instanceof PauseScreen, "P2 screen " + Players.get(1).gui.screen()));
	}
}
