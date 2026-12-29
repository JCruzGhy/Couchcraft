package dev.couchcraft.context;

import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/** The part of the window one player gets: what it's called and where it is. */
public enum ScreenPart {
	FULL(Span.WHOLE, Span.WHOLE),
	TOP(Span.WHOLE, Span.FIRST_HALF),
	BOTTOM(Span.WHOLE, Span.SECOND_HALF),
	LEFT(Span.FIRST_HALF, Span.WHOLE),
	RIGHT(Span.SECOND_HALF, Span.WHOLE),
	TOP_LEFT(Span.FIRST_HALF, Span.FIRST_HALF),
	TOP_RIGHT(Span.SECOND_HALF, Span.FIRST_HALF),
	BOTTOM_LEFT(Span.FIRST_HALF, Span.SECOND_HALF),
	BOTTOM_RIGHT(Span.SECOND_HALF, Span.SECOND_HALF);

	private final Span across;
	private final Span down;

	ScreenPart(final Span across, final Span down) {
		this.across = across;
		this.down = down;
	}

	/** What a part takes of the window's width, or of its height. There is a dividing line between the halves. */
	private enum Span {
		WHOLE,
		FIRST_HALF,
		SECOND_HALF;

		int start(final int total, final int divider) {
			return this == SECOND_HALF ? FIRST_HALF.length(total, divider) + divider : 0;
		}

		int length(final int total, final int divider) {
			return switch (this) {
				case WHOLE -> total;
				case FIRST_HALF -> (total - divider) / 2;
				case SECOND_HALF -> total - this.start(total, divider);
			};
		}
	}

	/** One part for each player, in the order they are given out. */
	public static List<ScreenPart> forPlayers(final int players, final TwoPlayerLayout twoPlayerLayout, final ThreePlayerLayout threePlayerLayout) {
		return switch (players) {
			case 1 -> List.of(FULL);
			case 2 -> twoPlayerLayout == TwoPlayerLayout.STACKED ? List.of(TOP, BOTTOM) : List.of(LEFT, RIGHT);
			case 3 -> switch (threePlayerLayout) {
				case WIDE_TOP -> List.of(TOP, BOTTOM_LEFT, BOTTOM_RIGHT);
				case WIDE_BOTTOM -> List.of(BOTTOM, TOP_LEFT, TOP_RIGHT);
				case WIDE_LEFT -> List.of(LEFT, TOP_RIGHT, BOTTOM_RIGHT);
				case WIDE_RIGHT -> List.of(RIGHT, TOP_LEFT, BOTTOM_LEFT);
			};
			default -> List.of(TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT);
		};
	}

	/** Where this part is in a window of that size. */
	public Viewport in(final int width, final int height) {
		int divider = Math.max(2, Math.round(height / 540.0F) * 2);
		return new Viewport(
			this.across.start(width, divider), this.down.start(height, divider), this.across.length(width, divider), this.down.length(height, divider)
		);
	}

	public Component label() {
		return Component.translatable("couchcraft.position." + this.name().toLowerCase(Locale.ROOT));
	}
}
