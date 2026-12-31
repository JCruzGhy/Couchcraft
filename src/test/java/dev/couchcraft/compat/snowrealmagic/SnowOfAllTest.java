package dev.couchcraft.compat.snowrealmagic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.PlayerContexts;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SnowOfAllTest {
	private static final long CHUNK = 7L;

	private final PlayerContext p1 = PlayerContexts.player(0);
	private final PlayerContext p2 = PlayerContexts.player(1);
	private final Map<Long, String> ofP1 = new HashMap<>();
	private final Map<Long, String> ofP2 = new HashMap<>();
	private final SnowOfAll<String> snow = new SnowOfAll<>();

	@Test
	void theSnowOfP1StaysWhenP2ForgetsTheirs() {
		this.snow.add(this.p1, this.ofP1);
		this.snow.add(this.p2, this.ofP2);
		this.ofP1.put(CHUNK, "deep");
		this.ofP2.put(CHUNK, "deep");
		this.ofP2.clear();
		assertEquals("deep", this.snow.in(CHUNK));
	}

	@Test
	void whereNobodyHasSnowThereIsNone() {
		assertNull(this.snow.in(CHUNK));
		this.snow.add(this.p1, this.ofP1);
		assertNull(this.snow.in(CHUNK));
	}
}
