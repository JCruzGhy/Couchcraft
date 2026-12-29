package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.net.SavedOwner;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.WorldData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Runs on the server thread. See {@link SavedOwner}. */
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
	@WrapOperation(
		method = "saveAllChunks",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/storage/LevelStorageSource$LevelStorageAccess;saveDataTag(Lnet/minecraft/world/level/storage/WorldData;Ljava/util/UUID;)V"
		)
	)
	private void couchcraft$accountStaysOwner(
		final LevelStorageSource.LevelStorageAccess instance, final WorldData data, final @Nullable UUID host, final Operation<Void> original
	) {
		original.call(instance, data, host == null ? null : SavedOwner.toSave(host));
	}
}
