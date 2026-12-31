package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.EntityTypes;
import org.lwjgl.sdl.SDLGamepad;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.system.MemoryStack;

/** Horseman: P2 rides, goes from the inventory of the horse to their own and back, ties it to a fence and calls it from far away. */
final class ModsRiding extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	private static final long TIMEOUT_MILLIS = 10_000L;
	/** If it isn't very far, it comes on foot. */
	private static final long COME_TIMEOUT_MILLIS = 30_000L;
	private static final String HORSE = "@e[type=horse,tag=couch_horse,limit=1]";
	private static final String TIED = "couch_tied";
	/** Of the button that goes from one inventory to the other. No other has it. */
	private static final int BUTTON_WIDTH = 14;
	private static final int BUTTON_HEIGHT = 15;

	private final VirtualPad pad;
	private float[] mouse = new float[2];

	ModsRiding(final VirtualPad pad) {
		this.pad = pad;
	}

	@Override
	void write() {
		this.ride();
		this.switchInventories();
		this.tie();
		this.call();
	}

	private void ride() {
		this.at(100L, "a horse for P2", () -> {
			Arena.clear();
			Harness.command("clear @a");
			// In creative, their inventory is another one, without that button.
			Harness.command("gamemode survival " + Players.name(1));
			ModsSuite.toTheirPlaces(1.0);
			Arena.summon(
				"horse", 7, 0, 2,
				"Tame:1b,NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"couch_horse\"],HorsemanLeadItem:{id:\"minecraft:lead\",count:1},equipment:{saddle:{id:\"minecraft:saddle\",count:1}}"
			);
		});
		this.use(1_000L, "P2 gets on");
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 on the horse", TIMEOUT_MILLIS, () -> Players.get(1).player().isPassenger()));
	}

	private void switchInventories() {
		this.at(500L, "remember the mouse", () -> this.mouse = mouse());
		this.tap(100L, this.pad, PadButton.Y, "P2 opens the inventory of the horse");
		this.waitFor(HorseInventoryScreen.class);
		this.capture(300L, "riding-horse-inventory");
		this.goTo(this.pad, 1, "P2 goes to the button", ModsRiding::switchButton);
		this.tap(100L, this.pad, PadButton.A, "P2 goes to their own");
		this.waitFor(InventoryScreen.class);
		this.capture(300L, "riding-own-inventory");
		this.goTo(this.pad, 1, "P2 goes to the button again", ModsRiding::switchButton);
		this.tap(100L, this.pad, PadButton.A, "P2 goes back to that of the horse");
		this.waitFor(HorseInventoryScreen.class);
		this.at(300L, "check P1's mouse has stayed, and P1 has nothing open", () -> {
			float[] now = mouse();
			boolean stayed = Math.hypot(now[0] - this.mouse[0], now[1] - this.mouse[1]) < 1.0;
			check("riding-inventories", stayed && Players.get(0).gui.screen() == null, "the mouse went from " + List.of(this.mouse[0], this.mouse[1]) + " to " + List.of(now[0], now[1]));
		});
		this.tap(100L, this.pad, PadButton.B, "P2 closes it");
	}

	private void tie() {
		this.at(300L, "a fence", () -> {
			Arena.set(7, 1, 5, "oak_fence");
			Arena.set(7, 0, 5, "oak_fence");
		});
		this.at(500L, "P2 looks at it", () -> Players.as(1, minecraft -> {
			minecraft.player.setYRot(0.0F);
			minecraft.player.setXRot(22.0F);
		}));
		this.use(300L, "P2 ties the horse");
		this.at(500L, "mark it if it is tied", () -> Harness.command("execute if data entity " + HORSE + " {HorsemanHitched:1b} run tag " + HORSE + " add " + TIED));
		this.at(300L, "ask the server", () -> Tagged.ask(TIED));
		this.capture(300L, "riding-tied");
		this.tap(100L, this.pad, PadButton.R3, "P2 gets off");
		this.at(1_000L, "check P2 is on their feet", () -> check("riding-gets-off", !Players.get(1).player().isPassenger(), "riding: " + Players.get(1).player().isPassenger()));
		this.at(100L, "check it is tied", () -> check("riding-tied", Tagged.places(TIED).size() == 1, "tied: " + Tagged.places(TIED)));
		this.tap(100L, this.pad, PadButton.R3, "P2 stands up");
	}

	private void call() {
		this.at(500L, "the horse goes", Arena::clear);
		// It takes a second to die, and the horn would know that one.
		this.at(2_000L, "another horse, and a horn for P2", () -> {
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with horseman:copper_horn");
			Arena.summon("horse", 7, 0, 2, "Tame:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"couch_horse\"],equipment:{saddle:{id:\"minecraft:saddle\",count:1}}");
			ModsSuite.toTheirPlaces(1.0);
		});
		this.tap(500L, this.pad, PadButton.R3, "P2 crouches");
		this.use(300L, "P2 plays it for the horse, which will know it");
		this.tap(500L, this.pad, PadButton.R3, "P2 stands up again");
		this.at(12_000L, "the horse is far away", () -> Harness.command(
			String.format("tp %s %d %d %d", HORSE, Arena.at(-18, 0, -18).getX(), Arena.at(-18, 0, -18).getY(), Arena.at(-18, 0, -18).getZ())
		));
		this.at(300L, "P2 looks at nothing", () -> Arena.teleport(1, 7.5, 0.0, 0.5, 7.5, 4.0, 2.5));
		this.use(500L, "P2 calls it");
		this.at(100L, "wait for the horse", () -> Harness.holdUntil("the horse next to P2", COME_TIMEOUT_MILLIS, () -> Players.is(1, minecraft ->
			minecraft.level.getEntities(minecraft.player, minecraft.player.getBoundingBox().inflate(8.0)).stream().anyMatch(entity -> entity.getType() == EntityTypes.HORSE))));
		this.capture(300L, "riding-called");
		this.at(100L, "it goes", () -> {
			Harness.command("gamemode creative @a");
			Harness.command("clear @a");
			Arena.clear();
		});
	}

	private void use(final long delay, final String label) {
		this.at(delay, label, () -> this.pad.trigger(LEFT_TRIGGER, true));
		this.at(100L, label + " (released)", () -> this.pad.trigger(LEFT_TRIGGER, false));
	}

	private void waitFor(final Class<? extends Screen> screen) {
		this.at(100L, "wait for it", () -> Harness.holdUntil("P2's " + screen.getSimpleName(), TIMEOUT_MILLIS, () -> screen.isInstance(Players.get(1).gui.screen())));
	}

	private static Optional<AbstractWidget> switchButton(final List<AbstractWidget> widgets) {
		return widgets.stream().filter(widget -> widget instanceof ImageButton && widget.getWidth() == BUTTON_WIDTH && widget.getHeight() == BUTTON_HEIGHT).findFirst();
	}

	/** On the whole desktop, which is where the mod would move it. */
	private static float[] mouse() {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			FloatBuffer x = stack.mallocFloat(1);
			FloatBuffer y = stack.mallocFloat(1);
			SDLMouse.SDL_GetGlobalMouseState(x, y);
			return new float[]{x.get(0), y.get(0)};
		}
	}
}
