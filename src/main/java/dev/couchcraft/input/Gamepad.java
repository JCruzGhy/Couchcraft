package dev.couchcraft.input;

import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.profile.PlayerColor;
import java.nio.IntBuffer;
import java.util.EnumSet;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLGamepad;
import org.lwjgl.system.MemoryStack;

/**
 * One physical controller, read through SDL3's gamepad API, which gives every brand the same layout.
 */
public final class Gamepad {
	/** What SDL answers when it doesn't know. */
	private static final int UNKNOWN_BATTERY = -1;

	private final int instanceId;
	private final long handle;
	private final String name;
	private final String deviceKey;
	private final PadBrand brand;
	private final Set<PadButton> down = EnumSet.noneOf(PadButton.class);
	private final Set<PadButton> previous = EnumSet.noneOf(PadButton.class);
	/** Buttons whose current press was used for something else (joining, claiming) and must be released first. */
	private final Set<PadButton> consumed = EnumSet.noneOf(PadButton.class);
	private Stick leftStick = Stick.CENTERED;
	private Stick rightStick = Stick.CENTERED;
	private float leftTrigger;
	private float rightTrigger;
	private long lastActiveMillis;
	private boolean connected = true;
	private long polls;
	private @Nullable PlayerContext owner;
	/** START was pressed before there was a world to join. */
	private boolean waitingToJoin;
	private long identifyUntil;
	private boolean ledLit;
	/** What its light shows, or null while it is nobody's. */
	private @Nullable PlayerColor lightColor;
	private OptionalInt battery = OptionalInt.empty();

	Gamepad(final int instanceId, final long handle, final String name) {
		this.instanceId = instanceId;
		this.handle = handle;
		this.name = name;
		this.brand = PadBrand.ofType(SDLGamepad.SDL_GetGamepadType(handle));
		String path = SDLGamepad.SDL_GetGamepadPath(handle);
		this.deviceKey = DeviceKey.of(
			SDLGamepad.SDL_GetGamepadSerial(handle),
			SDLGamepad.SDL_GetGamepadVendor(handle) & 0xFFFF,
			SDLGamepad.SDL_GetGamepadProduct(handle) & 0xFFFF,
			path == null ? name : path
		);
	}

	/** See {@link DeviceKey}. */
	public String deviceKey() {
		return this.deviceKey;
	}

	/** Only the first time it is polled. */
	public boolean hasJustConnected() {
		return this.polls == 1L;
	}

