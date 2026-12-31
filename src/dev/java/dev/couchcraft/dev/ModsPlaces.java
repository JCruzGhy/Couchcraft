package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.gui.PadSignScreen;
import dev.couchcraft.input.PadButton;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import org.lwjgl.sdl.SDLGamepad;

/**
 * Areas: P2 writes the name of a place on a sign, and comes in and out while P1 stays inside or outside. Wandering Traveler: only who gets
 * somewhere sees its title, and only once.
 */
final class ModsPlaces extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	private static final long SIGN_TIMEOUT_MILLIS = 10_000L;
	private static final long TRAVEL_TIMEOUT_MILLIS = 60_000L;
	/** The mod looks once in each second. */
	private static final long NOTICE_MILLIS = 1_800L;
	/** What the messages last on screen. */
	private static final long GONE_MILLIS = 8_000L;
	/** Outside, with a sign that reaches 6 blocks. */
	private static final double OUTSIDE = 15.5;
	private static final String PLACE = "oca";

	private final VirtualPad pad;

	ModsPlaces(final VirtualPad pad) {
		this.pad = pad;
	}

	@Override
	void write() {
		if (FabricLoader.getInstance().isModLoaded("areas")) {
			this.writeTheSign();
			this.comeAndGo();
		}

		if (FabricLoader.getInstance().isModLoaded("wanderingtraveler")) {
			this.travel();
		}
	}

	private void writeTheSign() {
		this.at(100L, "P2 has a sign, and P1 is far", () -> {
			Arena.clear();
			Harness.command("clear @a");
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with oak_sign");
			Arena.teleport(0, -OUTSIDE, 0.0, 0.5, 0.5, 1.0, 0.5);
			Arena.teleport(1, 0.5, 0.0, 0.5, 0.5, 0.0, 2.5);
		});
		this.at(1_000L, "P2 places it", () -> this.pad.trigger(LEFT_TRIGGER, true));
		this.at(100L, "wait for the sign", () -> {
			this.pad.trigger(LEFT_TRIGGER, false);
			Harness.holdUntil("P2's sign", SIGN_TIMEOUT_MILLIS, () -> Players.get(1).gui.screen() instanceof PadSignScreen);
		});
		this.type(this.pad, 1, "?!#", "[", "?!#", "a", "r", "e", "a", "?!#", "]", "?!#", "6");
		this.press(this.pad, 1, Component.translatable("couchcraft.keyboard.next_line"));
		this.type(this.pad, 1, PLACE.split(""));
		this.capture(200L, "places-sign");
		this.tap(200L, this.pad, PadButton.B, "P2 presses B (done)");
		this.at(NOTICE_MILLIS + 1_000L, "check only P2 comes in", () -> check(
			"places-only-p2", message(1).contains(PLACE) && message(0).isEmpty(), "P1 '" + message(0) + "', P2 '" + message(1) + "'"
		));
		this.capture(0L, "places-p2-in");
	}

	private void comeAndGo() {
		this.at(GONE_MILLIS, "check the message has gone, and P2 is still in", () -> check(
			"places-once", message(1).isEmpty() && areas(1) == 1 && areas(0) == 0, "P2 '" + message(1) + "', in " + areas(1) + " places; P1 in " + areas(0)
		));
		this.at(100L, "P1 comes in", () -> Arena.teleport(0, -2.5, 0.0, 0.5, 0.5, 1.0, 0.5));
		this.at(NOTICE_MILLIS, "check only P1 is told", () -> check(
			"places-p1-in", message(0).contains(PLACE) && message(1).isEmpty(), "P1 '" + message(0) + "', P2 '" + message(1) + "'"
		));
		this.at(GONE_MILLIS, "P2 goes to the Nether", () -> Harness.command("execute in minecraft:the_nether run tp " + Players.name(1) + " 0 100 0"));
		this.at(500L, "wait for P2", () -> Harness.holdUntilStable("P2 in the Nether", TRAVEL_TIMEOUT_MILLIS));
		this.at(NOTICE_MILLIS, "check P1 is still in, and isn't told again", () -> check(
			"places-p1-stays", message(0).isEmpty() && areas(0) == 1 && areas(1) == 0, "P1 '" + message(0) + "', in " + areas(0) + " places; P2 in " + areas(1)
		));
		this.at(100L, "P1 leaves", () -> Arena.teleport(0, -OUTSIDE, 0.0, 0.5, 0.5, 1.0, 0.5));
		this.at(NOTICE_MILLIS, "check P1 is told", () -> check("places-p1-out", message(0).contains(PLACE) && areas(0) == 0, "P1 '" + message(0) + "'"));
		this.capture(0L, "places-p1-out");
		this.at(100L, "P2 comes back", () -> {
			Arena.clear();
			ModsSuite.toTheirPlaces(1.0);
		});
		this.at(500L, "wait for P2 again", () -> Harness.holdUntilStable("P2 back", TRAVEL_TIMEOUT_MILLIS));
	}

	private void travel() {
		this.at(GONE_MILLIS, "check there is no title for those who stay", () -> check(
			"titles-end", !hasTitle(0) && !hasTitle(1), "P1 " + hasTitle(0) + ", P2 " + hasTitle(1)
		));
		this.at(100L, "P2 to the Nether", () -> Harness.command("execute in minecraft:the_nether run tp " + Players.name(1) + " 0 100 0"));
		this.at(100L, "wait for the title", () -> Harness.holdUntil("the title of the Nether", TRAVEL_TIMEOUT_MILLIS, () -> hasTitle(1)));
		this.capture(900L, "titles-p2");
		this.at(0L, "check only P2 has one", () -> check("titles-only-p2", hasTitle(1) && !hasTitle(0), "P1 " + hasTitle(0) + ", P2 " + hasTitle(1)));
		this.at(100L, "wait for P2", () -> Harness.holdUntilStable("P2 in the Nether", TRAVEL_TIMEOUT_MILLIS));
		this.at(GONE_MILLIS, "check it has gone", () -> check("titles-once", !hasTitle(0) && !hasTitle(1), "P1 " + hasTitle(0) + ", P2 " + hasTitle(1)));
		this.at(100L, "P2 comes back", () -> ModsSuite.toTheirPlaces(1.0));
		this.at(500L, "wait for P2 again", () -> Harness.holdUntilStable("P2 back", TRAVEL_TIMEOUT_MILLIS));
	}

	private static String message(final int slot) {
		return (String)of(slot, "com.serilum.areas_common_fabric.data.GUIVariables", "hudMessage");
	}

	/** How many places with a name they are in. */
	private static int areas(final int slot) {
		return ((List<?>)of(slot, "com.serilum.areas_common_fabric.data.AreaVariables", "enteredAreas")).size();
	}

	private static boolean hasTitle(final int slot) {
		return of(slot, "com.chillpavz.wanderingtraveler.title.TitleState", "text") != null;
	}

	private static Object of(final int slot, final String className, final String field) {
		Object[] value = new Object[1];
		Players.as(slot, minecraft -> value[0] = InsideMods.field(InsideMods.type(className), field));
		return value[0];
	}
}
