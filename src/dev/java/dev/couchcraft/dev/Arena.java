package dev.couchcraft.dev;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * A floor with one of everything that is drawn in its own way, always built the same.
 * <p>
 * Coordinates are relative to its middle, with y = 0 on top of the floor. Block entities are to the north (z -8), fluids and
 * translucency to the east (x +8), misc entities and a wall of frames to the west (x -8), mobs to the south (z +8..+12), and a glass
 * water tank in the middle. P1..P4 stand north, east, west and south, each looking at the middle, so translucency and billboards are
 * seen from four sides.
 */
final class Arena {
	private static final Spot[] VIEWPOINTS = {
		new Spot(0.5, 0.0, -15.5, 0.5, 1.0, 0.5), new Spot(16.5, 0.0, 0.5, 0.5, 1.0, 0.5),
		new Spot(-15.5, 0.0, 0.5, 0.5, 1.0, 0.5), new Spot(0.5, 0.0, 16.5, 0.5, 1.0, 0.5)
	};
	/** Mobs stay as they are while the script runs. */
	private static final String STILL = "NoAI:1b,Silent:1b,PersistenceRequired:1b,Invulnerable:1b";
	private static final long TELEPORT_TIMEOUT_MILLIS = 5_000L;

	/** Where the last {@link #teleport} put each slot. */
	private static final Spot[] SENT_TO = new Spot[VIEWPOINTS.length];
	private static BlockPos origin = BlockPos.ZERO;

	private Arena() {
	}

	/** Where a player's feet are, and the point they look at. */
	private record Spot(double x, double y, double z, double lookX, double lookY, double lookZ) {
		Vec3 feet() {
			return Vec3.atLowerCornerOf(origin).add(this.x, this.y, this.z);
		}

		Vec3 look() {
			return Vec3.atLowerCornerOf(origin).add(this.lookX, this.lookY, this.lookZ);
		}
	}

	/** Game rules and a fixed time of day. The Nether and End around (0, 0) are force-loaded so they are ready later. */
	static void prepareWorld() {
		try {
			origin = TestWorld.arenaOrigin();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}

		for (String rule : List.of("advance_time", "advance_weather", "spawn_mobs", "spawn_monsters", "spawn_phantoms", "spawn_patrols", "spawn_wandering_traders")) {
			Harness.command("gamerule " + rule + " false");
		}

		Harness.command("gamerule max_block_modifications 200000");
		Harness.command("gamerule show_advancement_messages true");
		Harness.command("time set 6000");
		Harness.command("weather clear");
		Harness.command("difficulty normal");
		Harness.command("execute in minecraft:the_nether run forceload add -16 -16 15 15");
		Harness.command("execute in minecraft:the_end run forceload add -16 -16 15 15");
		clearEntities();
	}

	/** What the arena had when the world was last open. Twice, because what dies leaves items and small slimes. */
	private static void clearEntities() {
		Harness.command("execute positioned " + coordinates(origin) + " run kill @e[type=!minecraft:player,distance=..64]");
	}

	// ---------------------------------------------------------------- building

	/** Only the floor. */
	static void clear() {
		clearEntities();
		fill(-22, 0, -22, 22, 24, 22, "air");
		fill(-22, -2, -22, 22, -1, 22, "smooth_stone");
	}

	static void build() {
		clear();
		buildBlockEntities();
		buildFluidsAndGlass();
		buildTank();
		buildWall();
		summonLooseEntities();
		summonMobs();
	}

	/** North, facing P1. */
	private static void buildBlockEntities() {
		String[] blocks = {
			"chest[facing=north]",
			"ender_chest[facing=north]",
			"purple_shulker_box",
			"white_banner[rotation=8]{patterns:[{pattern:\"minecraft:cross\",color:\"red\"},{pattern:\"minecraft:border\",color:\"blue\"}]}",
			"oak_sign[rotation=8]{front_text:{has_glowing_text:1b,color:\"lime\",messages:[\"Couchcraft\",\"split screen\",\"sign text\",\"P1 reads this\"]}}",
			"bell[attachment=floor,facing=north]",
			"enchanting_table",
			"beacon",
			"end_portal_frame[eye=true,facing=north]",
			"spawner{SpawnData:{entity:{id:\"minecraft:blaze\"}}}",
			"campfire[lit=true]",
			"dragon_head[rotation=8]",
			"decorated_pot",
			"brewing_stand",
			"end_gateway",
		};
		// Under the beacon, which is in the middle of the row.
		fill(-1, -1, -9, 1, -1, -7, "iron_block");
		for (int i = 0; i < blocks.length; i++) {
			set(-14 + i * 2, 0, -8, blocks[i]);
		}

		set(0, -1, -11, "end_portal");
	}

