package dev.couchcraft.mixin.access;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CreativeModeTabs.class)
public interface CreativeTabsAccessor {
	@Accessor("CACHED_PARAMETERS")
	static CreativeModeTab.@Nullable ItemDisplayParameters couchcraft$parameters() {
		throw new AssertionError();
	}

	@Accessor("CACHED_PARAMETERS")
	static void couchcraft$setParameters(final CreativeModeTab.@Nullable ItemDisplayParameters parameters) {
		throw new AssertionError();
	}
}
