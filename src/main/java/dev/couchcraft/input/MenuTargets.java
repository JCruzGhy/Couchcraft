package dev.couchcraft.input;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractStringWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;

/**
 * What the cursor can go to in a menu. Vanilla has something like it for the arrow keys, but it moves the keyboard
 * focus, which would leave P1 typing nowhere, and it doesn't know where the cursor is.
 */
final class MenuTargets {
	/** Something to click, and where it is now. */
	record Target(GuiEventListener widget, ScreenRectangle place) {
		static Target of(final AbstractWidget widget) {
			return new Target(widget, widget.getRectangle());
		}

		/** Zero if the point is on it. */
		private double distanceTo(final double x, final double y) {
			double dx = Math.max(Math.max(this.place.left() - x, x - this.place.right()), 0.0);
			double dy = Math.max(Math.max(this.place.top() - y, y - this.place.bottom()), 0.0);
			return Math.hypot(dx, dy);
		}
	}

	private MenuTargets() {
	}

	/** Everything that can be clicked, and can be seen whole. */
	static List<Target> visibleIn(final Screen screen) {
		List<Target> targets = new ArrayList<>();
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

	private static void addFrom(final ContainerEventHandler container, final ScreenRectangle visible, final List<Target> targets) {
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
				targets.add(new Target(child, place));
			}
		}
	}

	/** Creative has two rows sharing a selection. The recipe book owns its own row. */
	static void changeTab(final Screen screen, final int direction) {
		List<TabNavigationBar> bars = new ArrayList<>();
		for (GuiEventListener child : screen.children()) {
			if (child instanceof TabNavigationBar bar && bar.isActive()) {
				bars.add(bar);
			} else if (child instanceof RecipeBookComponent<?> book && book.isActive()) {
				book.children().stream().filter(TabNavigationBar.class::isInstance).map(TabNavigationBar.class::cast).forEach(bars::add);
			}
		}

		record Choice(TabNavigationBar bar, int index) {}
		List<Choice> choices = new ArrayList<>();
		int selected = -1;
		for (TabNavigationBar bar : bars) {
			for (int i = 0; i < bar.children().size(); i++) {
				if (bar.children().get(i) instanceof TabButton button && button.isActive()) {
					if (button.isSelected()) {
						selected = choices.size();
					}

					choices.add(new Choice(bar, i));
				}
			}
		}

		if (selected >= 0 && choices.size() > 1) {
			Choice next = choices.get(Math.floorMod(selected + direction, choices.size()));
			next.bar.selectTab(next.index, true);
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

	/** Where to start on a screen that doesn't say it. */
	static Optional<Target> first(final Screen screen, final List<Target> targets) {
		if (screen instanceof AbstractContainerScreen<?>) {
			return nearest(targets, screen.width / 2.0, screen.height / 2.0, Double.MAX_VALUE);
		}

		if (screen instanceof ConfirmScreen) {
			// The last one is "No", or "Cancel".
			return targets.isEmpty() ? Optional.empty() : Optional.of(targets.getLast());
		}

		return topmost(targets);
	}

	/** Not a text box: opening the keyboard is hardly ever the first thing to do. */
	static Optional<Target> topmost(final List<Target> targets) {
		return targets.stream()
			.filter(target -> !(target.widget() instanceof EditBox))
			.min(Comparator.<Target>comparingInt(target -> target.place().top()).thenComparingInt(target -> target.place().left()));
	}

	/** The nearest target in that direction from a point, or from the target it is on. Those straight ahead go first, in reading order. */
	static Optional<Target> next(final List<Target> targets, final int x, final int y, final ScreenDirection direction) {
		ScreenRectangle from = targets.stream()
			.map(Target::place)
			.filter(place -> place.containsPoint(x, y))
			.findFirst()
			.orElse(new ScreenRectangle(x, y, 1, 1));
		ScreenAxis across = direction.getAxis().orthogonal();
		return targets.stream()
			.filter(target -> gapAhead(from, target.place(), direction) > 0)
			.min(Comparator.comparingInt(target -> gapAhead(from, target.place(), direction) + 2 * gapBetween(from, target.place(), across)));
	}

	/** The target that point is on, or else the nearest one within {@code distance}. */
	static Optional<Target> nearest(final List<Target> targets, final double x, final double y, final double distance) {
		return targets.stream().filter(target -> target.distanceTo(x, y) <= distance).min(Comparator.comparingDouble(target -> target.distanceTo(x, y)));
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
