package dev.couchcraft.compat.entity_model_features;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class PoseOfEachViewTest {
	private static final UUID PLAYER = UUID.fromString("2b7db1fa-1341-4c9a-90f4-e8ec1ce5a2e2");

	/** The body that each of four sees, and the arm that its owner does. */
	@Test
	void everyWayOfSeeingAPlayerHasItsOwn() {
		Set<UUID> keys = IntStream.range(0, 4)
			.boxed()
			.flatMap(viewer -> Stream.of(PoseOfEachView.key(PLAYER, viewer, false), PoseOfEachView.key(PLAYER, viewer, true)))
			.collect(Collectors.toSet());
		assertEquals(8, keys.size());
	}

	@Test
	void itIsTheSameInEveryFrame() {
		assertEquals(PoseOfEachView.key(PLAYER, 1, true), PoseOfEachView.key(PLAYER, 1, true));
	}
}
