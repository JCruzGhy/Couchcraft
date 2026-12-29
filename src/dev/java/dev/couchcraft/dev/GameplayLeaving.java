package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.context.Guests;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.context.Viewport;
import dev.couchcraft.dev.mixin.SoundEngineAccessor;
import dev.couchcraft.dev.mixin.SoundManagerAccessor;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.UnderLiquidAmbientSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;

/** Back to one player, which should perform like at the start. */
final class GameplayLeaving extends Steps {
	private final Viewports viewports = new Viewports();

	@Override
	void write() {
		this.at(500L, "P3 and P4 leave", () -> {
			Guests.requestRemove(Players.get(2));
			Guests.requestRemove(Players.get(3));
		});
		this.capture(3_000L, "g25-2p-after-leave");
		this.at(100L, "check who is left", () -> Players.checkCount("players-after-leave", 2));
		this.at(300L, "P2 moves to the top screen", () -> {
			this.viewports.remember();
			ScreenLayout.move(Players.get(1), 0);
		});
		this.capture(1_500L, "g25b-2p-p2-on-top");
		this.at(100L, "check who has what", () -> {
			this.viewports.check("swap-2p-P1", 0, 1);
			this.viewports.check("swap-2p-P2", 1, 0);
		});
		// A player joining after a move takes the next free screen; the moved players keep theirs.
		this.at(300L, "P3 joins after the move", Players::addGuest);
		this.at(500L, "wait for P3", () -> Harness.holdUntil("P3 in the world", 60_000L, () -> Players.areIn(3)));
		this.capture(1_500L, "g25c-3p-joined-after-move");
		this.at(100L, "check who has what", () -> {
			List<Integer> order = ScreenLayout.players().stream().map(player -> player.slot + 1).toList();
			check("swap-join-order", order.equals(List.of(2, 1, 3)), "players by screen " + order + " (expected [2, 1, 3])");
			Viewport p3 = Players.get(2).viewport();
			check("swap-join-viewport", p3.x() > 0 && p3.y() > 0, "P3 at " + p3 + " (expected bottom right)");
		});
		this.at(500L, "P3 leaves again", () -> Guests.requestRemove(Players.get(2)));
		this.at(500L, "P2 into the water tank", () -> {
			// Without any volume it wouldn't even start.
			Players.changeOptions(options -> options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.01));
			Arena.teleport(1, 0.5, 1.0, 0.5, 0.5, 2.0, -8.5);
		});
		this.at(100L, "wait for the sound of the water", () -> Harness.holdUntil("P2 hears it", 10_000L, () -> waterSounds() > 0));
		this.at(500L, "P2 leaves", () -> Guests.requestRemove(Players.get(1)));
		this.capture(3_000L, "g26-1p-end");
		this.at(100L, "check who is left", () -> {
			Players.checkCount("players-at-end", 1);
			check("sounds-end-with-p2", waterSounds() == 0, waterSounds() + " sounds of the water P2 was in (expected 0)");
		});
		this.measure(200L, "1p-end", 5_000L);
	}

	/** Those of whoever is under water, which P1 isn't. */
	private static long waterSounds() {
		SoundEngine engine = ((SoundManagerAccessor)Minecraft.getInstance().getSoundManager()).couchcraft$engine();
		return ((SoundEngineAccessor)engine).couchcraft$tickingSounds().stream().filter(UnderLiquidAmbientSoundInstance.class::isInstance).count();
	}
}