	/** East, facing P2. */
	private static void buildFluidsAndGlass() {
		fill(6, -1, -10, 10, -1, -6, "water");
		fill(6, -1, -4, 10, -1, -2, "lava");
		set(8, 3, -8, "stone");
		set(8, 4, -8, "water");
		String[] colors = {"red", "blue", "lime", "yellow", "white"};
		for (int i = 0; i < colors.length; i++) {
			fill(8, 0, 1 + i, 8, 3, 1 + i, colors[i] + "_stained_glass");
		}

		String[] translucent = {"ice", "slime_block", "honey_block", "tinted_glass", "glass"};
		for (int i = 0; i < translucent.length; i++) {
			set(6 + i, 0, 7, translucent[i]);
		}

		// A Nether portal.
		fill(8, -1, 8, 8, 3, 11, "obsidian");
		fill(8, 0, 9, 8, 2, 10, "air");
		set(8, 0, 9, "fire");
	}

	/** Middle: glowing and swimming mobs in a glass tank, seen from four sides. */
	private static void buildTank() {
		fill(-2, 0, -2, 2, 3, 2, "glass");
		fill(-1, 0, -1, 1, 3, 1, "water");
		summon("glow_squid", 0, 1, 0, STILL);
		summon("tropical_fish", 0, 2, 0, STILL);
	}

	/** West, facing P3. */
	private static void buildWall() {
		fill(-7, 0, -4, -7, 3, 4, "stone_bricks");
		hang("item_frame", -8, 1, -3, "Facing:4b,Item:{id:\"minecraft:compass\",count:1}");
		hang("glow_item_frame", -8, 1, -2, "Facing:4b,Item:{id:\"minecraft:clock\",count:1}");
		hang("painting", -8, 2, 0, "facing:1b,variant:\"minecraft:kebab\"");
		hang("painting", -8, 1, 3, "facing:1b,variant:\"minecraft:wanderer\"");
	}

	/** West, in front of the wall. */
	private static void summonLooseEntities() {
		summon(
			"armor_stand", -11, 0, -8,
			"ShowArms:1b,Rotation:[90f,0f],equipment:{head:{id:\"minecraft:diamond_helmet\",count:1,components:{\"minecraft:enchantments\":{\"minecraft:protection\":1}}},chest:{id:\"minecraft:netherite_chestplate\",count:1},mainhand:{id:\"minecraft:trident\",count:1}}"
		);
		summon("mannequin", -11, 0, -6, "Rotation:[90f,0f]");
		summon("text_display", -11, 2, -4, "text:\"Faces every camera\",billboard:\"center\"");
		summon("item_display", -11, 1, -2, "item:{id:\"minecraft:diamond_sword\",count:1},billboard:\"vertical\"");
		summon("block_display", -11, 0, 0, "block_state:\"minecraft:diamond_block\"");
		set(-11, 0, 2, "rail");
		summon("chest_minecart", -11, 0, 2, "");
		summon("oak_chest_boat", -11, 0, 4, "Rotation:[90f,0f]");
		summon("end_crystal", -11, 0, 7, "ShowBottom:1b,beam_target:" + nbt(at(-11, 8, 7)));
		summon("falling_block", -13, 2, -8, "BlockState:\"minecraft:red_sand\",NoGravity:1b,Time:-2147483648");
		summon("tnt", -13, 0, -6, "fuse:32000s");
		summon("item", -13, 1, -4, "Item:{id:\"minecraft:golden_apple\",count:1},PickupDelay:32767s,Age:-32768s");
		summon("experience_orb", -13, 1, -2, "Value:7s");
	}

	/** South, facing P4: passive mobs in front, hostile mobs behind, a wither and a ghast. */
	private static void summonMobs() {
		summonRow(
			8, "cow", "pig", "sheep,Color:14b", "chicken", "horse",
			"villager,CustomName:\"Bob\",CustomNameVisible:1b,VillagerData:{profession:\"minecraft:librarian\",level:2,type:\"minecraft:plains\"}",
			"iron_golem", "wolf", "cat", "fox", "panda", "axolotl", "frog", "allay", "sniffer"
		);
		summonRow(
			12, "zombie,equipment:{head:{id:\"minecraft:golden_helmet\",count:1}}", "skeleton,equipment:{mainhand:{id:\"minecraft:bow\",count:1}}",
			"creeper,powered:1b,Tags:[\"couch_creeper\"]", "spider", "enderman,carriedBlockState:\"minecraft:grass_block\",Tags:[\"couch_enderman\"]",
			"slime,Size:1", "blaze", "wither_skeleton", "piglin", "witch", "drowned", "breeze", "bogged", "warden", "shulker"
		);
		summon("wither", 7, 0, 15, STILL + ",Health:150f,Rotation:[0f,0f]");
		summon("ghast", -8, 7, 19, STILL);
	}

