package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.couchcraft.input.MenuTargets.Target;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.junit.jupiter.api.Test;

/** On a menu like the one for choosing a profile: a wide button, rows of two, and one at the bottom. */
class MenuTargetsTest {
	private static final Target PLAY = target(5, 40, 310, 20);
	private static final Target ANA = target(5, 80, 150, 20);
	private static final Target RENAME_ANA = target(165, 80, 150, 20);
	private static final Target BEN = target(5, 105, 150, 20);
	private static final Target RENAME_BEN = target(165, 105, 150, 20);
	private static final Target CANCEL = target(60, 200, 200, 20);
	private static final List<Target> MENU = List.of(PLAY, ANA, RENAME_ANA, BEN, RENAME_BEN, CANCEL);

	private static Target target(final int x, final int y, final int width, final int height) {
		return new Target(new Widget(), new ScreenRectangle(x, y, width, height));
	}

	private static final class Widget implements GuiEventListener {
		@Override
		public void setFocused(final boolean focused) {
		}

		@Override
		public boolean isFocused() {
			return false;
		}
	}

	private static Optional<Target> from(final Target target, final ScreenDirection direction) {
		return MenuTargets.next(MENU, target.place().left() + target.place().width() / 2, target.place().top() + target.place().height() / 2, direction);
	}

	@Test
	void itGoesToTheNextRowInTheSameColumn() {
		assertEquals(Optional.of(BEN), from(ANA, ScreenDirection.DOWN));
		assertEquals(Optional.of(RENAME_BEN), from(RENAME_ANA, ScreenDirection.DOWN));
		assertEquals(Optional.of(ANA), from(BEN, ScreenDirection.UP));
	}

	@Test
	void itGoesToTheSideInTheSameRow() {
		assertEquals(Optional.of(RENAME_ANA), from(ANA, ScreenDirection.RIGHT));
		assertEquals(Optional.of(BEN), from(RENAME_BEN, ScreenDirection.LEFT));
	}

	@Test
	void widthsDoNotNeedToMatch() {
		assertEquals(Optional.of(ANA), from(PLAY, ScreenDirection.DOWN));
		assertEquals(Optional.of(PLAY), from(RENAME_ANA, ScreenDirection.UP));
		assertEquals(Optional.of(CANCEL), from(RENAME_BEN, ScreenDirection.DOWN));
	}

	@Test
	void itStaysWhereThereIsNothingAhead() {
		assertEquals(Optional.empty(), from(PLAY, ScreenDirection.UP));
		assertEquals(Optional.empty(), from(CANCEL, ScreenDirection.DOWN));
		assertEquals(Optional.empty(), from(ANA, ScreenDirection.LEFT));
	}

	/** The stick can leave the cursor anywhere. */
	@Test
	void itStartsFromTheCursorWhenThatIsOnNothing() {
		assertEquals(Optional.of(RENAME_ANA), MenuTargets.next(MENU, 200, 70, ScreenDirection.DOWN));
		assertEquals(Optional.of(CANCEL), MenuTargets.next(MENU, 20, 150, ScreenDirection.DOWN));
	}

	/** The slots of an inventory touch each other, and the hotbar is a bit further down. */
	@Test
	void itGoesFromSlotToSlot() {
		Target slot = target(7, 119, 18, 18);
		Target beside = target(25, 119, 18, 18);
		Target hotbar = target(7, 141, 18, 18);
		List<Target> slots = List.of(slot, beside, hotbar);
		assertEquals(Optional.of(beside), MenuTargets.next(slots, 16, 128, ScreenDirection.RIGHT));
		assertEquals(Optional.of(slot), MenuTargets.next(slots, 34, 128, ScreenDirection.LEFT));
		assertEquals(Optional.of(hotbar), MenuTargets.next(slots, 16, 128, ScreenDirection.DOWN));
	}

	@Test
	void theCursorStopsOnTheNearestTarget() {
		assertEquals(Optional.of(ANA), MenuTargets.nearest(MENU, 10, 82, 6.0));
		List<Target> slots = List.of(target(100, 100, 18, 18), target(140, 100, 18, 18));
		assertEquals(Optional.of(slots.getFirst()), MenuTargets.nearest(slots, 120, 109, 6.0));
		assertEquals(Optional.of(slots.getLast()), MenuTargets.nearest(slots, 137, 109, 6.0));
		assertEquals(Optional.empty(), MenuTargets.nearest(slots, 109, 130, 6.0));
	}

	@Test
	void aMenuStartsAtTheTop() {
		assertEquals(Optional.of(PLAY), MenuTargets.topmost(MENU));
		assertEquals(Optional.of(ANA), MenuTargets.topmost(List.of(RENAME_ANA, BEN, ANA)));
	}
}
