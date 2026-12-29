package dev.couchcraft.dev;

import static dev.couchcraft.dev.DevChecks.check;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.logging.LogUtils;
import dev.couchcraft.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Guests;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.context.TwoPlayerLayout;
import dev.couchcraft.dev.DevScript.Step;
import dev.couchcraft.gui.NameEntryScreen;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import dev.couchcraft.render.Compositor;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import org.lwjgl.sdl.SDLGamepad;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelResource;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Development-only automation, inert unless {@code -Dcouchcraft.devWorld} is set. Opens (or creates) a test world,
 * plays a short scripted couch session and writes captures of the composited frame to {@code couchcraft-dev/}.
 */
public final class DevHarness {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final @Nullable String WORLD = System.getProperty("couchcraft.devWorld");
	private static final boolean SCRIPT = Boolean.getBoolean("couchcraft.devScript");
	/** {@code session} (joining, input, layouts, leaving), {@code gameplay} or {@code shaders}; see {@link DevGameplay}, {@link DevShaders}. */
	static final String SUITE = System.getProperty("couchcraft.devSuite", "session");
	/** The gameplay and shaders suites use a fixed seed, so captures from different runs show the same terrain. */
	private static final long FIXED_SEED = 26041L;
	/** Written into the worlds the harness creates, with the kind of seed they have; see {@link #openOrCreate}. */
	private static final String WORLD_MARKER = "couchcraft-dev-world.txt";
	private static final String WORLD_SEED = SUITE.equals("session") ? "Seed: random" : "Seed: " + FIXED_SEED;
	private static final long SLOW_FRAME_NANOS = 100_000_000L;
	private static final long SMOOTH_MILLIS = 2_000L;
	private static final DevScript SCRIPT_RUN = new DevScript();
	private static boolean worldRequested;
	private static boolean worldCreated;
	private static @Nullable String pendingCapture;

	private DevHarness() {
	}

	private static long lastFrameNanos;
	private static long smoothSince;
	private static @Nullable String perfLabel;
	private static final long[] PERF_FRAMES = new long[60_000];
	private static int perfCount;

	static final DevPad PAD = new DevPad("Virtual Pad A");
	private static final DevPad PAD_P1 = new DevPad("Virtual Pad B");
	private static final DevPad PAD_P1_SWITCH = new DevPad("Virtual Pad C");
	private static double markX;
	private static double markZ;
	private static float markYaw;
	private static int slotBefore;
	private static String savedName = "";
	private static int savedSlot = -1;
	private static java.util.UUID savedId = new java.util.UUID(0L, 0L);
	/** What to run once the host is in the test world; null when there is nothing left to start. Last: the steps use the pads. */
	private static @Nullable List<Step> nextSteps = suiteSteps();

	private static List<Step> suiteSteps() {
		return switch (SUITE) {
			case "gameplay" -> DevGameplay.steps();
			case "shaders" -> DevShaders.steps();
			default -> sessionSteps();
		};
	}

