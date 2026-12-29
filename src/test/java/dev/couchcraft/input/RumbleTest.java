package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RumbleTest {
	private static final float TNT = 4.0F;

	@Test
	void anExplosionIsFeltLessFromFurtherAway() {
		assertEquals(1.0F, Rumble.explosionStrength(0.0, TNT));
		assertTrue(Rumble.explosionStrength(5.0, TNT) > Rumble.explosionStrength(15.0, TNT));
		assertEquals(0.0F, Rumble.explosionStrength(100.0, TNT));
	}
}
