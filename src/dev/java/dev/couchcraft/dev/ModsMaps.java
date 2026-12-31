package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import dev.couchcraft.mixin.access.KeyMappingAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.sdl.SDLGamepad;

/** Xaero's maps with two players: each with their own on screen, and the other on it. */
final class ModsMaps extends Steps {
	private static final String MINIMAP = "xaero.hud.minimap.BuiltInHudModules";

	private final VirtualPad host;
	private final VirtualPad pad;
	private double lookedAt;

	ModsMaps(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		this.at(100L, "a few blocks apart, looking to different sides", () -> {
			Arena.clear();
			Arena.teleport(0, 0.5, 0.0, 0.5, 0.5, 1.0, 10.5);
			Arena.teleport(1, 14.5, 0.0, 0.5, 24.5, 1.0, 0.5);
		});
		this.capture(3_000L, "maps-minimaps");
		this.tap(100L, this.pad, PadButton.BACK, "P2 presses BACK");
		this.capture(500L, "maps-menu");
		this.tap(100L, this.pad, PadButton.B, "P2 closes the menu");
		this.pressKey(1, "gui.xaero_enlarge_map", "P2 makes the minimap larger");
		this.capture(500L, "maps-p2-large");
		this.pressKey(1, "gui.xaero_enlarge_map", "P2 makes it smaller");
		this.at(500L, "check it is", () -> check("maps-p2-small-again", !isLarge(1), "P2's is large: " + isLarge(1)));
		this.capture(100L, "maps-p2-small");
		this.pressKey(0, "gui.xaero_open_map", "P1 opens the map");
		this.capture(2_500L, "maps-p1");
		this.at(0L, "where P1 looks", () -> this.lookedAt = lookedAt(0));
		this.push(100L, this.host, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 1.0F, 500L, "P1 moves the map with the stick");
		this.at(200L, "check it moved, and the cursor did not", () -> {
			ScreenPosition cursor = Players.cursor(0);
			Screen map = Players.get(0).gui.screen();
			check("maps-stick", lookedAt(0) > this.lookedAt + 5.0, "from " + this.lookedAt + " to " + lookedAt(0));
			check("maps-cursor", Math.abs(cursor.x() - map.width / 2) <= 1 && Math.abs(cursor.y() - map.height / 2) <= 1, "it is at " + cursor);
		});
		this.push(100L, this.host, SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY, 1.0F, 200L, "P1 zooms out");
		this.capture(800L, "maps-p1-moved");
		this.tap(100L, this.host, PadButton.Y, "P1 presses Y");
		this.capture(500L, "maps-p1-options");
		this.at(100L, "P1 opens it again", () -> Players.openScreen(0, null));
		this.pressKey(0, "gui.xaero_open_map", "P1 opens the map again");
		this.at(1_000L, "a while", () -> { });
		this.pressKey(1, "gui.xaero_open_map", "P2 opens it too");
		this.capture(2_500L, "maps-both");
		this.at(100L, "P1 closes it", () -> Players.openScreen(0, null));
		this.capture(1_500L, "maps-p2");
		this.at(100L, "P2 closes it", () -> Players.openScreen(1, null));
	}

	private void pressKey(final int slot, final String name, final String label) {
		this.at(100L, label, () -> Players.as(slot, minecraft -> {
			KeyMapping key = KeyMapping.get(name);
			key.setDown(true);
			KeyMappingAccessor access = (KeyMappingAccessor)key;
			access.couchcraft$setClickCount(access.couchcraft$clickCount() + 1);
		}));
		this.at(100L, label + " (released)", () -> Players.as(slot, minecraft -> KeyMapping.get(name).setDown(false)));
	}

	/** The east of the middle of the map that player has open. */
	private static double lookedAt(final int slot) {
		return (double)InsideMods.field(Players.get(slot).gui.screen(), "cameraX");
	}

	private static boolean isLarge(final int slot) {
		boolean[] large = new boolean[1];
		Players.as(slot, minecraft -> {
			Object module = InsideMods.field(InsideMods.type(MINIMAP), "MINIMAP");
			Object processor = InsideMods.call(InsideMods.call(module, "getCurrentSession"), "getProcessor");
			large[0] = (boolean)InsideMods.call(processor, "isEnlargedMap");
		});
		return large[0];
	}
}