	/** @param mobs the type of each, followed by what else it has */
	private static void summonRow(final int z, final String... mobs) {
		for (int i = 0; i < mobs.length; i++) {
			String[] typeAndData = mobs[i].split("(?=,)", 2);
			summon(typeAndData[0], -14 + i * 2, 0, z, STILL + ",Rotation:[0f,0f]" + (typeAndData.length > 1 ? typeAndData[1] : ""));
		}
	}

	// ---------------------------------------------------------------- commands in arena coordinates

	static BlockPos at(final int x, final int y, final int z) {
		return origin.offset(x, y, z);
	}

	private static String coordinates(final BlockPos pos) {
		return pos.getX() + " " + pos.getY() + " " + pos.getZ();
	}

	private static String nbt(final BlockPos pos) {
		return String.format(Locale.ROOT, "[I;%d,%d,%d]", pos.getX(), pos.getY(), pos.getZ());
	}

	static void fill(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2, final String block) {
		Harness.command("fill " + coordinates(at(x1, y1, z1)) + " " + coordinates(at(x2, y2, z2)) + " minecraft:" + block);
	}

	static void set(final int x, final int y, final int z, final String block) {
		set(at(x, y, z), block);
	}

	static void set(final BlockPos pos, final String block) {
		Harness.command("setblock " + coordinates(pos) + " minecraft:" + block);
	}

	static void putInChest(final int x, final int y, final int z, final String item) {
		Harness.command("item replace block " + coordinates(at(x, y, z)) + " container.0 with minecraft:" + item);
	}

	/** @param nbt what goes between the braces */
	static void summon(final String type, final int x, final int y, final int z, final String nbt) {
		Harness.command("summon minecraft:" + type + " " + coordinates(at(x, y, z)) + " {" + nbt + "}");
	}

	/** A creature of any mod, as it comes. */
	static void summonAny(final Identifier type, final int x, final int y, final int z) {
		Harness.command("summon " + type + " " + coordinates(at(x, y, z)) + " {" + STILL + "}");
	}

	/** On a wall. It needs its position twice more: summon reads the data first, and block_pos must be within 16 blocks of the entity. */
	private static void hang(final String type, final int x, final int y, final int z, final String nbt) {
		BlockPos pos = at(x, y, z);
		summon(type, x, y, z, String.format(Locale.ROOT, "Pos:[%dd,%dd,%dd],block_pos:%s,%s", pos.getX(), pos.getY(), pos.getZ(), nbt(pos), nbt));
	}

	/** @param shape the spread, speed and number of the particles */
	static void particles(final String type, final int y, final String shape) {
		Harness.command("particle minecraft:" + type + " " + coordinates(at(0, y, 0)) + " " + shape + " force");
	}

	// ---------------------------------------------------------------- players

	/** Everyone who is playing, to their own side of the arena. */
	static void toViewpoints() {
		for (int slot = 0; slot < VIEWPOINTS.length; slot++) {
			toViewpoint(slot);
		}
	}

	static void toViewpoint(final int slot) {
		teleport(slot, VIEWPOINTS[slot]);
	}

	/** From where they stand at their viewpoint, to look at another point. */
	static void lookFromViewpoint(final int slot, final double lookX, final double lookY, final double lookZ) {
		Spot viewpoint = VIEWPOINTS[slot];
		teleport(slot, new Spot(viewpoint.x, viewpoint.y, viewpoint.z, lookX, lookY, lookZ));
	}

	static void teleport(final int slot, final double x, final double y, final double z, final double lookX, final double lookY, final double lookZ) {
		teleport(slot, new Spot(x, y, z, lookX, lookY, lookZ));
	}

	private static void teleport(final int slot, final Spot spot) {
		SENT_TO[slot] = spot;
		Vec3 feet = spot.feet();
		Vec3 look = spot.look();
		Harness.command(String.format(
			// "facing" turns the target's feet towards the point unless the command is anchored at the eyes.
			Locale.ROOT, "execute in minecraft:overworld anchored eyes run tp %s %.2f %.2f %.2f facing %.2f %.2f %.2f",
			Players.name(slot), feet.x, feet.y, feet.z, look.x, look.y, look.z
		));
	}

	/**
	 * Holds until the slot's client shows its last {@link #teleport}. After a stall the next step can run in the frame right after the
	 * command, before the client has the teleport, and a pad press would then use the old aim.
	 */
	static void holdForTeleport(final int slot) {
		Harness.holdUntil("P" + (slot + 1) + " sees the teleport", TELEPORT_TIMEOUT_MILLIS, () -> {
			LocalPlayer player = Players.get(slot).player();
			if (player == null || player.position().distanceToSqr(SENT_TO[slot].feet()) > 1.0E-3) {
				return false;
			}

			Vec3 wanted = SENT_TO[slot].look().subtract(player.getEyePosition()).normalize();
			return player.getViewVector(1.0F).dot(wanted) > 0.999;
		});
	}
}
