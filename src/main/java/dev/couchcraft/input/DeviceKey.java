package dev.couchcraft.input;

import org.jspecify.annotations.Nullable;

/**
 * What a physical controller is remembered by, across connections and sessions: its serial number when SDL knows it (DualSense, Switch
 * Pro, many Bluetooth pads), otherwise its model plus the port it's plugged into.
 */
public final class DeviceKey {
	/** What SDL gives as the port of nearly every Xbox-like controller on Windows. */
	private static final String XINPUT_PLACE = ":XInput#";

	private DeviceKey() {
	}

	static String of(final @Nullable String serial, final int vendor, final int product, final String port) {
		return serial != null && !serial.isBlank() ? "serial:" + serial : String.format("usb:%04x:%04x:%s", vendor, product, port);
	}

	/**
	 * Whether they can be the same controller. XInput has no ports: it gives each controller one of its four places when it connects, and
	 * it can be a different one the next time. All that stays is the model.
	 */
	public static boolean canBeSame(final @Nullable String remembered, final @Nullable String connected) {
		if (remembered == null || connected == null) {
			return false;
		}

		int place = remembered.indexOf(XINPUT_PLACE);
		return remembered.equals(connected) || place >= 0 && connected.startsWith(remembered.substring(0, place) + XINPUT_PLACE);
	}
}
