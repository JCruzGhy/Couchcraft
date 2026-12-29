package dev.couchcraft.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.couchcraft.context.Layouts.TwoPlayer;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class LayoutsTest {
	private record Split(int players, int width, int height, TwoPlayer twoPlayer) {
		List<Viewport> viewports() {
			return Layouts.compute(this.players, this.width, this.height, this.twoPlayer);
		}

		List<String> names() {
			return Layouts.screenNames(this.players, this.twoPlayer).stream().map(Layouts.ScreenName::key).toList();
		}
	}

	static List<Split> splits() {
		int[][] windows = {{854, 480}, {1280, 720}, {1366, 768}, {1921, 1081}, {3440, 1440}, {1080, 1920}};
		List<Split> splits = new ArrayList<>();
		for (int[] window : windows) {
			for (TwoPlayer twoPlayer : TwoPlayer.values()) {
				for (int players = 1; players <= Couch.MAX_PLAYERS; players++) {
					splits.add(new Split(players, window[0], window[1], twoPlayer));
				}
			}
		}

		return splits;
	}

	private static boolean overlap(final Viewport a, final Viewport b) {
		return a.x() < b.x() + b.width() && b.x() < a.x() + a.width() && a.y() < b.y() + b.height() && b.y() < a.y() + a.height();
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("splits")
	void everyPlayerHasTheirOwnPartOfTheWindow(final Split split) {
		List<Viewport> viewports = split.viewports();

		assertEquals(split.players, viewports.size());
		for (int i = 0; i < viewports.size(); i++) {
			Viewport viewport = viewports.get(i);
			assertTrue(viewport.x() >= 0 && viewport.y() >= 0, viewport.toString());
			assertTrue(viewport.x() + viewport.width() <= split.width && viewport.y() + viewport.height() <= split.height, viewport.toString());
			for (Viewport other : viewports.subList(i + 1, viewports.size())) {
				assertFalse(overlap(viewport, other), viewport + " and " + other);
			}
		}
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("splits")
	void namesSayWhereEachScreenIs(final Split split) {
		List<Viewport> viewports = split.viewports();
		List<String> names = split.names();

		assertEquals(viewports.size(), names.size());
		for (int i = 0; i < names.size(); i++) {
			Viewport viewport = viewports.get(i);
			String name = names.get(i);
			assertEquals(name.contains("bottom"), viewport.y() > 0, name);
			assertEquals(name.contains("right"), viewport.x() > 0, name);
			assertEquals(name.contains("top"), viewport.y() == 0 && viewport.height() < split.height, name);
			assertEquals(name.contains("left"), viewport.x() == 0 && viewport.width() < split.width, name);
		}
	}
}
