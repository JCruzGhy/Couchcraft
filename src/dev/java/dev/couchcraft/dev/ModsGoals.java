package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.lwjgl.sdl.SDLGamepad;

/**
 * Better Advancements: both look at their goals at once. With the data pack of BlazeandCave in the {@code datapacks} folder of the game, what
 * P2 gets has to be P1's too.
 */
final class ModsGoals extends Steps {
	private static final long RELOAD_TIMEOUT_MILLIS = 60_000L;
	private static final long SHARE_TIMEOUT_MILLIS = 20_000L;
	private static final Identifier GOAL = Identifier.fromNamespaceAndPath("blazeandcave", "farming/a_mangrove_grove");
	private static final String SCREEN = "BetterAdvancementsScreen";
	/** Where the mod draws its second tab. */
	private static final double SECOND_TAB_X = 86.0;
	private static final double SECOND_TAB_Y = 28.0;

	private final VirtualPad host;
	private final VirtualPad pad;
	private Object firstTab;

	ModsGoals(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		List<Path> packs = dataPacks();
		if (!packs.isEmpty()) {
			this.share(packs);
		}

		this.look();
	}

	private void share(final List<Path> packs) {
		this.at(100L, "more than a thousand goals", () -> {
			Path folder = Minecraft.getInstance().getSingleplayerServer().getWorldPath(LevelResource.DATAPACK_DIR);
			packs.forEach(pack -> copy(pack, folder.resolve(pack.getFileName())));
			Harness.command("reload");
			Harness.holdUntil("the goals", RELOAD_TIMEOUT_MILLIS, () -> Minecraft.getInstance().getSingleplayerServer().getAdvancements().get(GOAL) != null);
		});
		this.at(3_000L, "what one gets is for both", () -> Harness.command("function blazeandcave:config/coop_on"));
		this.at(1_000L, "P2 gets one", () -> Harness.command("advancement grant " + Players.name(1) + " only " + GOAL));
		this.capture(1_500L, "goals-shared");
		this.at(100L, "wait for P1 to have it", () -> {
			AtomicBoolean shared = new AtomicBoolean();
			Harness.holdUntil("P1 has it", SHARE_TIMEOUT_MILLIS, () -> {
				askServer(shared);
				return shared.get();
			});
		});
		this.at(8_000L, "the notices go", () -> { });
	}

	private void look() {
		this.openFromThePause(this.host, 0);
		this.openFromThePause(this.pad, 1);
		this.at(1_000L, "check each has their own", () -> {
			Screen p1 = Players.get(0).gui.screen();
			Screen p2 = Players.get(1).gui.screen();
			check("goals-open", isOpen(p1) && isOpen(p2) && p1 != p2, "P1 " + p1 + ", P2 " + p2);
			this.firstTab = tabOf(0);
		});
		this.capture(100L, "goals-open");
		this.tap(100L, this.pad, PadButton.L3, "P2 lets the cursor go free: the tabs are not buttons");
		this.at(100L, "P2 goes to the second tab", () -> Harness.holdUntil(
			"the cursor on the tab", 10_000L, () -> Pilot.steersFreelyTo(this.pad, 1, SECOND_TAB_X, SECOND_TAB_Y)
		));
		this.tap(200L, this.pad, PadButton.A, "P2 presses A on it");
		this.at(500L, "check only P2 went to another tab", () -> check(
			"goals-only-p2-turns", tabOf(0) == this.firstTab && tabOf(1) != null && !title(tabOf(1)).equals(title(tabOf(0))),
			"P1 is in " + title(tabOf(0)) + ", P2 in " + title(tabOf(1))
		));
		this.at(100L, "P2 goes to the middle", () -> Harness.holdUntil("the cursor in the middle", 10_000L, () -> {
			Screen screen = Players.get(1).gui.screen();
			return Pilot.steersFreelyTo(this.pad, 1, screen.width / 2.0, screen.height / 2.0);
		}));
		this.at(200L, "P2 holds A", () -> this.pad.button(PadButton.A, true));
		this.push(100L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, -0.7F, 400L, "P2 drags the goals");
		this.at(100L, "P2 lets go of A", () -> this.pad.button(PadButton.A, false));
		this.capture(300L, "goals-dragged");
		this.tap(100L, this.pad, PadButton.B, "P2 closes it");
		this.at(300L, "check P1 still has theirs", () -> check(
			"goals-p2-closes", isOpen(Players.get(0).gui.screen()) && !isOpen(Players.get(1).gui.screen()),
			"P1 " + Players.get(0).gui.screen() + ", P2 " + Players.get(1).gui.screen()
		));
		this.at(100L, "P1 closes theirs", () -> Players.forEach(slot -> Players.openScreen(slot, null)));
	}

	private void openFromThePause(final VirtualPad pad, final int slot) {
		this.tap(500L, pad, PadButton.START, Players.tag(slot) + " pauses");
		this.press(pad, slot, Component.translatable("gui.advancements"));
	}

	private static List<Path> dataPacks() {
		Path folder = Minecraft.getInstance().gameDirectory.toPath().resolve("datapacks");
		if (!Files.isDirectory(folder)) {
			return List.of();
		}

		try (Stream<Path> files = Files.list(folder)) {
			return files.filter(file -> file.toString().endsWith(".zip")).toList();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static void copy(final Path from, final Path to) {
		try {
			Files.copy(from, to);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static void askServer(final AtomicBoolean shared) {
		IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
		String p1 = Players.name(0);
		server.execute(() -> {
			ServerPlayer player = server.getPlayerList().getPlayerByName(p1);
			AdvancementHolder goal = server.getAdvancements().get(GOAL);
			shared.set(player.getAdvancements().getOrStartProgress(goal).isDone());
		});
	}

	private static boolean isOpen(final Screen screen) {
		return screen != null && screen.getClass().getSimpleName().equals(SCREEN);
	}

	private static Object tabOf(final int slot) {
		return InsideMods.field(Players.get(slot).gui.screen(), "selectedTab");
	}

	private static String title(final Object tab) {
		return ((Component)InsideMods.call(tab, "getTitle")).getString();
	}
}
