package dev.couchcraft.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ScreenPartTest {
	private record Split(int players, int width, int height, TwoPlayerLayout twoPlayerLayout, ThreePlayerLayout threePlayerLayout) {
		List<ScreenPart> parts() {
			return ScreenPart.forPlayers(this.players, this.twoPlayerLayout, this.threePlayerLayout);
		}

		List<Viewport> viewports() {
			return this.parts().stream().map(part -> part.in(this.width, this.height)).toList();
		}
	}

	static List<Split> splits() {
		int[][] windows = {{854, 480}, {1280, 720}, {1366, 768}, {1921, 1081}, {3440, 1440}, {1080, 1920}};
		List<Split> splits = new ArrayList<>();
		for (int[] window : windows) {
			for (TwoPlayerLayout twoPlayerLayout : TwoPlayerLayout.values()) {
				for (ThreePlayerLayout threePlayerLayout : ThreePlayerLayout.values()) {
					for (int players = 1; players <= Couch.MAX_PLAYERS; players++) {
						splits.add(new Split(players, window[0], window[1], twoPlayerLayout, threePlayerLayout));
					}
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
	void namesSayWhereEachPartIs(final Split split) {
		for (ScreenPart part : split.parts()) {
			Viewport viewport = part.in(split.width, split.height);
			String name = part.name();
			assertEquals(name.contains("BOTTOM"), viewport.y() > 0, name);
			assertEquals(name.contains("RIGHT"), viewport.x() > 0, name);
			assertEquals(name.contains("TOP"), viewport.y() == 0 && viewport.height() < split.height, name);
			assertEquals(name.contains("LEFT"), viewport.x() == 0 && viewport.width() < split.width, name);
		}
	}
}
