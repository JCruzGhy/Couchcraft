package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.context.Couch;
import java.util.Set;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

/** What one person of the script has in the world, which nobody else has: a thing, a level and a place. */
final class Belongings {
	private static final double SAME_PLACE = 1.5;

	private final String owner;
	private final Item item;
	private final int amount;
	private int level;
	private Vec3 place = Vec3.ZERO;

	Belongings(final String owner, final Item item, final int amount, final int level) {
		this.owner = owner;
		this.item = item;
		this.amount = amount;
		this.level = level;
	}

	String owner() {
		return this.owner;
	}

	/** To the player in {@code slot}, somewhere of their own. */
	void giveTo(final int slot, final int blocksAway) {
		String name = Players.name(slot);
		Harness.command("give " + name + " " + this.item + " " + this.amount);
		Harness.command("experience set " + name + " " + this.level + " levels");
		Harness.command("execute as " + name + " at @s run tp @s ~" + blocksAway + " ~40 ~");
	}

	/** Something that they didn't have before. */
	void levelUp(final int slot) {
		this.level++;
		Harness.command("experience set " + Players.name(slot) + " " + this.level + " levels");
	}

	/** Just before they leave. */
	void rememberPlace() {
		this.place = Couch.contexts().stream().filter(player -> player.name().equals(this.owner)).findFirst().orElseThrow().player().position();
	}

	/** That it is who it has to be, with everything of theirs and nothing of the {@code others}. */
	void checkWith(final String when, final int slot, final Set<Belongings> others) {
		LocalPlayer player = Players.get(slot).player();
		check(when + "-is-" + this.owner, Players.name(slot).equals(this.owner), Players.tag(slot) + " is " + Players.name(slot));
		int has = player.getInventory().countItem(this.item);
		check(when + "-" + this.owner + "-things", has == this.amount, has + " " + this.item + " (expected " + this.amount + ")");
		check(when + "-" + this.owner + "-level", player.experienceLevel == this.level, "level " + player.experienceLevel + " (expected " + this.level + ")");
		// They may have come in while falling.
		double away = this.place.subtract(player.position()).horizontalDistance();
		check(when + "-" + this.owner + "-place", away < SAME_PLACE, String.format("%.2f blocks from where they left", away));
		checkNothingOf(when, slot, others);
	}

	static void checkNothingOf(final String when, final int slot, final Set<Belongings> others) {
		for (Belongings other : others) {
			int has = Players.get(slot).player().getInventory().countItem(other.item);
			check(when + "-nothing-of-" + other.owner, has == 0, Players.name(slot) + " has " + has + " " + other.item);
		}
	}
}
