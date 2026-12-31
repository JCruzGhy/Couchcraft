package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.blaze3d.platform.InputConstants;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.mixin.access.KeyMappingAccessor;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Ping Wheel: each points at something for the other, from the wheel and with X, and then with P2 in the Nether. */
final class ModsPointing extends Steps {
	private static final long SEND_TIMEOUT_MILLIS = 5_000L;
	private static final String CORE = "nx.pingwheel.common.core.";
	/** Out of reach, or X would pick the block. */
	private static final int WALL = 16;

	private final VirtualPad host;
	private final VirtualPad pad;

	ModsPointing(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		this.at(100L, "a wall for each, far away", () -> {
			Arena.clear();
			Harness.command("clear @a");
			Arena.fill(-6, 0, WALL, -1, 6, WALL, "blue_concrete");
			Arena.fill(8, 0, WALL, 13, 6, WALL, "red_concrete");
			Arena.teleport(0, 3.5, 0.0, 0.5, -3.5, 3.0, WALL);
			Arena.teleport(1, 4.5, 0.0, 0.5, 10.5, 3.0, WALL);
			forget();
		});
		this.at(0L, "a key of its own", () -> setKey(pingKey().getDefaultKey()));
		this.include(new KeysOnTheWheel(this.pad, () -> List.of(pingKey())));
		this.expect("pointing-p2", 1, 10.5);
		this.at(100L, "the same key as picking blocks", () -> {
			setKey(((KeyMappingAccessor)Minecraft.getInstance().options.keyPickItem).couchcraft$key());
			// The stick that chose on the wheel turned them a little when BACK was let go of.
			Arena.teleport(1, 4.5, 0.0, 0.5, 10.5, 3.0, WALL);
		});
		this.include(new KeysOnTheWheel(this.pad, () -> List.of(pingKey())));
		this.expect("pointing-p2-same-key", 1, 10.5);
		this.at(100L, "forget it", ModsPointing::forget);
		this.tap(500L, this.host, PadButton.X, "P1 presses X");
		this.expect("pointing-p1", 0, -3.5);
		this.at(100L, "P2 looks at P1's", () -> {
			forget();
			Arena.teleport(1, 4.5, 0.0, 0.5, 4.5, 0.0, 2.5);
		});
		this.at(500L, "a block for P2, close", () -> Arena.set(4, 0, 2, "gold_block"));
		this.tap(500L, this.pad, PadButton.X, "P2 presses X on a block");
		this.at(500L, "check P2 has the block and points at nothing", () -> check(
			"pointing-picks", pings(1).isEmpty() && Players.get(1).player().getMainHandItem().is(Items.GOLD_BLOCK),
			"P2 holds " + Players.get(1).player().getMainHandItem() + " and there are " + pings(1).size()
		));
		this.at(100L, "P2 to the Nether", () -> Harness.command("execute in minecraft:the_nether run tp " + Players.name(1) + " 0 100 0"));
		this.at(500L, "wait for P2", () -> Harness.holdUntilStable("P2 in the Nether", 60_000L));
		this.tap(500L, this.host, PadButton.X, "P1 presses X again");
		this.at(1_500L, "check each is in their own dimension", () -> {
			Players.checkDimension(1, Level.NETHER);
			check("pointing-dimensions", dimension(0) != dimension(1), "P1 " + dimension(0) + ", P2 " + dimension(1));
			check("pointing-from-the-overworld", pings(0).size() == 1, "P1 has " + pings(0).size());
		});
		this.capture(100L, "pointing-nether");
		this.at(100L, "P2 comes back", () -> {
			Harness.command("clear @a");
			Arena.clear();
			ModsSuite.toTheirPlaces(1.0);
		});
		this.at(500L, "wait for P2 again", () -> Harness.holdUntilStable("P2 back", 60_000L));
	}

	/** @param x of the point that they looked at */
	private void expect(final String name, final int who, final double x) {
		this.at(100L, "wait for both to have it", () -> Harness.holdUntil(name, SEND_TIMEOUT_MILLIS, () -> pings(0).size() == 1 && pings(1).size() == 1));
		this.at(500L, "check it is where " + Players.tag(who) + " looked", () -> Players.forEach(slot -> {
			Vec3 place = (Vec3)InsideMods.field(pings(slot).getFirst(), "pos");
			double away = Math.abs(place.x() - Arena.at(0, 0, 0).getX() - x);
			check(name + "-seen-by-" + Players.tag(slot), away < 1.5, String.format("%.1f blocks from it", away));
		}));
		this.capture(0L, name);
	}

	private static KeyMapping pingKey() {
		return (KeyMapping)InsideMods.field(InsideMods.type("nx.pingwheel.common.util.InputUtils"), "KEY_BINDING_PING");
	}

	private static void setKey(final InputConstants.Key key) {
		pingKey().setKey(key);
		KeyMapping.resetMapping();
		forget();
	}

	private static void forget() {
		Players.forEach(slot -> Players.as(slot, minecraft -> InsideMods.call(InsideMods.type(CORE + "PingManager"), "clearPings")));
	}

	private static List<?> pings(final int slot) {
		List<?>[] pings = new List<?>[1];
		Players.as(slot, minecraft -> pings[0] = List.copyOf((List<?>)InsideMods.field(InsideMods.type(CORE + "PingManager"), "PING_REPO")));
		return pings[0];
	}

	private static int dimension(final int slot) {
		int[] dimension = new int[1];
		Players.as(slot, minecraft -> dimension[0] = (int)InsideMods.field(InsideMods.type(CORE + "GameContext"), "dimension"));
		return dimension[0];
	}
}
