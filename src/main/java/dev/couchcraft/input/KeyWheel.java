package dev.couchcraft.input;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.KeyMapping;
import org.jspecify.annotations.Nullable;

/** A few keys around a wheel, for one player to choose with a stick. It has a page for each mod, or more if they don't fit. */
public final class KeyWheel {
	static final int KEYS_IN_A_PAGE = 8;
	/** How far the stick has to go to choose one. Less than that is letting go of it. */
	private static final float CHOOSING_TILT = 0.5F;

	private List<Page> pages = List.of();
	/** Kept when it closes: people often want the same mod again. */
	private int pageNumber;
	private @Nullable KeyMapping chosen;
	/** The last one that was pressed from here, until a mod takes it. */
	private @Nullable KeyMapping pressed;

	/** @param keys clockwise, from the top */
	public record Page(KeyMapping.Category category, List<KeyMapping> keys) {
		/** The one the stick points at, all the way to the edge or not. */
		KeyMapping at(final Stick stick) {
			double turn = Math.atan2(stick.x(), -stick.y()) / (2.0 * Math.PI);
			return this.keys.get(Math.floorMod(Math.round(turn * this.keys.size()), this.keys.size()));
		}
	}

	static List<Page> pagesOf(final List<KeyMapping> keys) {
		Map<KeyMapping.Category, List<KeyMapping>> byCategory = new LinkedHashMap<>();
		keys.forEach(key -> byCategory.computeIfAbsent(key.getCategory(), category -> new ArrayList<>()).add(key));
		List<Page> pages = new ArrayList<>();
		byCategory.forEach((category, all) -> Lists.partition(all, KEYS_IN_A_PAGE).forEach(some -> pages.add(new Page(category, some))));
		return pages;
	}

	/** Without any keys it stays closed. */
	void open(final List<KeyMapping> keys) {
		this.pages = pagesOf(keys);
		this.pageNumber = Math.min(this.pageNumber, Math.max(0, this.pages.size() - 1));
	}

	/** @return the key they had chosen, if any */
	Optional<KeyMapping> close() {
		Optional<KeyMapping> key = Optional.ofNullable(this.chosen);
		this.pages = List.of();
		this.chosen = null;
		key.ifPresent(chosenKey -> this.pressed = chosenKey);
		return key;
	}

	/** Whether {@code key} was the last one pressed from here. Only once for each time, for the mods that don't look at their own key. */
	public boolean take(final KeyMapping key) {
		if (this.pressed != key) {
			return false;
		}

		this.pressed = null;
		return true;
	}

	void turnPage(final int step) {
		this.pageNumber = Math.floorMod(this.pageNumber + step, this.pages.size());
	}

	void point(final Stick stick) {
		this.chosen = Math.hypot(stick.x(), stick.y()) < CHOOSING_TILT ? null : this.page().at(stick);
	}

	// ---------------------------------------------------------------- for drawing it

	public boolean isOpen() {
		return !this.pages.isEmpty();
	}

	public Page page() {
		return this.pages.get(this.pageNumber);
	}

	/** From 1. */
	public int pageNumber() {
		return this.pageNumber + 1;
	}

	public int pageCount() {
		return this.pages.size();
	}

	public @Nullable KeyMapping chosen() {
		return this.chosen;
	}
}
