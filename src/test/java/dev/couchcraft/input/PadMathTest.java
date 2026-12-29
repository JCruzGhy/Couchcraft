package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PadMathTest {
	private static final float DEADZONE = 0.2F;

	@Test
	void theDeadzoneIsZero() {
		assertEquals(0.0F, PadMath.curve(0.2F, DEADZONE));
		assertArrayEquals(new float[]{0.0F, 0.0F}, PadMath.radial(0.1F, -0.1F, DEADZONE));
	}

	@Test
	void theCurveStartsAfterTheDeadzoneAndEndsAtFullTilt() {
		assertEquals(0.25F, PadMath.curve(0.6F, DEADZONE), 0.0001F);
		assertEquals(1.0F, PadMath.curve(1.0F, DEADZONE));
		assertEquals(-1.0F, PadMath.curve(-1.0F, DEADZONE));
	}

	@Test
	void aStickInACornerKeepsItsDirectionAndFullSpeed() {
		float side = (float)Math.sqrt(0.5);

		assertArrayEquals(new float[]{side, -side}, PadMath.radial(1.0F, -1.0F, DEADZONE), 0.0001F);
	}
}
