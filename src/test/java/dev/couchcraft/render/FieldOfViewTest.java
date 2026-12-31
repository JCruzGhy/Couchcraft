package dev.couchcraft.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FieldOfViewTest {
	private static final double TV = 16.0 / 9.0;

	private static double sides(final int fov, final double view) {
		return Math.toDegrees(2.0 * Math.atan(Math.tan(Math.toRadians(fov) / 2.0) * view));
	}

	@Test
	void oneAboveTheOtherTheSidesAreNotStretched() {
		assertEquals(120.0, sides(FieldOfView.inView(80, 2.0 * TV, TV), 2.0 * TV), 1.0);
	}

	@Test
	void aViewLikeTheWindowOrNarrowerStaysAsItIs() {
		assertEquals(110, FieldOfView.inView(110, TV, TV));
		assertEquals(80, FieldOfView.inView(80, TV / 2.0, TV));
		assertEquals(40, FieldOfView.inView(40, 2.0 * TV, TV));
	}

	/** Whoever plays alone with a wide one wants it wide. */
	@Test
	void nobodySeesLessToTheSidesThanAlone() {
		assertEquals(sides(110, TV), sides(FieldOfView.inView(110, 2.0 * TV, TV), 2.0 * TV), 1.0);
	}
}
