package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Followers Teleport Too: each has a wolf, and P2 goes to the Nether. Only P2's goes too, and there is still one of each. */
final class ModsPets extends Steps {
	private static final long TRAVEL_TIMEOUT_MILLIS = 60_000L;
	private static final String[] TAGS = {"couch_p1", "couch_p2"};
	/** With Redomesticate, pets come only if they have been told to. */
	private static final String COMING = "\"fabric:attachments\":{\"redomesticate:pet_state\":{command:2}}";

	@Override
	void write() {
		this.at(100L, "a wolf for each", () -> {
			Arena.clear();
			ModsSuite.toTheirPlaces(1.0);
			for (int slot = 0; slot < TAGS.length; slot++) {
				Arena.summon("wolf", 2 + slot * 3, 0, 2, "PersistenceRequired:1b,Silent:1b,Tags:[\"" + TAGS[slot] + "\"]," + COMING);
				Harness.command("data modify entity @e[tag=" + TAGS[slot] + ",limit=1] Owner set from entity " + Players.name(slot) + " UUID");
			}
		});
		this.at(1_000L, "P2 to the Nether, on solid ground", () -> {
			Harness.command("execute in minecraft:the_nether run fill -3 100 -3 4 104 3 air");
			Harness.command("execute in minecraft:the_nether run fill -3 99 -3 4 99 3 obsidian");
			Harness.command("execute in minecraft:the_nether run tp " + Players.name(1) + " 0.5 100 0.5");
		});
		this.at(500L, "wait for P2", () -> Harness.holdUntilStable("P2 in the Nether", TRAVEL_TIMEOUT_MILLIS));
		this.look("pets-by-command", List.of(Level.OVERWORLD), List.of(Level.NETHER));
		this.capture(100L, "pets-nether");
		// After changing dimension, a portal does nothing for fifteen seconds, counted from the last time they were inside.
		this.at(17_000L, "P2 comes back through a portal", () -> {
			Harness.command("execute in minecraft:the_nether run fill -1 100 0 2 103 0 obsidian");
			Harness.command("execute in minecraft:the_nether run fill 0 100 0 1 102 0 air");
			Harness.command("execute in minecraft:the_nether run setblock 1 100 0 fire");
		});
		this.at(500L, "wait for P2 to go through", () -> Harness.holdUntil("P2 through the portal", TRAVEL_TIMEOUT_MILLIS, () ->
			Players.get(1).player() != null && Players.get(1).player().level().dimension() == Level.OVERWORLD));
		this.at(500L, "wait for P2 again", () -> Harness.holdUntilStable("P2 in the Overworld", TRAVEL_TIMEOUT_MILLIS));
		// The mod only looks at teleports. Through a portal they come if they walk into it, as always.
		this.at(500L, "ask the server", () -> Tagged.ask(TAGS));
		this.at(1_000L, "check there is still one of each", () -> check(
			"pets-by-portal", Tagged.places(TAGS[0]).size() == 1 && Tagged.places(TAGS[1]).size() == 1, "P2's is in " + Tagged.places(TAGS[1])
		));
		this.at(100L, "they go", () -> {
			Harness.command("kill @e[type=wolf]");
			Harness.command("execute in minecraft:the_nether run fill -1 100 0 2 103 0 air");
			ModsSuite.toTheirPlaces(1.0);
		});
		this.at(500L, "both back", () -> Harness.holdUntilStable("both back", TRAVEL_TIMEOUT_MILLIS));
	}

	private void look(final String name, final List<ResourceKey<Level>> p1, final List<ResourceKey<Level>> p2) {
		this.at(500L, "ask the server", () -> Tagged.ask(TAGS));
		this.at(1_000L, "check where they are", () -> check(
			name, p1.equals(Tagged.places(TAGS[0])) && p2.equals(Tagged.places(TAGS[1])), "P1's in " + Tagged.places(TAGS[0]) + ", P2's in " + Tagged.places(TAGS[1])
		));
	}
}
