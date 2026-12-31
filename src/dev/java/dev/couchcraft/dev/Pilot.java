package dev.couchcraft.dev;

import dev.couchcraft.input.PadButton;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLGamepad;

/**
 * Takes a player's cursor to something on their screen with the D-pad or the stick, as a person would. What a controller can't reach
 * makes the script fail.
 */
final class Pilot {
	/** Long enough for the game to see each press and each release. */
	private static final long HOLD_MILLIS = 60L;
	/** How many pixels from a point will do, for a cursor that goes free. */
	private static final double NEAR = 10.0;

	private final VirtualPad pad;
	private final int slot;
	private final Function<List<AbstractWidget>, Optional<AbstractWidget>> choice;
	/** From where each direction was already tried, not to go round in circles. */
	private final Set<Attempt> tried = new HashSet<>();
	private @Nullable PadButton pressed;
	private long changedAt;

	private record Attempt(int x, int y, PadButton direction) {
	}

	/** @param choice which of the widgets on the screen to go to */
	Pilot(final VirtualPad pad, final int slot, final Function<List<AbstractWidget>, Optional<AbstractWidget>> choice) {
		this.pad = pad;
		this.slot = slot;
		this.choice = choice;
	}

	/** Every frame, until it says it has arrived: for what isn't a widget, with a cursor that has been let go free. In GUI pixels. */
	static boolean steersFreelyTo(final VirtualPad pad, final int slot, final double x, final double y) {
		double right = x - Players.cursor(slot).x();
		double down = y - Players.cursor(slot).y();
		pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, Math.abs(right) < NEAR ? 0.0F : (float)Math.signum(right) * 0.6F);
		pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, Math.abs(down) < NEAR ? 0.0F : (float)Math.signum(down) * 0.6F);
		return Math.abs(right) < NEAR && Math.abs(down) < NEAR;
	}

	/** Every frame, until it says it has arrived. */
	boolean hasArrived() {
		long now = Util.getMillis();
		if (now - this.changedAt < HOLD_MILLIS) {
			return false;
		}

		if (this.pressed != null) {
			this.pad.steer(this.pressed, false);
			this.pressed = null;
			this.changedAt = now;
			return false;
		}

		Optional<AbstractWidget> goal = this.choice.apply(Players.widgets(this.slot));
		if (goal.isPresent() && Players.isUnderCursor(this.slot, goal.get())) {
			return true;
		}

		this.press(this.next(goal.map(AbstractWidget::getRectangle).orElse(null)), now);
		return false;
	}

	private void press(final PadButton direction, final long now) {
		this.pad.steer(direction, true);
		this.pressed = direction;
		this.changedAt = now;
	}

	/** Towards the goal, first up or down. If that didn't work from here, any other way. */
	private PadButton next(final @Nullable ScreenRectangle goal) {
		int x = Players.cursor(this.slot).x();
		int y = Players.cursor(this.slot).y();
		Stream<PadButton> towards = goal == null
			? Stream.of(PadButton.DPAD_DOWN)
			: Stream.of(
				y < goal.top() ? PadButton.DPAD_DOWN : y > goal.bottom() ? PadButton.DPAD_UP : null,
				x < goal.left() ? PadButton.DPAD_RIGHT : x > goal.right() ? PadButton.DPAD_LEFT : null
			);
		Stream<PadButton> others = Stream.of(PadButton.DPAD_DOWN, PadButton.DPAD_RIGHT, PadButton.DPAD_UP, PadButton.DPAD_LEFT);
		PadButton direction = Stream.concat(towards, others)
			.filter(button -> button != null && !this.tried.contains(new Attempt(x, y, button)))
			.findFirst()
			.orElse(null);
		if (direction == null) {
			this.tried.clear();
			return PadButton.DPAD_DOWN;
		}

		this.tried.add(new Attempt(x, y, direction));
		return direction;
	}
}
