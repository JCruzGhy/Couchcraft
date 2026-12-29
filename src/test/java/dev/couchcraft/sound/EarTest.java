package dev.couchcraft.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class EarTest {
	private static final ResourceKey<Level> OVERWORLD = ResourceKey.create(Registries.DIMENSION, Identifier.withDefaultNamespace("overworld"));
	private static final ResourceKey<Level> NETHER = ResourceKey.create(Registries.DIMENSION, Identifier.withDefaultNamespace("the_nether"));
	private static final Vec3 NORTH = new Vec3(0.0, 0.0, -1.0);
	private static final Vec3 EAST = new Vec3(1.0, 0.0, 0.0);
	private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);

	private static Ear at(final ResourceKey<Level> dimension, final double x) {
		return new Ear(dimension, new Vec3(x, 64.0, 0.0), NORTH, UP);
	}

	@Test
	void picksTheNearestEarInTheDimensionOfTheSound() {
		Ear far = at(OVERWORLD, 0.0);
		Ear near = at(OVERWORLD, 100.0);
		Ear nearestButInTheNether = at(NETHER, 110.0);

		assertSame(near, Ear.nearest(List.of(far, near, nearestButInTheNether), new Vec3(112.0, 64.0, 0.0), OVERWORLD));
	}

	@Test
	void picksAnyEarWhenTheDimensionHasNone() {
		Ear only = at(OVERWORLD, 0.0);

		assertSame(only, Ear.nearest(List.of(only), Vec3.ZERO, NETHER));
	}

	@Test
	void aSoundToTheEastIsOnTheRightOfAPlayerFacingNorthAndAheadOfOneFacingEast() {
		Vec3 sound = new Vec3(5.0, 64.0, 0.0);

		Ear facingNorth = at(OVERWORLD, 0.0);
		Ear facingEast = new Ear(OVERWORLD, facingNorth.position(), EAST, UP);

		assertEquals(5.0, facingNorth.toListenerSpace(sound).x);
		assertEquals(-5.0, facingEast.toListenerSpace(sound).z);
	}
}
