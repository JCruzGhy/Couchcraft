package dev.couchcraft.render;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;

/**
 * How much a player sees. Minecraft measures it from top to bottom, and the sides follow from the shape of the view. With one player above the
 * other that was 143 degrees from side to side, where a whole screen gives 112: things grew two or three times wider as they went to the edges.
 */
public final class FieldOfView {
	/** From side to side, in degrees, unless they already see more than that with the whole window. */
	private static final double WIDEST = 120.0;

	private FieldOfView() {
	}

	/** @param minecrafts what the options say, in degrees from top to bottom */
	public static int of(final PlayerContext player, final int minecrafts) {
		ControlSettings controls = player.controls();
		// Whoever has chosen one gets that.
		return controls.hasOwnFov() || !Couch.isSplit() ? controls.fov(minecrafts) : inView(minecrafts, player.viewport().aspect(), windowAspect());
	}

	private static double windowAspect() {
		int width = Couch.contexts().stream().mapToInt(player -> player.viewport().x() + player.viewport().width()).max().orElse(1);
		int height = Couch.contexts().stream().mapToInt(player -> player.viewport().y() + player.viewport().height()).max().orElse(1);
		return (double)width / height;
	}

	/**
	 * @param view the width of the view for each unit of height
	 * @param window the same of the whole window
	 */
	static int inView(final int fov, final double view, final double window) {
		double up = Math.tan(Math.toRadians(fov) / 2.0);
		double widest = Math.max(Math.tan(Math.toRadians(WIDEST) / 2.0), up * window);
		return up * view <= widest ? fov : (int)Math.round(Math.toDegrees(2.0 * Math.atan(widest / view)));
	}
}
