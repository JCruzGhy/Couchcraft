package dev.couchcraft.dev;

import dev.couchcraft.context.Guests;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.profile.Profile;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Guests who come in without going through the menus, each with a controller of their own, in the scripts that aren't about that. */
final class Arrivals {
	/** They stay connected when their player leaves, for the next one. */
	private static final List<VirtualPad> PADS = new ArrayList<>();
	private static final Map<VirtualPad, Profile> COMING = new LinkedHashMap<>();

	private Arrivals() {
	}

	static void add(final Profile profile) {
		VirtualPad pad = PADS.stream().filter(Arrivals::isSpare).findFirst().orElseGet(Arrivals::connectAnother);
		COMING.put(pad, profile);
	}

	static boolean isComing(final Profile profile) {
		return COMING.containsValue(profile);
	}

	private static boolean isSpare(final VirtualPad pad) {
		Gamepad gamepad = pad.gamepad();
		return !COMING.containsKey(pad) && gamepad != null && gamepad.owner() == null;
	}

	private static VirtualPad connectAnother() {
		VirtualPad pad = new VirtualPad("Virtual Pad of a guest");
		pad.attach();
		PADS.add(pad);
		return pad;
	}

	/** Every frame: the mod takes a moment to see a controller that has just been connected. */
	static void frame() {
		COMING.entrySet().removeIf(coming -> {
			Gamepad gamepad = coming.getKey().gamepad();
			if (gamepad == null) {
				return false;
			}

			Guests.requestAdd(coming.getValue(), gamepad);
			return true;
		});
	}
}