	void update(final boolean listening) {
		this.polls++;
		this.previous.clear();
		this.previous.addAll(this.down);
		this.leftStick = new Stick(this.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX), this.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY));
		this.rightStick = new Stick(this.axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX), this.axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY));
		this.leftTrigger = Math.max(0.0F, this.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER));
		this.rightTrigger = Math.max(0.0F, this.axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHT_TRIGGER));
		this.down.clear();
		for (PadButton button : PadButton.values()) {
			if (this.readButton(button)) {
				this.down.add(button);
			}
		}

		this.consumed.retainAll(this.down);
		if (!listening) {
			this.consumeAll();
			this.leftStick = Stick.CENTERED;
			this.rightStick = Stick.CENTERED;
		}

		if (this.isActive()) {
			this.lastActiveMillis = System.currentTimeMillis();
		}

		if (this.owner != null && this.owner.color() != this.lightColor && !this.isIdentifying()) {
			this.applyOwnerLights();
		}

		this.updateIdentifyBlink();
	}

	private boolean readButton(final PadButton button) {
		return switch (button) {
			case LT -> this.isPulled(button, this.leftTrigger);
			case RT -> this.isPulled(button, this.rightTrigger);
			default -> SDLGamepad.SDL_GetGamepadButton(this.handle, button.sdlButton());
		};
	}

	/** Hysteresis so a trigger resting near the threshold doesn't chatter. */
	private boolean isPulled(final PadButton trigger, final float value) {
		return value > (this.previous.contains(trigger) ? 0.35F : 0.5F);
	}

	/** Now and then is enough: it takes minutes to change. */
	void updateBattery() {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			IntBuffer percent = stack.ints(UNKNOWN_BATTERY);
			SDLGamepad.SDL_GetGamepadPowerInfo(this.handle, percent);
			this.battery = percent.get(0) == UNKNOWN_BATTERY ? OptionalInt.empty() : OptionalInt.of(percent.get(0));
		}
	}

	/** How much is left, in percent. Empty with a cable and no battery, or if the controller doesn't say. */
	public OptionalInt battery() {
		return this.battery;
	}

	/**
	 * "Which one is this?": a strong buzz and a blinking light bar / player LED for about a second, then the light
	 * returns to its owner's colour.
	 */
	public void identify() {
		if (!this.connected) {
			return;
		}

		this.identifyUntil = System.currentTimeMillis() + 1000L;
		this.rumble(1.0F, 1.0F, 700);
	}

	public boolean isIdentifying() {
		return System.currentTimeMillis() < this.identifyUntil;
	}

	private void updateIdentifyBlink() {
		if (this.identifyUntil == 0L) {
			return;
		}

		long now = System.currentTimeMillis();
		if (now >= this.identifyUntil) {
			this.identifyUntil = 0L;
			this.ledLit = false;
			this.applyOwnerLights();
			return;
		}

		boolean lit = now / 125L % 2L == 0L;
		if (lit != this.ledLit) {
			this.ledLit = lit;
			byte value = (byte)(lit ? 0xFF : 0x00);
			SDLGamepad.SDL_SetGamepadLED(this.handle, value, value, value);
			SDLGamepad.SDL_SetGamepadPlayerIndex(this.handle, lit ? (this.owner == null ? 0 : this.owner.slot) : -1);
		}
	}

	private void applyOwnerLights() {
		this.lightColor = this.owner == null ? null : this.owner.color();
		if (!this.connected) {
			return;
		}

		if (this.lightColor == null) {
			SDLGamepad.SDL_SetGamepadPlayerIndex(this.handle, -1);
			SDLGamepad.SDL_SetGamepadLED(this.handle, (byte)0, (byte)0, (byte)0);
		} else {
			int color = this.lightColor.argb();
			SDLGamepad.SDL_SetGamepadPlayerIndex(this.handle, this.owner.slot);
			SDLGamepad.SDL_SetGamepadLED(this.handle, (byte)(color >> 16 & 0xFF), (byte)(color >> 8 & 0xFF), (byte)(color & 0xFF));
		}
	}

	private float axis(final int axis) {
		return Math.max(-1.0F, SDLGamepad.SDL_GetGamepadAxis(this.handle, axis) / 32767.0F);
	}

	public boolean pressed(final PadButton button) {
		return this.held(button) && !this.previous.contains(button);
	}

	public boolean held(final PadButton button) {
		return this.down.contains(button) && !this.consumed.contains(button);
	}

	/** Any button held or any stick/trigger off-centre: someone is playing on this pad. */
	public boolean isActive() {
		return !this.down.isEmpty()
			|| this.leftStick.isTilted()
			|| this.rightStick.isTilted()
			|| this.leftTrigger > 0.25F
			|| this.rightTrigger > 0.25F;
	}

	public boolean wasActiveInLast(final long millis) {
		return System.currentTimeMillis() - this.lastActiveMillis < millis;
	}

	/** A button that has just been pressed, if any. */
	public Optional<PadButton> anyPressed() {
		return this.down.stream().filter(this::pressed).findFirst();
	}

	/** Ignores every currently held button until it is released, so the press that claimed a pad does nothing else. */
	public void consumeAll() {
		this.consumed.addAll(this.down);
	}

	Stick leftStick() {
		return this.leftStick;
	}

	Stick rightStick() {
		return this.rightStick;
	}

	public String name() {
		return this.name;
	}

	public PadBrand brand() {
		return this.brand;
	}

	public int instanceId() {
		return this.instanceId;
	}

	long handle() {
		return this.handle;
	}

	public boolean isConnected() {
		return this.connected;
	}

	void markDisconnected() {
		this.connected = false;
		this.down.clear();
	}

	public @Nullable PlayerContext owner() {
		return this.owner;
	}

	/** Gives the pad to a player and lights its player LED / light bar in their color. */
	public void claim(final PlayerContext context) {
		this.owner = context;
		this.waitingToJoin = false;
		if (this.connected) {
			this.applyOwnerLights();
			this.rumble(0.35F, 0.35F, 160);
		}
	}

	public boolean isWaitingToJoin() {
		return this.waitingToJoin;
	}

	public void setWaitingToJoin(final boolean waiting) {
		this.waitingToJoin = waiting;
	}

	public void release() {
		this.owner = null;
		this.applyOwnerLights();
	}

	public void rumble(final float low, final float high, final int millis) {
		if (this.connected) {
			SDLGamepad.SDL_RumbleGamepad(this.handle, toShort(low), toShort(high), millis);
		}
	}

	private static short toShort(final float strength) {
		return (short)Math.round(Math.clamp(strength, 0.0F, 1.0F) * 0xFFFF);
	}
}
