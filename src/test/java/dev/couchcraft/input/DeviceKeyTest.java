package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** What a controller is recognised by. The paths are the ones SDL gives on Windows. */
class DeviceKeyTest {
	private static final String FIRST_PLACE = DeviceKey.of(null, 0x2DC8, 0x310A, "XInput#0");
	private static final String SECOND_PLACE = DeviceKey.of(null, 0x2DC8, 0x310A, "XInput#1");

	@Test
	void theSerialNumberIsEnough() {
		assertEquals("serial:a1b2", DeviceKey.of("a1b2", 0x054C, 0x0CE6, "one port"));
		assertEquals(DeviceKey.of("a1b2", 0x054C, 0x0CE6, "one port"), DeviceKey.of("a1b2", 0x054C, 0x0CE6, "another"));
	}

	@Test
	void withoutOneItIsTheModelAndThePort() {
		assertEquals("usb:2dc8:310a:XInput#1", SECOND_PLACE);
		assertEquals("usb:2dc8:310a:XInput#1", DeviceKey.of(" ", 0x2DC8, 0x310A, "XInput#1"));
	}

	@Test
	void xInputCanGiveItAnotherPlace() {
		assertTrue(DeviceKey.canBeSame(FIRST_PLACE, SECOND_PLACE));
		assertTrue(DeviceKey.canBeSame(SECOND_PLACE, FIRST_PLACE));
	}

	@Test
	void anotherModelIsAnotherController() {
		assertFalse(DeviceKey.canBeSame(FIRST_PLACE, DeviceKey.of(null, 0x045E, 0x028E, "XInput#0")));
	}

	@Test
	void aRealPortStaysTheSame() {
		assertFalse(DeviceKey.canBeSame(DeviceKey.of(null, 0x054C, 0x0CE6, "one port"), DeviceKey.of(null, 0x054C, 0x0CE6, "another")));
	}

	@Test
	void whoeverHasNeverHadOneRemembersNone() {
		assertFalse(DeviceKey.canBeSame(null, FIRST_PLACE));
		assertFalse(DeviceKey.canBeSame(FIRST_PLACE, null));
	}
}
