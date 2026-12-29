package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.context.Couch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;

/** Players far apart, hundreds of entities, particles and a TNT chain, with the frame rate of each. */
final class GameplayStress extends Steps {
	@Override
	void write() {
		this.farApart();
		this.manyEntities();
		this.tntChain();
		this.at(3_000L, "clean up", () -> {
			Harness.command("kill @e[tag=couch_stress]");
			Harness.command("kill @e[type=minecraft:item]");
			Arena.toViewpoints();
		});
		this.measure(3_000L, "4p-after-stress", 5_000L);
	}

	private void farApart() {
		this.at(300L, "render distance 16, everyone 400 blocks apart", () -> {
			Players.changeOptions(options -> {
				options.renderDistance().set(16);
				// This is what sends it to the server, as closing the video settings does.
				options.save();
			});
			Harness.command("gamemode spectator @a");
			Arena.teleport(0, 0.5, 40.0, -399.5, 0.5, 0.0, -600.5);
			Arena.teleport(1, 400.5, 40.0, 0.5, 600.5, 0.0, 0.5);
			Arena.teleport(2, -399.5, 40.0, 0.5, -600.5, 0.0, 0.5);
			Arena.teleport(3, 0.5, 40.0, 400.5, 0.5, 0.0, 600.5);
		});
		this.at(1_000L, "measure while chunks load", () -> FrameTimes.begin("4p-spread-rd16-loading"));
		// Four new areas at render distance 16 are thousands of chunks for the integrated server to generate.
		this.at(500L, "wait until every player has 500 chunks", () -> Harness.holdUntil("terrain for everyone", 120_000L, () -> fewestChunks() >= 500));
		this.at(200L, "check the render distances", () -> {
			FrameTimes.end();
			checkViewDistances(16);
		});
		this.capture(2_000L, "g22-4p-spread-rd16");
		this.measure(200L, "4p-spread-rd16", 5_000L);
	}

	private static int fewestChunks() {
		return Couch.contexts().stream().mapToInt(player -> player.player().level().getChunkSource().getLoadedChunksCount()).min().orElse(0);
	}

	/** The server sends each player chunks only as far as the render distance that player's client last reported. */
	private static void checkViewDistances(final int expected) {
		IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
		Players.forEach(slot -> {
			String name = Players.name(slot);
			server.execute(() -> {
				ServerPlayer player = server.getPlayerList().getPlayerByName(name);
				int requested = player == null ? -1 : player.requestedViewDistance();
				check("view-distance-" + Players.tag(slot), requested == expected, name + " asked for " + requested + " (expected " + expected + ")");
			});
		});
	}

	private void manyEntities() {
		this.at(300L, "back to the arena, 400 chickens", () -> {
			Harness.command("gamemode creative @a");
			Arena.toViewpoints();
			for (int i = 0; i < 400; i++) {
				Arena.summon("chicken", -10 + i % 20, 6 + i / 100, -10 + i / 20 % 20, "NoAI:1b,Silent:1b,Invulnerable:1b,Tags:[\"couch_stress\"]");
			}
		});
		this.at(1_000L, "wait for the arena", () -> Harness.holdUntilStable("arena with 400 chickens", 90_000L));
		this.measure(500L, "4p-400-entities", 5_000L);
		this.at(200L, "measure with particles too", () -> FrameTimes.begin("4p-entities-particles"));
		for (int i = 0; i < 5; i++) {
			this.at(i == 0 ? 0L : 1_000L, "particles", () -> {
				Arena.particles("flame", 3, "8 3 8 0.01 3000");
				Arena.particles("cherry_leaves", 6, "10 4 10 0 1500");
			});
		}

		this.capture(100L, "g23-4p-stress");
		this.at(900L, "measured", FrameTimes::end);
	}

	private void tntChain() {
		this.at(200L, "a wall of TNT in front of P4", () -> {
			Arena.fill(-4, 0, 28, 4, 1, 32, "tnt");
			Arena.set(0, 2, 30, "redstone_block");
			Arena.lookFromViewpoint(3, 0.5, 1.0, 30.5);
		});
		this.at(500L, "measure the TNT", () -> FrameTimes.begin("4p-tnt-chain"));
		this.capture(4_000L, "g24-4p-tnt-chain");
		this.at(3_500L, "measured", FrameTimes::end);
	}
}
