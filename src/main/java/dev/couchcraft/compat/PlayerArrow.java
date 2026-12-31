package dev.couchcraft.compat;

import dev.couchcraft.context.PlayerContext;
import net.minecraft.util.ARGB;

/** The arrow of a player on a map, in their color. It points where they look. */
public final class PlayerArrow {
	/** Pointing up. '#' is outline, '+' is fill. */
	private static final String[] PICTURE = {
		"    #    ",
		"   #+#   ",
		"   #+#   ",
		"  #+++#  ",
		"  #+++#  ",
		" #+++++# ",
		" #+++++# ",
		"#+++#+++#",
		"#+## ##+#",
		"##     ##"
	};
	private static final int OUTLINE = 0xFF111111;

	private PlayerArrow() {
	}

	@FunctionalInterface
	public interface Pixels {
		/** A row of them, from the middle of the arrow. */
		void fill(float left, float top, float right, float bottom, int color);
	}

	public static void draw(final PlayerContext player, final Pixels pixels) {
		int fill = ARGB.opaque(player.color().rgb());
		for (int row = 0; row < PICTURE.length; row++) {
			String line = PICTURE[row];
			for (int start = 0; start < line.length(); ) {
				char kind = line.charAt(start);
				int end = start + 1;
				while (end < line.length() && line.charAt(end) == kind) {
					end++;
				}

				if (kind != ' ') {
					float left = start - line.length() / 2.0F;
					float top = row - PICTURE.length / 2.0F;
					pixels.fill(left, top, left + end - start, top + 1.0F, kind == '#' ? OUTLINE : fill);
				}

				start = end;
			}
		}
	}
}
