package dev.couchcraft.dev.mixin;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Options.class)
public interface OptionsAccessor {
	/** As Fabric API does to add the keys of mods. */
	@Mutable
	@Accessor("keyMappings")
	void couchcraft$setKeyMappings(KeyMapping[] keys);
}
