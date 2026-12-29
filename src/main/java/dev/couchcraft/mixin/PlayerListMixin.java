package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.net.SavedOwner;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Runs on the server thread. Whose things each player gets, see {@link SavedOwner}. */
@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
	@Shadow
	@Final
	private MinecraftServer server;

	@WrapOperation(
		method = "loadPlayerData",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;isSingleplayerOwner(Lnet/minecraft/server/players/NameAndId;)Z")
	)
	private boolean couchcraft$onlyTheAccountInherits(final MinecraftServer instance, final NameAndId player, final Operation<Boolean> original) {
		return SavedOwner.inherits(player.id());
	}

	@Inject(method = "save", at = @At("TAIL"))
	private void couchcraft$accountHasItsOwnThings(final ServerPlayer player, final CallbackInfo ci) {
		SavedOwner.onSaved(this.server.getWorldData(), player.getUUID());
	}
}
