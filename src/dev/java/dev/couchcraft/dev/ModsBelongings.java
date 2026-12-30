package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.sdl.SDLGamepad;

/** What is only for one player in two mods, if they are there: the inside of their backpack, and going from one waystone to another. */
final class ModsBelongings extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	private static final long OPEN_TIMEOUT_MILLIS = 10_000L;
	/** How far the second waystone is from the first, to the east. */
	private static final int FAR = 60;

	private final VirtualPad host;
	private final VirtualPad pad;
	private Vec3 p1Before = Vec3.ZERO;

	ModsBelongings(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		if (FabricLoader.getInstance().isModLoaded("travelersbackpack")) {
			this.backpacks();
		}

		if (FabricLoader.getInstance().isModLoaded("waystones")) {
			this.waystones();
		}
	}

	private void backpacks() {
		this.at(100L, "a backpack for each, and diamonds for P2", () -> {
			Harness.command("clear @a");
			Harness.command("item replace entity @a hotbar.0 with travelersbackpack:standard");
			Harness.command("item replace entity " + Players.name(1) + " hotbar.1 with minecraft:diamond 5");
			Players.forEach(slot -> Players.get(slot).player().getInventory().setSelectedSlot(0));
			ModsSuite.toTheirPlaces(4.0);
		});
		this.at(100L, "wait for them", () -> Harness.holdUntil("both backpacks", OPEN_TIMEOUT_MILLIS, () ->
			!Players.get(0).player().getMainHandItem().isEmpty() && Players.get(1).player().getInventory().countItem(Items.DIAMOND) > 0));
		this.use(1, this.pad, "P2 opens theirs");
		this.goTo(this.pad, 1, "P2 goes to the diamonds", widgets -> widgets.stream()
			.filter(widget -> widget instanceof SlotWidget slot && slot.slot().getItem().is(Items.DIAMOND))
			.findFirst());
		this.tap(100L, this.pad, PadButton.X, "P2 puts them in");
		this.at(300L, "check they went in", () -> checkDiamonds("backpack-in", 1, 0, 5));
		this.tap(100L, this.pad, PadButton.B, "P2 closes it");
		this.use(0, this.host, "P1 opens theirs");
		this.at(200L, "check they aren't there", () -> checkDiamonds("backpack-p1", 0, 0, 0));
		this.use(1, this.pad, "P2 opens theirs again, at the same time");
		this.at(200L, "check they are there", () -> checkDiamonds("backpack-p2", 1, 0, 5));
		this.capture(100L, "backpacks");
		this.tap(200L, this.pad, PadButton.B, "P2 closes it");
		this.tap(100L, this.host, PadButton.B, "P1 closes theirs");
		KeysOnTheWheel wheel = new KeysOnTheWheel(this.pad, () -> List.of(KeyMapping.get("key.travelersbackpack.inventory")));
		this.include(wheel);
		this.at(0L, "check the key opened it", () -> check("backpack-from-the-wheel", wheel.opened() != null, "P2 got " + wheel.opened()));
		this.at(100L, "nobody has anything", () -> Harness.command("clear @a"));
	}

	private void use(final int slot, final VirtualPad pad, final String label) {
		this.at(400L, label, () -> pad.trigger(LEFT_TRIGGER, true));
		this.at(100L, label + " (released)", () -> {
			pad.trigger(LEFT_TRIGGER, false);
			Harness.holdUntil(label, OPEN_TIMEOUT_MILLIS, () -> Players.get(slot).gui.screen() != null);
		});
	}

	/** Those they carry, and those in the menu they have open that they don't carry. */
	private static void checkDiamonds(final String name, final int slot, final int carried, final int inside) {
		int has = Players.get(slot).player().getInventory().countItem(Items.DIAMOND);
		int all = Players.get(slot).player().containerMenu.slots.stream()
			.map(place -> place.getItem())
			.filter(stack -> stack.is(Items.DIAMOND))
			.mapToInt(stack -> stack.getCount())
			.sum();
		check(name, has == carried && all - has == inside, Players.tag(slot) + " carries " + has + " and has " + (all - has) + " inside");
	}

	private void waystones() {
		this.at(100L, "ground far away too", () -> {
			Arena.clear();
			Arena.fill(FAR - 3, -1, -3, FAR + 3, -1, 6, "smooth_stone");
			Arena.fill(FAR - 3, 0, -3, FAR + 3, 4, 6, "air");
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with waystones:waystone 2");
			ModsSuite.toTheirPlaces(0.0);
		});
		this.place("P2 places a waystone", 7);
		this.at(300L, "P2 far away", () -> {
			Players.openScreen(1, null);
			Arena.teleport(1, FAR + 0.5, 0.0, 0.5, FAR + 0.5, 0.0, 2.5);
			Arena.holdForTeleport(1);
		});
		this.place("P2 places another", FAR);
		this.at(300L, "P2 looks at it with nothing in hand", () -> {
			Players.openScreen(1, null);
			Harness.command("clear " + Players.name(1));
			Arena.teleport(1, FAR + 0.5, 0.0, 0.5, FAR + 0.5, 0.5, 2.5);
			this.p1Before = Players.get(0).player().position();
		});
		this.use(1, this.pad, "P2 uses it");
		this.capture(300L, "waystones");
		this.goTo(this.pad, 1, "P2 goes to the first one", widgets -> widgets.stream()
			.filter(widget -> widget instanceof AbstractButton && widget.getClass().getSimpleName().equals("WaystoneButton"))
			.findFirst());
		this.tap(100L, this.pad, PadButton.A, "P2 presses A on it");
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 back at the first one", OPEN_TIMEOUT_MILLIS, () ->
			Players.get(1).player().position().distanceTo(Vec3.atCenterOf(Arena.at(7, 0, 2))) < 5.0));
		this.at(300L, "check only P2 moved", () -> check(
			"waystone-only-p2", Players.get(0).player().position().distanceTo(this.p1Before) < 0.1, "P1 is at " + Players.get(0).player().position()
		));
	}

	/** Until it is there, which takes longer with many mods. */
	private void place(final String label, final int x) {
		this.at(400L, label, () -> this.pad.trigger(LEFT_TRIGGER, true));
		this.at(100L, label + " (released)", () -> {
			this.pad.trigger(LEFT_TRIGGER, false);
			Harness.holdUntil(label, OPEN_TIMEOUT_MILLIS, () -> !Players.get(1).player().level().getBlockState(Arena.at(x, 0, 2)).isAir());
		});
		this.at(700L, "time for its menu", () -> { });
	}
}
