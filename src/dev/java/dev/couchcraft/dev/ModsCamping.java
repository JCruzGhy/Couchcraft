package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.decoration.painting.Painting;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLGamepad;

/** Healing Campfire: only who is next to the fire gets better. Cycle Paintings: P2 changes the one on a wall, and both see it. */
final class ModsCamping extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	/** Farther than its fire heals with the settings we play with, 6 blocks. */
	private static final double AWAY = 14.5;
	private static final long HEAL_TIMEOUT_MILLIS = 10_000L;

	private final VirtualPad pad;
	private String before = "";

	ModsCamping(final VirtualPad pad) {
		this.pad = pad;
	}

	@Override
	void write() {
		if (FabricLoader.getInstance().isModLoaded("healingcampfire")) {
			this.sitByTheFire();
		}

		if (FabricLoader.getInstance().isModLoaded("cyclepaintings")) {
			this.changeThePainting();
		}
	}

	private void sitByTheFire() {
		this.at(100L, "a fire next to P2", () -> {
			Arena.clear();
			Harness.command("clear @a");
			Harness.command("effect clear @a");
			Harness.command("gamemode survival @a");
			Arena.set(7, 0, 3, "campfire[lit=true]");
			Arena.teleport(0, 7.5 - AWAY, 0.0, 0.5, 7.5, 1.0, 2.5);
			Arena.teleport(1, 7.5, 0.0, 0.5, 7.5, 1.0, 2.5);
		});
		this.at(100L, "wait for the fire", () -> Harness.holdUntil("P2 getting better", HEAL_TIMEOUT_MILLIS, () -> isHealing(1)));
		this.at(3_000L, "check only P2 is", () -> check("camping-only-p2-heals", isHealing(1) && !isHealing(0), "P1 " + isHealing(0) + ", P2 " + isHealing(1)));
		this.capture(100L, "camping-fire");
		this.at(100L, "the fire goes", () -> {
			Arena.clear();
			Harness.command("effect clear @a");
			Harness.command("gamemode creative @a");
		});
	}

	private void changeThePainting() {
		this.at(500L, "a wall, and paintings for P2", () -> {
			Arena.fill(3, 0, 4, 11, 5, 4, "stone_bricks");
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with painting 8");
			Arena.teleport(0, 3.5, 0.0, -2.5, 7.5, 2.0, 4.0);
			Arena.teleport(1, 7.5, 0.0, 0.5, 7.5, 1.5, 4.0);
		});
		this.use("P2 hangs one");
		this.at(1_000L, "remember it", () -> this.before = String.valueOf(painting(1)));
		this.use("P2 changes it");
		this.at(1_000L, "check both see another", () -> check(
			"camping-painting", painting(1) != null && painting(1).equals(painting(0)) && !painting(1).equals(this.before),
			"from " + this.before + " to " + painting(1) + ", and P1 sees " + painting(0)
		));
		this.capture(100L, "camping-painting");
		this.at(100L, "it goes", () -> {
			Harness.command("clear @a");
			Arena.clear();
			ModsSuite.toTheirPlaces(1.0);
		});
	}

	private void use(final String label) {
		this.at(500L, label, () -> this.pad.trigger(LEFT_TRIGGER, true));
		this.at(100L, label + " (released)", () -> this.pad.trigger(LEFT_TRIGGER, false));
	}

	private static boolean isHealing(final int slot) {
		return Players.get(slot).player().hasEffect(MobEffects.REGENERATION);
	}

	/** Which one there is on the wall, as that player sees it. */
	private static @Nullable String painting(final int slot) {
		return Players.get(slot).player().level().getEntitiesOfClass(Painting.class, Players.get(slot).player().getBoundingBox().inflate(16.0)).stream()
			.findFirst()
			.map(painting -> painting.getVariant().getRegisteredName())
			.orElse(null);
	}
}
