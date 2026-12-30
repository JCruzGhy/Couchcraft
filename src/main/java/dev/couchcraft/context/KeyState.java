package dev.couchcraft.context;

import dev.couchcraft.mixin.access.KeyMappingAccessor;
import dev.couchcraft.mixin.access.ToggleKeyMappingAccessor;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.ToggleKeyMapping;

/**
 * One player's copy of every key binding's live state. {@code KeyMapping} keeps that state in static-reachable
 * instances, so it is saved and restored whenever the active player changes, which is many times in each frame.
 */
public final class KeyState {
	private List<Key> keys = List.of();

	public void saveFromLive() {
		this.addMissing();
		this.keys.forEach(Key::saveFromLive);
	}

	public void loadIntoLive() {
		this.addMissing();
		this.keys.forEach(Key::loadIntoLive);
	}

	/** All of them the first time. Later only if a mod adds one while the game runs. */
	private void addMissing() {
		Collection<KeyMapping> all = KeyMappingAccessor.couchcraft$all().values();
		if (this.keys.size() != all.size()) {
			this.keys = all.stream().map(Key::new).toList();
		}
	}

	/** Not pressed until something else is saved. */
	private static final class Key {
		private final KeyMapping mapping;
		private boolean down;
		private int clicks;
		private boolean releasedByScreen;

		private Key(final KeyMapping mapping) {
			this.mapping = mapping;
		}

		private void saveFromLive() {
			KeyMappingAccessor access = (KeyMappingAccessor)this.mapping;
			this.down = access.couchcraft$isDownRaw();
			this.clicks = access.couchcraft$clickCount();
			if (this.mapping instanceof ToggleKeyMapping) {
				this.releasedByScreen = ((ToggleKeyMappingAccessor)this.mapping).couchcraft$releasedByScreen();
			}
		}

		private void loadIntoLive() {
			KeyMappingAccessor access = (KeyMappingAccessor)this.mapping;
			access.couchcraft$setDownRaw(this.down);
			access.couchcraft$setClickCount(this.clicks);
			if (this.mapping instanceof ToggleKeyMapping) {
				((ToggleKeyMappingAccessor)this.mapping).couchcraft$setReleasedByScreen(this.releasedByScreen);
			}
		}
	}
}
