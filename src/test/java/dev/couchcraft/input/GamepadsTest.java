package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GamepadsTest {
	@Test
	void thePlaceInXInputIsNotPartOfTheName() {
		assertEquals("XInput Controller", Gamepads.nameFrom("XInput Controller #2"));
	}

	@Test
	void otherNamesStayAsTheyAre() {
		assertEquals("DualSense Wireless Controller", Gamepads.nameFrom("DualSense Wireless Controller"));
		assertEquals("Player #2", Gamepads.nameFrom("Player #2"));
		assertEquals("Controller", Gamepads.nameFrom(null));
	}
}
