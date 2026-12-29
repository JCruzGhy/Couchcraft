package dev.couchcraft.compat.dynamiccrosshair;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** This mod is reached by reflection, so nothing else notices when an update renames something. */
@Tag("compat")
class DynamicCrosshairCompatTest {
	@Test
	void theModStillHasTheFieldsWeSwap() {
		assertDoesNotThrow(DynamicCrosshairCompat::forInstalledMod);
	}
}
