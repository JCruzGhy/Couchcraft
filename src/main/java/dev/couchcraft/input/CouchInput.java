package dev.couchcraft.input;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

/**
 * Keyboard movement plus true analog movement from the player's left stick. Installed for every local player,
 * so a single keyboard player is unaffected and a controller player walks at any speed between sneak and run.
 */
public final class CouchInput extends KeyboardInput {
	private static final float DIGITAL_THRESHOLD = 0.3F;
	private static final float[] CENTERED = {0.0F, 0.0F};

	/** Kept apart from the sneak key, which opening a screen releases and losing the controller would leave pressed. */
	private boolean sneaking;

	public CouchInput(final Options options) {
		super(options);
	}

	/** Sneak is a toggle on a pad regardless of the keyboard option: holding a stick down is miserable. */
	void toggleSneak() {
		this.sneaking = !this.sneaking;
	}

	@Override
	public void tick() {
		super.tick();
		PlayerContext context = Couch.current();
		if (context == null || context.pad == null) {
			this.sneaking = false;
			return;
		}

		boolean inMenu = Minecraft.getInstance().gui.screen() != null;
		ControlSettings controls = context.controls();
		Stick tilt = controls.swapSticks ? context.pad.rightStick() : context.pad.leftStick();
		float[] stick = inMenu ? CENTERED : PadMath.radial(tilt.x(), tilt.y(), controls.stickDeadzone);
		float left = -stick[0];
		float forward = -stick[1];
		this.keyPresses = withPad(this.keyPresses, left, forward, this.sneaking);
		if (left != 0.0F || forward != 0.0F) {
			this.moveVector = new Vec2(left, forward);
		}
	}

	/** What the keyboard holds plus what the controller holds. */
	static Input withPad(final Input keys, final float left, final float forward, final boolean sneaking) {
		return new Input(
			keys.forward() || forward > DIGITAL_THRESHOLD,
			keys.backward() || forward < -DIGITAL_THRESHOLD,
			keys.left() || left > DIGITAL_THRESHOLD,
			keys.right() || left < -DIGITAL_THRESHOLD,
			keys.jump(),
			keys.shift() || sneaking,
			keys.sprint()
		);
	}
}
