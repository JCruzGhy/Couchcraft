package dev.couchcraft.input;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractStringWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;

/**
 * What the D-pad can take the cursor to in a menu. Vanilla has something like it for the arrow keys, but it moves the keyboard
 * focus, which would leave P1 typing nowhere, and it doesn't know where the cursor is.
 */
final class MenuTargets {
	private MenuTargets() {
	}

	/** The place of everything that can be clicked, and can be seen whole. */
	static List<ScreenRectangle> visibleIn(final Screen screen) {
		List<ScreenRectangle> targets = new ArrayList<>();
		addFrom(whatTakesClicks(screen), screen.getRectangle(), targets);
		return targets;
	}

	/** In a narrow view the recipe book is drawn instead of the slots. */
	private static ContainerEventHandler whatTakesClicks(final Screen screen) {
		return screen.children()
			.stream()
			.filter(child -> child instanceof RecipeBookComponent<?> book && book.isActive() && book.isWidthTooNarrow())
			.map(ContainerEventHandler.class::cast)
			.findFirst()
			.orElse(screen);
	}

	private static void addFrom(final ContainerEventHandler container, final ScreenRectangle visible, final List<ScreenRectangle> targets) {
		for (GuiEventListener child : container.children()) {
			ScreenRectangle place = child.getRectangle();
			if (child instanceof AbstractWidget widget && !widget.isActive() || child instanceof AbstractStringWidget) {
				continue;
			}

			if (child instanceof ContainerEventHandler inner) {
				// The widgets of a row stay where they were last drawn, so only the row knows if it has been scrolled away.
				if (visible.intersects(place)) {
					addFrom(inner, inner instanceof AbstractScrollArea ? place : visible, targets);
				}
			} else if (visible.encompasses(place) && place.width() > 0) {
				targets.add(place);
			}
		}
	}

	static Optional<AbstractScrollArea> listAt(final Screen screen, final int x, final int y) {
		return screen.children()
			.stream()
			.filter(AbstractScrollArea.class::isInstance)
			.map(AbstractScrollArea.class::cast)
			.filter(list -> list.getRectangle().containsPoint(x, y))
			.findFirst();
	}

	/** The nearest target in that direction from a point, or from the target it is on. Those straight ahead go first, in reading order. */
	static Optional<ScreenRectangle> next(final List<ScreenRectangle> targets, final int x, final int y, final ScreenDirection direction) {
		ScreenRectangle from = targets.stream().filter(target -> target.containsPoint(x, y)).findFirst().orElse(new ScreenRectangle(x, y, 1, 1));
		ScreenAxis across = direction.getAxis().orthogonal();
		return targets.stream()
			.filter(target -> gapAhead(from, target, direction) > 0)
			.min(Comparator.comparingInt(target -> gapAhead(from, target, direction) + 2 * gapBetween(from, target, across)));
	}

	/** The target that point is on, or else the nearest one if its middle is within {@code distance}. */
	static Optional<ScreenRectangle> nearest(final List<ScreenRectangle> targets, final int x, final int y, final int distance) {
		return targets.stream()
			.filter(target -> target.containsPoint(x, y))
			.findFirst()
			.or(() -> targets.stream()
				.filter(target -> distanceToMiddle(target, x, y) <= distance)
				.min(Comparator.comparingDouble(target -> distanceToMiddle(target, x, y))));
	}

	private static double distanceToMiddle(final ScreenRectangle target, final int x, final int y) {
		return Math.hypot(target.left() + target.width() / 2.0 - x, target.top() + target.height() / 2.0 - y);
	}

	/** How far {@code target} starts after {@code from} ends. Zero or less if it isn't ahead. */
	private static int gapAhead(final ScreenRectangle from, final ScreenRectangle target, final ScreenDirection direction) {
		int gap = target.getBoundInDirection(direction.getOpposite()) - from.getBoundInDirection(direction);
		return direction.isPositive() ? gap : -gap;
	}

	/** How far apart they are to the sides, or zero if one is straight ahead of the other. */
	private static int gapBetween(final ScreenRectangle from, final ScreenRectangle target, final ScreenAxis axis) {
		return Math.max(0, Math.max(gapAhead(from, target, axis.getPositive()), gapAhead(from, target, axis.getNegative())));
	}
}
