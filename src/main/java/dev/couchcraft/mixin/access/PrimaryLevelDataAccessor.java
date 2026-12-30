package dev.couchcraft.mixin.access;

import java.util.UUID;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PrimaryLevelData.class)
public interface PrimaryLevelDataAccessor {
	@Mutable
	@Accessor("singlePlayerUUID")
	void couchcraft$setSinglePlayerUUID(UUID owner);
}
