package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import org.lwjgl.sdl.SDLGamepad;

/** The mods that add sounds. There is one pair of speakers: being together can't make everything sound twice, nor being apart start it again. */
final class ModsListening extends Steps {
	private static final long WALK_MILLIS = 3_000L;
	private static final String STEPS = "presencefootsteps";
	private static final String AIR = "ambientsounds";

	private final VirtualPad pad;
	private final List<String> heard = new ArrayList<>();
	private final SoundEventListener listener = (sound, event, range, loaded) -> this.hear(sound);
	private long alone;
	private long airTogether;

	ModsListening(final VirtualPad pad) {
		this.pad = pad;
	}

	private void hear(final SoundInstance sound) {
		this.heard.add(sound.getIdentifier().getNamespace());
	}

	private long count(final String mod) {
		return this.heard.stream().filter(mod::equals).count();
	}

	@Override
	void write() {
		this.at(100L, "some volume", () -> {
			Arena.clear();
			PlayingSounds.turnOn();
			Minecraft.getInstance().getSoundManager().addListener(this.listener);
			Harness.command("gamemode survival @a");
			Arena.teleport(0, 0.5, 0.0, -18.5, 0.5, 1.0, 0.5);
			Arena.teleport(1, 15.5, 0.0, 15.5, 15.5, 1.0, -15.5);
		});
		this.walk("P2 walks far from P1");
		this.at(100L, "count them", () -> {
			this.alone = this.count(STEPS);
			this.airTogether = this.count(AIR);
			Arena.teleport(0, 3.5, 0.0, 0.5, 0.5, 1.0, 0.5);
			Arena.teleport(1, 0.5, 0.0, 6.5, 0.5, 1.0, -15.5);
		});
		this.walk("P2 walks next to P1");
		this.at(100L, "check they sound once", () -> check(
			"steps-once", this.count(STEPS) > 0 && this.count(STEPS) < this.alone * 1.5, this.alone + " steps far from P1, " + this.count(STEPS) + " next to them"
		));
		this.at(100L, "P2 to the Nether", () -> {
			// It is a long way down.
			Harness.command("gamemode creative " + Players.name(1));
			Harness.command("execute in minecraft:the_nether run tp " + Players.name(1) + " 0 100 0");
		});
		this.at(3_000L, "listen", this.heard::clear);
		this.at(WALK_MILLIS, "check the air doesn't start again and again", () -> check(
			"air-goes-on", this.count(AIR) <= this.airTogether + 3, this.airTogether + " started while together, " + this.count(AIR) + " with P2 in the Nether"
		));
		this.at(100L, "silence again", () -> {
			Minecraft.getInstance().getSoundManager().removeListener(this.listener);
			PlayingSounds.turnOff();
			Harness.command("gamemode creative @a");
			ModsSuite.toTheirPlaces(1.0);
		});
		this.at(500L, "wait for P2", () -> Harness.holdUntilStable("P2 back", 60_000L));
	}

	private void walk(final String label) {
		this.at(1_500L, "listen", this.heard::clear);
		this.push(0L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, -1.0F, WALK_MILLIS, label);
	}
}
