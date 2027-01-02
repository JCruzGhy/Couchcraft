package dev.couchcraft.dev;

import com.mojang.logging.LogUtils;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.PadButton;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLGamepad;
import org.lwjgl.sdl.SDLJoystick;
import org.lwjgl.sdl.SDL_VirtualJoystickDesc;
import org.lwjgl.sdl.SDL_VirtualJoystickDescRumbleCallback;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

/**
 * A virtual standard-layout gamepad created through SDL3, so a script can drive the real controller code path
 * (discovery, join, bindings, cursor) without hardware.
 */
final class VirtualPad {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final List<VirtualPad> ALL = new ArrayList<>();
	private final String label;
	private final int vendor;
	private final int product;
	private int id;
	private long joystick;
	private boolean steersWithStick;
	/** The strongest it has vibrated since it was last asked, from 0 to 1. */
	private float strongest;
	private final SDL_VirtualJoystickDescRumbleCallback onRumble = SDL_VirtualJoystickDescRumbleCallback.create((userdata, low, high) -> {
		this.strongest = Math.max(this.strongest, Math.max(Short.toUnsignedInt(low), Short.toUnsignedInt(high)) / 65535.0F);
		return true;
	});
	private ByteBuffer name;

	VirtualPad(final String label) {
		this(label, 0, 0);
	}

	private VirtualPad(final String label, final int vendor, final int product) {
		this.label = label;
		this.vendor = vendor;
		this.product = product;
		ALL.add(this);
	}

	/** One that SDL takes for a DualSense. */
	static VirtualPad dualSense(final String label) {
		return new VirtualPad(label, 0x054C, 0x0CE6);
	}

	/** Also when a script was cut short: a stick left tilted would go on moving someone. */
	static void detachAll() {
		ALL.forEach(VirtualPad::detach);
	}

	/** Goes around the menus with the left stick instead of the D-pad. */
	VirtualPad withStick() {
		this.steersWithStick = true;
		return this;
	}

	/** Pushes the stick that way, or presses the D-pad. */
	void steer(final PadButton direction, final boolean on) {
		if (!this.steersWithStick) {
			this.button(direction, on);
			return;
		}

		float value = on ? 1.0F : 0.0F;
		switch (direction) {
			case DPAD_UP -> this.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, -value);
			case DPAD_DOWN -> this.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, value);
			case DPAD_LEFT -> this.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, -value);
			case DPAD_RIGHT -> this.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, value);
			default -> throw new IllegalArgumentException(direction + " is not a direction");
		}
	}

	/** Wait for the mod to see this device, even when other pads are already connected. */
	void connect() {
		if (this.joystick == 0L) {
			this.attach();
		}

		Harness.holdUntil("pad connected", 30_000L, () -> this.gamepad() != null);
	}

	/** Like pulling the cable, and waiting for the mod to notice. */
	void disconnect() {
		this.detach();
		Harness.holdUntil("pad gone", 30_000L, () -> this.gamepad() == null);
	}

	/** As the mod sees it, or null while it doesn't. */
	@Nullable Gamepad gamepad() {
		return Gamepads.connected().stream().filter(pad -> pad.instanceId() == this.id).findFirst().orElse(null);
	}

	void attach() {
		this.name = MemoryUtil.memUTF8(this.label);
		try (SDL_VirtualJoystickDesc desc = SDL_VirtualJoystickDesc.calloc()) {
			desc.version(SDL_VirtualJoystickDesc.SIZEOF);
			desc.type((short)SDLJoystick.SDL_JOYSTICK_TYPE_GAMEPAD);
			desc.vendor_id((short)this.vendor);
			desc.product_id((short)this.product);
			desc.naxes((short)SDLGamepad.SDL_GAMEPAD_AXIS_COUNT);
			desc.nbuttons((short)SDLGamepad.SDL_GAMEPAD_BUTTON_COUNT);
			desc.name(this.name);
			desc.Rumble(this.onRumble);
			int id = SDLJoystick.SDL_AttachVirtualJoystick(desc);
			if (id == 0) {
				Checks.fail("virtual-pad", "could not attach it: " + SDLError.SDL_GetError(), null);
				return;
			}

			this.id = id;
			this.joystick = SDLJoystick.SDL_OpenJoystick(id);
			LOGGER.info("[Couchcraft/dev] Virtual pad attached (id {})", id);
			this.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER, false);
			this.trigger(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHT_TRIGGER, false);
		}
	}

	/** SDL gives every virtual pad the name of the first one, so that doesn't tell them apart. */
	boolean isOf(final PlayerContext player) {
		return player.pad != null && player.pad.instanceId() == this.id;
	}

	boolean hasVibrated() {
		return this.strongest > 0.0F;
	}

	/** How hard it has vibrated since the last time this was asked. */
	float takeVibration() {
		float felt = this.strongest;
		this.strongest = 0.0F;
		return felt;
	}

	/** Like pulling the cable. */
	void detach() {
		if (this.joystick != 0L) {
			SDLJoystick.SDL_CloseJoystick(this.joystick);
			SDLJoystick.SDL_DetachVirtualJoystick(this.id);
			this.joystick = 0L;
		}
	}

	void button(final PadButton button, final boolean down) {
		SDLJoystick.SDL_SetJoystickVirtualButton(this.joystick, button.sdlButton(), down);
	}

	/**
	 * A virtual gamepad's trigger takes the whole joystick axis range: SDL reports the minimum as released and 0 as half pulled,
	 * so a trigger left at 0 reads as held by a pad with a release threshold below one half.
	 */
	void trigger(final int axis, final boolean pulled) {
		SDLJoystick.SDL_SetJoystickVirtualAxis(this.joystick, axis, pulled ? Short.MAX_VALUE : Short.MIN_VALUE);
	}

	/** Sticks: -1..1. Use {@link #trigger} for triggers. */
	void axis(final int axis, final float value) {
		SDLJoystick.SDL_SetJoystickVirtualAxis(this.joystick, axis, (short)Math.round(Math.clamp(value, -1.0F, 1.0F) * 32767.0F));
	}
}
