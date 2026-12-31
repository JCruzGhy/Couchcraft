package dev.couchcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class LoadedOnceTest {
	/** In a map that has just been made these two go in the same place, which is when it fails. */
	private static final int CASTLE = 1;
	private static final int TOWER = 17;

	private final Map<Integer, String> buildings = new ConcurrentHashMap<>();

	@Test
	void theMapOfJavaFailsIfOneIsLoadedInsideAnother() {
		assertThrows(IllegalStateException.class, () -> this.buildings.computeIfAbsent(CASTLE, castle ->
			"castle with " + this.buildings.computeIfAbsent(TOWER, tower -> "tower")));
	}

	@Test
	void oneCanBeLoadedInsideAnother() {
		assertEquals("castle with tower", LoadedOnce.get(this.buildings, CASTLE, castle ->
			"castle with " + LoadedOnce.get(this.buildings, TOWER, tower -> "tower")));
		assertEquals(Map.of(CASTLE, "castle with tower", TOWER, "tower"), this.buildings);
	}

	@Test
	void theSecondTimeItIsAlreadyThere() {
		AtomicInteger times = new AtomicInteger();
		LoadedOnce.get(this.buildings, CASTLE, castle -> "castle " + times.incrementAndGet());
		assertEquals("castle 1", LoadedOnce.get(this.buildings, CASTLE, castle -> "castle " + times.incrementAndGet()));
	}

	@Test
	void theFirstToFinishStays() {
		assertEquals("first", LoadedOnce.get(this.buildings, CASTLE, castle -> {
			this.buildings.put(CASTLE, "first");
			return "second";
		}));
	}
}
