package dev.couchcraft.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PadSignScreenTest {
	@Test
	void theBoardOfAWoodOfMinecraft() {
		assertEquals("minecraft:textures/gui/signs/dark_oak.png", PadSignScreen.boardOf("dark_oak").toString());
	}

	/** It threw, and everybody was thrown out of the world. */
	@Test
	void theBoardOfAWoodOfAnotherModIsInThatMod() {
		assertEquals("betterend:textures/gui/signs/dragon_tree.png", PadSignScreen.boardOf("betterend:dragon_tree").toString());
	}
}
