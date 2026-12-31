package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

class KeyWheelTest {
	private static final KeyMapping.Category MAP = category("map");
	private static final KeyMapping.Category BACKPACK = category("backpack");
	private static final Stick UP = new Stick(0.0F, -1.0F);
	private static final Stick RIGHT = new Stick(1.0F, 0.0F);
	private static final Stick DOWN = new Stick(0.0F, 1.0F);
	private static final Stick LEFT = new Stick(-1.0F, 0.0F);

	private final KeyWheel wheel = new KeyWheel();

	private static KeyMapping.Category category(final String name) {
		return KeyMapping.Category.register(Identifier.fromNamespaceAndPath("couchcraft-test", name));
	}

	private static List<KeyMapping> keys(final KeyMapping.Category category, final int count) {
		return IntStream.range(0, count).mapToObj(i -> new KeyMapping(category.id().getPath() + i, InputConstants.UNKNOWN.getValue(), category)).toList();
	}

	private Optional<KeyMapping> chooseAndClose(final Stick stick) {
		this.wheel.point(stick);
		return this.wheel.close();
	}

	@Test
	void theStickChoosesTheKeyOnThatSide() {
		List<KeyMapping> keys = keys(MAP, 4);
		List<Stick> sides = List.of(UP, RIGHT, DOWN, LEFT);
		for (int i = 0; i < keys.size(); i++) {
			this.wheel.open(keys);
			assertEquals(Optional.of(keys.get(i)), this.chooseAndClose(sides.get(i)));
		}
	}

	@Test
	void theClosestKeyIsChosen() {
		List<KeyMapping> keys = keys(MAP, 8);
		this.wheel.open(keys);
		assertEquals(Optional.of(keys.get(7)), this.chooseAndClose(new Stick(-0.6F, -0.7F)));
	}

	@Test
	void lettingGoOfTheStickChoosesNothing() {
		this.wheel.open(keys(MAP, 3));
		this.wheel.point(UP);
		assertEquals(Optional.empty(), this.chooseAndClose(new Stick(0.1F, -0.2F)));
	}

	@Test
	void eachModHasPagesOfItsOwn() {
		List<KeyMapping> ofTheMap = keys(MAP, KeyWheel.KEYS_IN_A_PAGE + 1);
		List<KeyMapping> ofTheBackpack = keys(BACKPACK, 2);
		List<KeyWheel.Page> pages = KeyWheel.pagesOf(Stream.concat(ofTheMap.stream(), ofTheBackpack.stream()).toList());
		assertEquals(List.of(8, 1, 2), pages.stream().map(page -> page.keys().size()).toList());
		assertEquals(List.of(MAP, MAP, BACKPACK), pages.stream().map(KeyWheel.Page::category).toList());
	}

	@Test
	void thePagesGoRoundAndTheLastOneIsRemembered() {
		List<KeyMapping> keys = keys(MAP, KeyWheel.KEYS_IN_A_PAGE + 1);
		this.wheel.open(keys);
		this.wheel.turnPage(-1);
		assertEquals(2, this.wheel.pageNumber());
		this.wheel.close();
		this.wheel.open(keys);
		assertEquals(2, this.wheel.pageNumber());
		this.wheel.turnPage(1);
		assertEquals(1, this.wheel.pageNumber());
	}

	@Test
	void withoutKeysItStaysClosed() {
		this.wheel.open(List.of());
		assertFalse(this.wheel.isOpen());
		this.wheel.open(keys(MAP, 1));
		assertTrue(this.wheel.isOpen());
	}

	/** Ping Wheel does not look at its own key if it is also the one of picking blocks. */
	@Test
	void aModCanTakeWhatWasPressedOnce() {
		List<KeyMapping> keys = keys(MAP, 2);
		this.wheel.open(keys);
		this.chooseAndClose(UP);
		this.wheel.close();
		assertFalse(this.wheel.take(keys.get(1)));
		assertTrue(this.wheel.take(keys.get(0)));
		assertFalse(this.wheel.take(keys.get(0)));
	}
}