	private static List<Step> sessionSteps() {
		List<Step> steps = new ArrayList<>();
		steps.add(new Step(1_000L, "attach virtual pad", PAD::attach));
		steps.add(new Step(5_000L, "pad presses START", () -> PAD.button(Gamepad.START, true)));
		steps.add(new Step(5_300L, "pad releases START", () -> PAD.button(Gamepad.START, false)));
		steps.add(new Step(6_300L, "capture profile picker", () -> capture("00-profile-picker")));
		steps.add(new Step(6_800L, "pad presses A (play as suggested profile)", () -> PAD.button(Gamepad.A, true)));
		steps.add(new Step(7_100L, "pad releases A", () -> PAD.button(Gamepad.A, false)));
		steps.add(new Step(14_000L, "capture 2p-stacked", () -> capture("01-2p-stacked")));
		steps.add(new Step(14_200L, "lift Player2 into open air", () -> asGuest(1, minecraft -> serverCommand("execute as " + minecraft.player.getGameProfile().name() + " at @s run tp @s ~ 200 ~"))));
		steps.add(new Step(14_500L, "pad walks forward (left stick)", () -> {
			mark();
			PAD.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, -1.0F);
		}));
		steps.add(new Step(16_000L, "pad stops walking", () -> {
			PAD.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, 0.0F);
			checkMovement("pad-walks", 0.5, 0.0);
		}));
		steps.add(new Step(16_500L, "pad looks right (right stick)", () -> {
			mark();
			PAD.axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX, 0.8F);
		}));
		steps.add(new Step(17_500L, "pad stops looking", () -> {
			PAD.axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX, 0.0F);
			checkMovement("pad-looks", 0.0, 10.0);
		}));
		steps.add(new Step(18_000L, "pad presses RB", () -> {
			asGuest(1, minecraft -> slotBefore = minecraft.player.getInventory().getSelectedSlot());
			PAD.button(Gamepad.RB, true);
		}));
		steps.add(new Step(18_300L, "pad releases RB", () -> {
			PAD.button(Gamepad.RB, false);
			asGuest(1, minecraft -> {
				int slot = minecraft.player.getInventory().getSelectedSlot();
				check("pad-hotbar", slot == slotBefore + 1, "P2 hotbar slot " + slotBefore + " -> " + slot + " (expected +1)");
			});
		}));
		steps.add(new Step(19_000L, "pad presses Y (inventory)", () -> PAD.button(Gamepad.Y, true)));
		steps.add(new Step(19_300L, "pad releases Y", () -> PAD.button(Gamepad.Y, false)));
		steps.add(new Step(20_000L, "pad moves cursor", () -> {
			PAD.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, -0.7F);
			PAD.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, 0.5F);
		}));
		steps.add(new Step(20_400L, "pad stops cursor", () -> {
			PAD.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.0F);
			PAD.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, 0.0F);
		}));
		steps.add(new Step(21_000L, "capture guest inventory with pad cursor", () -> capture("02-guest-inventory")));
		steps.add(new Step(21_500L, "pad presses B (close)", () -> PAD.button(Gamepad.B, true)));
		steps.add(new Step(21_800L, "pad releases B", () -> {
			PAD.button(Gamepad.B, false);
			asGuest(1, minecraft -> check("pad-closes-menu", minecraft.gui.screen() == null, "P2 screen after B = " + minecraft.gui.screen()));
		}));
		steps.add(new Step(22_500L, "layout side by side", () -> {
			CouchConfig.get().twoPlayerLayout = TwoPlayerLayout.SIDE_BY_SIDE;
			ScreenLayout.markDirty();
		}));
		steps.add(new Step(22_600L, "pad clicks R3 (sneak)", () -> PAD.button(Gamepad.R3, true)));
		steps.add(new Step(22_800L, "pad releases R3", () -> PAD.button(Gamepad.R3, false)));
		steps.add(new Step(23_100L, "P2 sneaks and opens the inventory", () -> {
			checkSneaking("sneak", true);
			PAD.button(Gamepad.Y, true);
		}));
		steps.add(new Step(23_300L, "pad releases Y", () -> PAD.button(Gamepad.Y, false)));
		steps.add(new Step(23_600L, "pad presses B (close)", () -> PAD.button(Gamepad.B, true)));
		steps.add(new Step(23_800L, "pad releases B", () -> PAD.button(Gamepad.B, false)));
		steps.add(new Step(24_100L, "P2 still sneaks and clicks R3 again", () -> {
			checkSneaking("sneak-after-menu", true);
			PAD.button(Gamepad.R3, true);
		}));
		steps.add(new Step(24_300L, "pad releases R3", () -> PAD.button(Gamepad.R3, false)));
		steps.add(new Step(24_600L, "P2 stands", () -> checkSneaking("sneak-off", false)));
		steps.add(new Step(25_000L, "capture 2p side by side", () -> capture("03-2p-side")));
		steps.add(new Step(26_000L, "add two keyboard-less guests", () -> {
			CouchConfig.get().twoPlayerLayout = TwoPlayerLayout.STACKED;
			addGuest();
		}));
		steps.add(new Step(26_100L, "and another", DevHarness::addGuest));
		steps.add(new Step(37_000L, "capture 4p quad", () -> capture("04-4p-quad")));
		steps.add(new Step(37_100L, "P3 opens the rename keyboard", () -> asGuest(2, minecraft -> {
			Profile profile = slot(2).profile;
			minecraft.gui.setScreen(new NameEntryScreen(null, Component.literal("Rename " + profile.name()), profile.name(), profile, name -> {}, () -> {}));
		})));
		steps.add(new Step(37_400L, "capture rename keyboard in a quarter", () -> capture("04b-rename-keyboard")));
		steps.add(new Step(37_450L, "P3 closes the keyboard", () -> asGuest(2, minecraft -> minecraft.gui.setScreen(null))));
		steps.add(new Step(37_500L, "remember P2's save state", () -> asGuest(1, minecraft -> {
			savedName = minecraft.player.getGameProfile().name();
			savedSlot = minecraft.player.getInventory().getSelectedSlot();
			savedId = minecraft.player.getUUID();
			LOGGER.info("[Couchcraft/dev] P2 is {} with hotbar slot {}", savedName, savedSlot);
		})));
		steps.add(new Step(37_600L, "P2's controller disconnects", PAD::detach));
		steps.add(new Step(39_000L, "it connects again, with four players in", () -> {
			check("lost-pad", slot(1).pad == null, "P2 has no pad");
			PAD.attach();
		}));
		steps.add(new Step(40_000L, "pad presses START", () -> PAD.button(Gamepad.START, true)));
		steps.add(new Step(40_300L, "pad releases START", () -> {
			PAD.button(Gamepad.START, false);
			check("recovered-pad", slot(1).pad != null && Couch.contexts().size() == 4, "P2 has a pad, " + Couch.contexts().size() + " players (expected 4)");
		}));
		steps.add(new Step(42_000L, "pad holds BACK+START (leave)", () -> {
			PAD.button(Gamepad.BACK, true);
			PAD.button(Gamepad.START, true);
		}));
		steps.add(new Step(44_000L, "pad releases BACK+START", () -> {
			PAD.button(Gamepad.BACK, false);
			PAD.button(Gamepad.START, false);
			check("leave-combo", Couch.contexts().size() == 3, Couch.contexts().size() + " players (expected 3)");
		}));
		steps.add(new Step(44_500L, "rename P2's profile to Steve", () -> {
			for (var profile : Profiles.all()) {
				if (profile.name().equals(savedName)) {
					Profiles.rename(profile, "Steve");
				}
			}
		}));
		steps.add(new Step(47_000L, "capture 3p", () -> capture("05-3p")));
		steps.add(new Step(48_000L, "host pauses", () -> Minecraft.getInstance().pauseGame(false)));
		steps.add(new Step(50_000L, "capture host paused", () -> capture("06-host-paused")));
		steps.add(new Step(51_000L, "host resumes", () -> Couch.asPrimary(() -> Minecraft.getInstance().gui.setScreen(null))));
		steps.add(new Step(52_000L, "server kills Player3", () -> serverCommand("kill Player3")));
		steps.add(new Step(55_000L, "capture guest death screen", () -> capture("07-guest-dead")));
		steps.add(new Step(56_000L, "Player3 respawns", () -> asGuest(2, minecraft -> {
			minecraft.player.respawn();
			LOGGER.info("[Couchcraft/dev] Player3 respawn requested; screen was {}", minecraft.gui.screen());
		})));
		steps.add(new Step(57_000L, "Player4 goes to the Nether", () -> serverCommand("execute in minecraft:the_nether run tp Player4 0 100 0")));
		steps.add(new Step(58_000L, "global chunk rebuild (like F3+A)", () -> Minecraft.getInstance().levelExtractor.allChanged()));
		steps.add(new Step(65_000L, "F2 screenshot", () -> net.minecraft.client.Screenshot.grab(Minecraft.getInstance(), false)));
		steps.add(new Step(66_000L, "capture guest in Nether", () -> capture("08-guest-nether")));
		steps.add(new Step(67_000L, "window resized to 1280x720", () -> Minecraft.getInstance().getWindow().setWindowed(1280, 720)));
		steps.add(new Step(71_000L, "capture after resize", () -> capture("09-resized")));
		steps.add(new Step(72_000L, "host saves and quits with guests in", () -> {
			Minecraft minecraft = Minecraft.getInstance();
			// In P1's scope, like a click on their pause menu.
			Couch.asPrimary(() -> minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE));
			checkTitle(minecraft);
			reopenWorld(rejoinSteps());
		}));
		return steps;
	}

	/** After the host quit: everyone's saves must be back. */
	private static List<Step> rejoinSteps() {
		List<Step> steps = new ArrayList<>();
		steps.add(new Step(3_000L, "rejoin: pad presses START", () -> PAD.button(Gamepad.START, true)));
		steps.add(new Step(3_300L, "rejoin: pad releases START", () -> PAD.button(Gamepad.START, false)));
		steps.add(new Step(4_300L, "capture picker suggesting Steve", () -> capture("09b-picker-suggests-steve")));
		steps.add(new Step(4_800L, "rejoin: pad presses A", () -> PAD.button(Gamepad.A, true)));
		steps.add(new Step(5_100L, "rejoin: pad releases A", () -> PAD.button(Gamepad.A, false)));
		steps.add(new Step(13_000L, "capture rejoined", () -> {
			capture("10-rejoined");
			asGuest(1, minecraft -> {
				String name = minecraft.player.getGameProfile().name();
				int slot = minecraft.player.getInventory().getSelectedSlot();
				check("rejoin-name", name.equals("Steve"), "rejoined as " + name + " (expected Steve)");
				check("rejoin-save", slot == savedSlot && minecraft.player.getUUID().equals(savedId), "hotbar slot " + slot + " (expected " + savedSlot + ") and the same save ID");
			});
		}));
		steps.add(new Step(14_000L, "second pad attaches", PAD_P1::attach));
		steps.add(new Step(15_000L, "second pad presses BACK (claim P1)", () -> PAD_P1.button(Gamepad.BACK, true)));
		steps.add(new Step(15_300L, "second pad releases BACK", () -> {
			PAD_P1.button(Gamepad.BACK, false);
			checkPrimaryHasNewestPad("p1-claims-pad");
		}));
		steps.add(new Step(15_600L, "lift P1 into open air", () -> serverCommand("execute as " + Minecraft.getInstance().getUser().getName() + " at @s run tp @s ~ 200 ~")));
		steps.add(new Step(16_000L, "P1 pad walks", () -> {
			markPrimary();
			PAD_P1.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 1.0F);
		}));
		steps.add(new Step(17_000L, "P1 pad stops", () -> {
			PAD_P1.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.0F);
			check("p1-pad-walks", primaryMoved() > 0.5, String.format("P1 strafed %.2f blocks", primaryMoved()));
		}));
		steps.add(new Step(17_500L, "P1 pad presses Y (inventory)", () -> PAD_P1.button(Gamepad.Y, true)));
		steps.add(new Step(17_800L, "P1 pad releases Y", () -> PAD_P1.button(Gamepad.Y, false)));
		steps.add(new Step(18_500L, "P1 pad moves the real cursor", () -> PAD_P1.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.8F)));
		steps.add(new Step(18_900L, "P1 pad stops cursor", () -> PAD_P1.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.0F)));
		steps.add(new Step(19_500L, "capture P1 menu on a pad", () -> capture("11-p1-pad-menu")));
		steps.add(new Step(20_000L, "P1 pad presses B", () -> PAD_P1.button(Gamepad.B, true)));
		steps.add(new Step(20_300L, "P1 pad releases B", () -> {
			PAD_P1.button(Gamepad.B, false);
			check("p1-pad-closes-menu", Minecraft.getInstance().gui.screen() == null, "P1 screen after B = " + Minecraft.getInstance().gui.screen());
		}));
		steps.add(new Step(21_000L, "third pad attaches", PAD_P1_SWITCH::attach));
		steps.add(new Step(22_000L, "third pad presses BACK (P1 switches controllers)", () -> PAD_P1_SWITCH.button(Gamepad.BACK, true)));
		steps.add(new Step(22_300L, "third pad releases BACK", () -> {
			PAD_P1_SWITCH.button(Gamepad.BACK, false);
			checkPrimaryHasNewestPad("p1-switches-pad");
			for (var pad : Gamepads.connected()) {
				LOGGER.info("[Couchcraft/dev]   pad '{}' owner = {}", pad.name(), pad.owner() == null ? "free" : pad.owner().name);
			}
		}));
		steps.add(new Step(23_000L, "capture P1 switch badge", () -> capture("12-p1-switched")));
		steps.add(new Step(23_500L, "lift P1 into open air", () -> serverCommand("execute as " + Minecraft.getInstance().getUser().getName() + " at @s run tp @s ~ 200 ~")));
		steps.add(new Step(24_000L, "P1 walks on the new pad", () -> {
			markPrimary();
			PAD_P1_SWITCH.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 1.0F);
		}));
		steps.add(new Step(25_000L, "P1 stops", () -> {
			PAD_P1_SWITCH.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.0F);
			check("p1-new-pad-walks", primaryMoved() > 0.5, String.format("P1 strafed %.2f blocks on the new pad", primaryMoved()));
		}));
		steps.add(new Step(28_000L, "old pad (B) tries to move P1", () -> {
			markPrimary();
			PAD_P1.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 1.0F);
		}));
		steps.add(new Step(29_000L, "old pad stops", () -> {
			PAD_P1.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.0F);
			check("p1-old-pad-is-free", primaryMoved() < 0.01, String.format("the old pad moved P1 %.2f blocks (expected 0)", primaryMoved()));
		}));
		steps.add(new Step(30_000L, "P1 opens Couch Co-op settings (Ctrl+Shift+C)", () ->
			Minecraft.getInstance().gui.setScreen(new dev.couchcraft.gui.CouchScreen(null))));
		steps.add(new Step(31_000L, "P2's controller vibrates (identify)", () -> {
			PlayerContext p2 = slot(1);
			p2.pad.identify();
			check("identify", p2.pad.isIdentifying(), "P2's pad is identifying");
		}));
		steps.add(new Step(31_400L, "capture settings screen", () -> capture("13-settings")));
		steps.add(new Step(32_000L, "P1 takes P2's controller (swap)", () -> {
			var p1Before = Couch.primary().pad;
			var p2Before = slot(1).pad;
			PadOwners.assign(Couch.primary(), p2Before);
			check("swap-pads", Couch.primary().pad == p2Before && slot(1).pad == p1Before, "P1 and P2 have each other's pad");
		}));
		steps.add(new Step(33_000L, "P1 switches to keyboard only (None)", () -> {
			var freed = Couch.primary().pad;
			PadOwners.assign(Couch.primary(), null);
			check("free-pad", Couch.primary().pad == null && freed.owner() == null, "P1 has no pad and the one they had is free");
		}));
		steps.add(new Step(34_000L, "capture settings after changes", () -> capture("14-settings-after")));
		steps.add(new Step(35_000L, "close settings, P2 opens pause menu", () -> {
			Minecraft.getInstance().gui.setScreen(null);
			asGuest(1, minecraft -> minecraft.pauseGame(false));
		}));
		steps.add(new Step(36_000L, "capture guest pause menu", () -> capture("15-guest-pause")));
		return steps;
	}

	/** Runs a command in the test world, and only there. */
	static void serverCommand(final String command) {
		IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
		if (server != null && SCRIPT_RUN.isRunningOn(server)) {
			server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command));
		}
	}

	private static void mark() {
		asGuest(1, minecraft -> {
			markX = minecraft.player.getX();
			markZ = minecraft.player.getZ();
			markYaw = minecraft.player.getYRot();
		});
	}

	/** Adds a guest with the first free profile, or a new one. One for each step: the profile is taken once they join. */
	static void addGuest() {
		Profile free = Profiles.firstFree();
		Guests.requestAdd(free != null ? free : Profiles.create(Profiles.suggestName()));
	}

	static PlayerContext slot(final int slot) {
		for (PlayerContext context : Couch.contexts()) {
			if (context.slot == slot) {
				return context;
			}
		}

		throw new IllegalStateException("No player in slot " + slot);
	}

	private static void markPrimary() {
		Minecraft minecraft = Minecraft.getInstance();
		markX = minecraft.player.getX();
		markZ = minecraft.player.getZ();
	}

	private static void checkMovement(final String name, final double blocks, final double degrees) {
		asGuest(1, minecraft -> {
			double moved = Math.hypot(minecraft.player.getX() - markX, minecraft.player.getZ() - markZ);
			double turned = Math.abs(minecraft.player.getYRot() - markYaw);
			check(name, moved >= blocks && turned >= degrees, String.format("P2 moved %.2f blocks, turned %.1f degrees", moved, turned));
		});
	}

	private static double primaryMoved() {
		LocalPlayer player = Minecraft.getInstance().player;
		return Math.hypot(player.getX() - markX, player.getZ() - markZ);
	}

	/** Compares the controllers themselves: SDL gives every virtual pad the name of the first one. */
	private static void checkPrimaryHasNewestPad(final String name) {
		check(name, Couch.primary().pad == Gamepads.connected().getLast(), "P1 has the controller that was connected last");
	}

	private static void checkSneaking(final String name, final boolean expected) {
		asGuest(1, minecraft -> {
			boolean sneaking = minecraft.player.input.keyPresses.shift();
			check(name, sneaking == expected, "P2 sneaking = " + sneaking + " (expected " + expected + ")");
		});
	}

	/** Back at the title with guests gone: the GUI must be measured on the whole window, as when the game starts. */
	private static void checkTitle(final Minecraft minecraft) {
		check("title-players", !Couch.isSplit(), Couch.contexts().size() + " players (expected 1)");
		Window window = minecraft.getWindow();
		int expected = window.calculateScale(minecraft.options.guiScale().get(), minecraft.isEnforceUnicode());
		check("title-gui-scale", window.getGuiScale() == expected, "GUI scale " + window.getGuiScale() + " (expected " + expected + ")");
		int width = minecraft.gui.screen().width;
		check("title-width", width == window.getGuiScaledWidth(), "title is " + width + " wide (expected " + window.getGuiScaledWidth() + ")");
	}

	@FunctionalInterface
	interface GuestAction {
		void run(Minecraft minecraft);
	}

	static void asGuest(final int slot, final GuestAction action) {
		for (PlayerContext context : Couch.contexts()) {
			if (context.slot == slot) {
				try (Couch.Scope ignored = Couch.enter(context)) {
					action.run(Minecraft.getInstance());
				}
			}
		}
	}

	/** Called at the start of every frame, in the resting state. */
	public static void frame(final Minecraft minecraft) {
		if (WORLD == null) {
			return;
		}

		// Any menu will do (first launch shows accessibility onboarding instead of the title screen).
		if (!worldRequested && minecraft.level == null && minecraft.gui.overlay() == null && minecraft.gui.screen() != null) {
			worldRequested = true;
			openOrCreate(minecraft, WORLD);
			return;
		}

		long now = System.nanoTime();
		long frameNanos = lastFrameNanos == 0L ? 0L : now - lastFrameNanos;
		lastFrameNanos = now;
		if (frameNanos >= SLOW_FRAME_NANOS) {
			smoothSince = Util.getMillis();
		}

		if (perfLabel != null && perfCount < PERF_FRAMES.length) {
			PERF_FRAMES[perfCount++] = frameNanos;
		}

		if (!SCRIPT) {
			return;
		}

		IntegratedServer server = minecraft.getSingleplayerServer();
		if (SCRIPT_RUN.isRunning()) {
			SCRIPT_RUN.tick(server, Util.getMillis());
			if (!SCRIPT_RUN.isRunning() && nextSteps == null) {
				finish();
			}
		} else if (nextSteps != null && server != null && minecraft.player != null && minecraft.gui.screen() == null) {
			startScript(minecraft, server, nextSteps);
			nextSteps = null;
		}
	}

	private static void startScript(final Minecraft minecraft, final IntegratedServer server, final List<Step> steps) {
		Path requested = minecraft.getLevelSource().getLevelPath(WORLD).toAbsolutePath().normalize();
		Path open = server.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
		if (!open.equals(requested)) {
			check("script-world", false, "the open world is " + open + ", not " + requested + ", so nothing will run in it");
			return;
		}

		if (worldCreated) {
			markWorld(requested);
			worldCreated = false;
		}

		LOGGER.info("[Couchcraft/dev] Host in world, starting script");
		SCRIPT_RUN.start(steps, server, Util.getMillis());
	}

	/** The script left the test world on purpose: opens it again and goes on with {@code steps}. */
	private static void reopenWorld(final List<Step> steps) {
		SCRIPT_RUN.stop();
		worldRequested = false;
		nextSteps = steps;
	}

	/** Also when the script was cut short: a stick left tilted would go on moving someone in the next world. */
	private static void finish() {
		PAD.detach();
		PAD_P1.detach();
		PAD_P1_SWITCH.detach();
		DevChecks.logSummary();
	}

	/** Pauses the script until the condition holds (or the timeout passes, which is logged as a failed check). */
	static void holdUntil(final String label, final long timeoutMillis, final BooleanSupplier condition) {
		SCRIPT_RUN.waitUntil(label, timeoutMillis, condition, Util.getMillis());
	}

	/**
	 * Holds until every player has finished loading their world (the client told the server it has loaded) and frames have been
	 * smooth for {@link #SMOOTH_MILLIS}, counted from here.
	 */
	static void holdUntilStable(final String label, final long timeoutMillis) {
		smoothSince = Util.getMillis();
		holdUntil(label, timeoutMillis, () -> {
			for (PlayerContext context : Couch.contexts()) {
				LocalPlayer player = context.player();
				if (player == null || !player.connection.hasClientLoaded()) {
					return false;
				}
			}

			return Util.getMillis() - smoothSince >= SMOOTH_MILLIS;
		});
	}

	/** Starts recording frame times; {@link #perfEnd()} logs them. */
	static void perfBegin(final String label) {
		perfLabel = label;
		perfCount = 0;
	}

	static void perfEnd() {
		if (perfLabel == null || perfCount < 2) {
			perfLabel = null;
			return;
		}

		long[] frames = java.util.Arrays.copyOf(PERF_FRAMES, perfCount);
		java.util.Arrays.sort(frames);
		long total = 0L;
		for (long frame : frames) {
			total += frame;
		}

		double avgMs = total / 1.0E6 / frames.length;
		Runtime runtime = Runtime.getRuntime();
		LOGGER.info(
			"[Couchcraft/dev] PERF {} players={} frames={} fps={} avgMs={} p50Ms={} p95Ms={} p99Ms={} maxMs={} heapMB={}/{}",
			perfLabel,
			Couch.contexts().size(),
			frames.length,
			String.format("%.1f", 1000.0 / avgMs),
			String.format("%.2f", avgMs),
			String.format("%.2f", frames[frames.length / 2] / 1.0E6),
			String.format("%.2f", frames[(int)(frames.length * 0.95)] / 1.0E6),
			String.format("%.2f", frames[(int)(frames.length * 0.99)] / 1.0E6),
			String.format("%.2f", frames[frames.length - 1] / 1.0E6),
			(runtime.totalMemory() - runtime.freeMemory()) >> 20,
			runtime.maxMemory() >> 20
		);
		perfLabel = null;
	}

	/**
	 * The gameplay and shaders suites clear and rebuild a large area around the host and change world rules, so they refuse an
	 * existing world the harness did not create for them: {@code -PcouchDev} may name a world someone plays in, and one from the
	 * session suite has another seed.
	 */
	private static void openOrCreate(final Minecraft minecraft, final String name) {
		if (minecraft.getLevelSource().levelExists(name)) {
			if (SCRIPT && !SUITE.equals("session") && !isMarked(minecraft.getLevelSource().getLevelPath(name))) {
				check("dev-world", false, "'" + name + "' was not created for the arena suites, and " + SUITE + " would build over it. Use a new world name.");
				minecraft.stop();
				return;
			}

			LOGGER.info("[Couchcraft/dev] Opening test world '{}'", name);
			minecraft.createWorldOpenFlows().openWorld(name, () -> minecraft.gui.setScreen(new TitleScreen()));
		} else {
			LOGGER.info("[Couchcraft/dev] Creating test world '{}'", name);
			worldCreated = true;
			LevelSettings settings = new LevelSettings(
				name, GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT
			);
			WorldOptions options = SUITE.equals("session") ? WorldOptions.defaultWithRandomSeed() : new WorldOptions(FIXED_SEED, true, false);
			minecraft.createWorldOpenFlows()
				.createFreshLevel(name, settings, options, WorldPresets::createNormalWorldDimensions, new TitleScreen());
		}
	}

	private static boolean isMarked(final Path world) {
		try {
			return Files.readString(world.resolve(WORLD_MARKER)).contains(WORLD_SEED);
		} catch (IOException e) {
			return false;
		}
	}

	private static void markWorld(final Path world) {
		try {
			Files.writeString(world.resolve(WORLD_MARKER), "Test world made by Couchcraft's dev harness. Its suites may overwrite it.\n" + WORLD_SEED + "\n");
		} catch (IOException e) {
			LOGGER.warn("[Couchcraft/dev] Could not mark {} as a test world; the arena suites will not reopen it", world, e);
		}
	}

	static void capture(final String label) {
		pendingCapture = label;
	}

	/** Called after the composite has been built for this frame. */
	public static void afterComposite() {
		if (pendingCapture == null) {
			return;
		}

		String label = pendingCapture;
		pendingCapture = null;
		Minecraft minecraft = Minecraft.getInstance();
		RenderTarget target = Couch.isSplit() ? Compositor.target() : minecraft.gameRenderer.mainRenderTarget();
		if (target == null) {
			LOGGER.warn("[Couchcraft/dev] Nothing to capture for {}", label);
			return;
		}

		logState(label);
		Path directory = minecraft.gameDirectory.toPath().resolve("couchcraft-dev");
		Screenshot.takeScreenshot(target, image -> Util.ioPool().execute(() -> write(image, directory.resolve(label + ".png"))));
	}

	private static void write(final NativeImage image, final Path path) {
		try (image) {
			Files.createDirectories(path.getParent());
			image.writeToFile(path);
			LOGGER.info("[Couchcraft/dev] Captured {}", path);
		} catch (IOException e) {
			LOGGER.warn("[Couchcraft/dev] Capture failed", e);
		}
	}

	private static void logState(final String label) {
		LOGGER.info(
			"[Couchcraft/dev] State at {}: {} players, paused={}, fps={}, sound: {}", label, Couch.contexts().size(), Minecraft.getInstance().isPaused(), Minecraft.getInstance().getFps(), dev.couchcraft.sound.SoundRouter.stats()
		);
		for (PlayerContext context : Couch.contexts()) {
			LocalPlayer player = context.player();
			LOGGER.info(
				"[Couchcraft/dev]   P{} {} viewport={} frame={} target={}x{} player={} screen={}",
				context.slot + 1,
				context.name,
				context.viewport(),
				context.frame(),
				context.gameRenderer.mainRenderTarget().width,
				context.gameRenderer.mainRenderTarget().height,
				player == null ? "none" : player.level().dimension().identifier() + " " + player.blockPosition().toShortString(),
				context.gui.screen() == null ? "none" : context.gui.screen().getClass().getSimpleName()
			);
		}
	}
}
