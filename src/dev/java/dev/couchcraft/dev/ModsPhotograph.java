package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.client.camera.CameraClient;
import io.github.mortuusars.exposure.world.camera.frame.Frame;
import io.github.mortuusars.exposure.world.item.component.StoredItemStack;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import org.lwjgl.sdl.SDLGamepad;

/** Exposure: P2 takes a photograph of a red wall while P1 looks at a blue one. It has to be of the red one. */
final class ModsPhotograph extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	private static final long DEVELOP_TIMEOUT_MILLIS = 15_000L;

	private final VirtualPad host;
	private final VirtualPad pad;

	ModsPhotograph(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		this.at(100L, "a wall for each, and a camera for P2", () -> {
			Arena.clear();
			Arena.fill(-3, 0, 6, 3, 6, 6, "blue_concrete");
			Arena.fill(4, 0, 6, 11, 6, 6, "red_concrete");
			Harness.command("clear @a");
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with exposure:camera[exposure:camera_film={id:\"exposure:color_film\",count:1}]");
			ModsSuite.toTheirPlaces(2.0);
		});
		this.pull(500L, "P2 looks through the camera");
		this.at(1_000L, "check only P2 does", () -> check(
			"photograph-viewfinder", isLooking(1) && !isLooking(0), "P1 " + isLooking(0) + ", P2 " + isLooking(1)
		));
		this.capture(100L, "photograph-viewfinder");
		this.pull(500L, "P2 takes the photograph");
		this.at(100L, "wait for it", () -> Harness.holdUntil("the photograph on the film", DEVELOP_TIMEOUT_MILLIS, () -> !framesOf(heldByP2()).isEmpty()));
		this.at(100L, "wait for the server to have it", () -> {
			Path file = savedAs(framesOf(heldByP2()).getFirst());
			Harness.holdUntil("the photograph saved", DEVELOP_TIMEOUT_MILLIS, () -> Files.exists(file));
		});
		this.tap(1_000L, this.pad, PadButton.Y, "P2 opens the inventory");
		this.at(300L, "check P2 has put the camera down", () -> check("photograph-camera-down", !isLooking(1), "P2 " + isLooking(1)));
		this.tap(100L, this.pad, PadButton.B, "P2 closes it");
		this.at(100L, "a print of it for P2", ModsPhotograph::print);
		this.at(500L, "look up", () -> Arena.teleport(1, 7.5, 0.0, 0.5, 7.5, 6.0, 2.5));
		this.pull(500L, "P2 looks at the photograph");
		this.capture(2_000L, "photograph-print");
		this.at(200L, "check only P2 does", () -> check(
			"photograph-print", Players.get(1).gui.screen() != null && Players.get(0).gui.screen() == null, "P2 " + Players.get(1).gui.screen()
		));
		this.tap(100L, this.pad, PadButton.B, "P2 closes it");
		this.at(100L, "now a camera for P1", () -> {
			Players.openScreen(1, null);
			Harness.command("clear @a");
			Harness.command("item replace entity " + Players.name(0) + " weapon.mainhand with exposure:camera");
			ModsSuite.toTheirPlaces(2.0);
		});
		this.at(500L, "P1 looks through it", () -> this.host.trigger(LEFT_TRIGGER, true));
		this.at(100L, "P1 looks through it (released)", () -> this.host.trigger(LEFT_TRIGGER, false));
		this.at(1_000L, "check only P1 does", () -> check("photograph-p1", isLooking(0) && !isLooking(1), "P1 " + isLooking(0) + ", P2 " + isLooking(1)));
		this.capture(100L, "photograph-p1");
		this.at(100L, "nobody has anything", () -> Harness.command("clear @a"));
		this.capture(1_000L, "photograph-after");
		this.at(100L, "check everyone sees with their own eyes, and their hotbar", () -> Players.forEach(slot -> check(
			"photograph-after-" + Players.tag(slot), Players.is(slot, minecraft -> minecraft.getCameraEntity() == minecraft.player && !minecraft.gui.hud.isHidden()),
			"camera of " + Players.get(slot).gameRenderer.mainCamera().entity()
		)));
	}

	private void pull(final long delay, final String label) {
		this.at(delay, label, () -> this.pad.trigger(LEFT_TRIGGER, true));
		this.at(100L, label + " (released)", () -> this.pad.trigger(LEFT_TRIGGER, false));
	}

	private static boolean isLooking(final int slot) {
		return Players.is(slot, minecraft -> CameraClient.viewfinder() != null && CameraClient.viewfinder().isLookingThrough());
	}

	private static ItemStack heldByP2() {
		return Players.get(1).player().getMainHandItem();
	}

	private static List<Frame> framesOf(final ItemStack camera) {
		StoredItemStack film = camera.get(Exposure.DataComponents.FILM);
		return film == null ? List.of() : film.getForReading().getOrDefault(Exposure.DataComponents.FILM_FRAMES, List.of());
	}

	private static Path savedAs(final Frame frame) {
		Path world = Minecraft.getInstance().getSingleplayerServer().getWorldPath(LevelResource.ROOT);
		return world.resolve("data/exposures").resolve(frame.identifier().id() + ".dat");
	}

	/** Developing it takes two machines and some minutes. */
	private static void print() {
		Frame frame = framesOf(heldByP2()).getFirst();
		String name = Players.name(1);
		Minecraft.getInstance().getSingleplayerServer().execute(() -> {
			ItemStack print = new ItemStack(Exposure.Items.PHOTOGRAPH.get());
			print.set(Exposure.DataComponents.PHOTOGRAPH_FRAME, frame);
			ServerPlayer player = Minecraft.getInstance().getSingleplayerServer().getPlayerList().getPlayerByName(name);
			player.setItemInHand(InteractionHand.MAIN_HAND, print);
		});
	}
}
