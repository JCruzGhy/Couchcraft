package dev.couchcraft.context;

import dev.couchcraft.mixin.access.CreativeInventoryAccessor;
import dev.couchcraft.mixin.access.CreativeTabAccessor;
import dev.couchcraft.mixin.access.CreativeTabsAccessor;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Each connection has its own registry lookup. Alternating lookups invalidates vanilla's entire catalogue every tick. */
final class CreativeInventoryState {
	private @Nullable SimpleContainer items;
	private @Nullable CreativeModeTab selected;
	private CreativeModeTab.@Nullable ItemDisplayParameters parameters;
	private List<Contents> tabs = List.of();

	/** Vanilla replaces both collections when it rebuilds a tab. Keep their references, including the search set's equality rules. */
	private record Contents(CreativeTabAccessor tab, Collection<ItemStack> visible, Set<ItemStack> searchable) {
		static Contents of(final CreativeModeTab tab) {
			CreativeTabAccessor access = (CreativeTabAccessor)tab;
			return new Contents(access, access.couchcraft$displayItems(), access.couchcraft$searchItems());
		}

		void restore() {
			this.tab.couchcraft$setDisplayItems(this.visible);
			this.tab.couchcraft$setSearchItems(this.searchable);
		}
	}

	void saveFromLive() {
		this.items = CreativeInventoryAccessor.couchcraft$items();
		this.selected = CreativeInventoryAccessor.couchcraft$tab();
		CreativeModeTab.ItemDisplayParameters live = CreativeTabsAccessor.couchcraft$parameters();
		if (live != this.parameters) {
			this.parameters = live;
			this.tabs = live == null ? List.of() : CreativeModeTabs.allTabs().stream().map(Contents::of).toList();
		}
	}

	void loadIntoLive() {
		// Slots retain the container they were built with, even after another player opens the catalogue.
		if (this.items == null || this.selected == null) {
			this.items = new SimpleContainer(CreativeInventoryAccessor.couchcraft$items().getContainerSize());
			this.selected = CreativeModeTabs.getDefaultTab();
		}

		CreativeInventoryAccessor.couchcraft$setItems(this.items);
		CreativeInventoryAccessor.couchcraft$setTab(this.selected);
		CreativeTabsAccessor.couchcraft$setParameters(this.parameters);
		this.tabs.forEach(Contents::restore);
	}
}
