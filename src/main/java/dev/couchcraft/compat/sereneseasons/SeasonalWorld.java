package dev.couchcraft.compat.sereneseasons;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.util.Comparator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Serene Seasons gives the grass the color of the season if the player is in a world that has them, and asks from the threads that make the
 * terrain. A guest who is coming in is in none, and that closed the game. For them it is the world of whoever is in the Overworld.
 */
public final class SeasonalWorld {
	private static volatile @Nullable Level current;

	private SeasonalWorld() {
	}

	/** On the render thread, in every tick. */
	public static void update() {
		current = Couch.contexts().stream()
			.map(PlayerContext::player)
			.filter(player -> player != null)
			.map(Player::level)
			.min(Comparator.comparing(level -> level.dimension() != Level.OVERWORLD))
			.orElse(null);
	}

	/** From any thread. Null until somebody has been in a world for a tick. */
	public static @Nullable Level current() {
		return current;
	}

	/** Whether time has already gone by in the dimension of the player who is live, because somebody before them is there too. */
	public static boolean hasTicked() {
		PlayerContext live = Couch.current();
		return Couch.isGuestActive() && live.player() != null && Couch.contexts().stream()
			.filter(player -> player.slot < live.slot && player.player() != null)
			.anyMatch(player -> player.player().level().dimension() == live.player().level().dimension());
	}
}
