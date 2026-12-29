package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.logging.LogUtils;
import dev.couchcraft.input.PadButton;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLGamepad;
import org.slf4j.Logger;

/** P2 places, breaks and uses blocks with a controller, and everyone sees the world change. */
final class GameplayBlocks extends Steps {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	private static final int RIGHT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_RIGHT_TRIGGER;

	private final VirtualPad pad;
	private @Nullable BlockPos placedAt;
	private @Nullable BlockPos brokenAt;

	GameplayBlocks(final VirtualPad pad) {
		this.pad = pad;
	}

	@Override
	void write() {
		this.placeAndBreak();
		this.openChest();
		this.readMap();
		this.explosion();
	}

	private void placeAndBreak() {
		this.at(500L, "P2 holds stone and looks at the floor", () -> {
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with minecraft:stone 64");
			Arena.lookFromViewpoint(1, 16.5, -0.5, 3.5);
			Arena.holdForTeleport(1);
		});
		this.at(300L, "remember where the block goes", () -> {
			BlockHitResult aim = aimedBlock(1);
			this.placedAt = aim == null ? null : aim.getBlockPos().relative(aim.getDirection());
			logAim();
		});
		this.pull(100L, LEFT_TRIGGER, 120L, "P2 pulls LT (place)");
		this.capture(1_000L, "g06-p2-places-stone");
		this.at(100L, "check everyone sees it", () -> checkBlock("pad-place", this.placedAt, state -> state.is(Blocks.STONE), "stone"));
		// What P2 aims at now: at a low frame rate LT can stay down past the use delay and place a second block in front.
		this.at(200L, "remember which block P2 breaks", () -> this.brokenAt = aimedBlock(1) == null ? null : aimedBlock(1).getBlockPos());
		this.pull(100L, RIGHT_TRIGGER, 120L, "P2 pulls RT (break)");
		this.at(1_000L, "check it's gone for everyone", () -> checkBlock("pad-break", this.brokenAt, BlockState::isAir, "air"));
		// Planks, not the stone from before: by hand, stone takes too long to crack.
		this.at(300L, "planks for a survival P2", () -> {
			Harness.command("gamemode survival " + Players.name(1));
			if (this.brokenAt != null) {
				Arena.set(this.brokenAt, "oak_planks");
			}
		});
		this.at(500L, "P2 holds RT", () -> this.pad.trigger(RIGHT_TRIGGER, true));
		this.capture(1_300L, "g07-p2-breaks-planks");
		this.at(300L, "P2 lets go", () -> {
			this.pad.trigger(RIGHT_TRIGGER, false);
			Harness.command("gamemode creative " + Players.name(1));
		});
	}

	private void openChest() {
		this.at(500L, "a chest in front of P2", () -> {
			Arena.set(13, 0, 0, "chest[facing=east]");
			Arena.putInChest(13, 0, 0, "diamond 5");
			Arena.lookFromViewpoint(1, 13.5, 0.5, 0.5);
			Arena.holdForTeleport(1);
		});
		this.pull(300L, LEFT_TRIGGER, 120L, "P2 pulls LT (open it)");
		this.capture(1_000L, "g08-p2-chest");
		this.at(100L, "check who has it open", () -> {
			check("pad-open-chest", Players.get(1).gui.screen() instanceof AbstractContainerScreen<?>, "P2 screen " + Players.get(1).gui.screen());
			check("chest-only-P2", Players.get(0).gui.screen() == null, "P1 screen " + Players.get(0).gui.screen());
		});
		this.tap(200L, this.pad, PadButton.B, "P2 presses B (close)");
	}

	private void readMap() {
		this.at(500L, "P2 holds an empty map and looks up", () -> {
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with minecraft:map");
			Arena.lookFromViewpoint(1, 6.5, 6.0, 0.5);
			Arena.holdForTeleport(1);
		});
		this.pull(300L, LEFT_TRIGGER, 120L, "P2 pulls LT (make a map)");
		this.at(2_000L, "check they have it, look down", () -> {
			boolean hasMap = Players.get(1).player().getInventory().contains(stack -> stack.is(Items.FILLED_MAP));
			check("pad-use-map", hasMap, "P2 has a filled map = " + hasMap);
			Arena.lookFromViewpoint(1, 15.5, 0.0, 0.5);
		});
		// Creative keeps the empty map in hand and puts the filled one in the next slot.
		this.tap(300L, this.pad, PadButton.RB, "P2 presses RB (the filled map)");
		this.capture(2_000L, "g09-p2-reads-map");
		this.tap(300L, this.pad, PadButton.LB, "P2 presses LB (the empty map)");
	}

	private void explosion() {
		this.at(300L, "TNT, lightning and fireworks", () -> {
			Arena.lookFromViewpoint(1, 6.5, 6.0, 0.5);
			Arena.summon("tnt", -12, 0, -12, "fuse:30s");
			Arena.summon("lightning_bolt", -12, 0, 12, "");
			for (int x = -4; x <= 4; x += 4) {
				Arena.summon(
					"firework_rocket", x, 2, 4,
					"LifeTime:20,FireworksItem:{id:\"minecraft:firework_rocket\",count:1,components:{\"minecraft:fireworks\":{explosions:[{shape:\"large_ball\",colors:[I;16711680,65280],has_twinkle:1b}],flight_duration:1b}}}"
				);
			}
		});
		this.capture(2_200L, "g10-4p-explosion");
		this.at(1_000L, "check everyone sees the crater", () -> checkBlock("tnt-crater", Arena.at(-12, -1, -12), BlockState::isAir, "air"));
		this.at(100L, "P2 to their viewpoint", () -> Arena.toViewpoint(1));
	}

	private void pull(final long delay, final int trigger, final long millis, final String label) {
		this.at(delay, label, () -> this.pad.trigger(trigger, true));
		this.at(millis, label + " (released)", () -> this.pad.trigger(trigger, false));
	}

	private static @Nullable BlockHitResult aimedBlock(final int slot) {
		HitResult[] hit = new HitResult[1];
		Players.as(slot, minecraft -> hit[0] = minecraft.hitResult);
		return hit[0] instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK ? block : null;
	}

	/** Everything that decides whether P2's trigger does something, for when a check fails. */
	private static void logAim() {
		Players.as(1, minecraft -> LOGGER.info(
			"[Couchcraft/dev] P2 aims at {} from {} towards {}, reach {}, mode {}",
			minecraft.hitResult == null ? "nothing" : minecraft.hitResult.getType() + " " + minecraft.hitResult.getLocation(),
			minecraft.player.getEyePosition(),
			minecraft.player.getViewVector(1.0F),
			minecraft.player.blockInteractionRange(),
			minecraft.gameMode.getPlayerMode()
		));
	}

	/** The block as the server sees it, and as every overworld player's own copy of the world has it. */
	private static void checkBlock(final String name, final @Nullable BlockPos pos, final Predicate<BlockState> expected, final String what) {
		if (pos == null) {
			check(name, false, "no target position (P2 aimed at nothing)");
			return;
		}

		IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
		server.execute(() -> checkState(name + "-server", pos, server.overworld().getBlockState(pos), expected, what));
		Players.forEach(slot -> Players.as(slot, minecraft -> checkState(name + "-" + Players.tag(slot), pos, minecraft.level.getBlockState(pos), expected, what)));
	}

	private static void checkState(final String name, final BlockPos pos, final BlockState state, final Predicate<BlockState> expected, final String what) {
		check(name, expected.test(state), pos.toShortString() + " is " + state + " (expected " + what + ")");
	}
}
