package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import dev.couchcraft.net.GuestIds;
import java.util.UUID;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs on the integrated server thread. A couch guest logs in with their profile's fixed ID instead of one derived
 * from their name, so the world keeps their inventory, XP, advancements and spawn when they rename the profile.
 */
@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class ServerLoginPacketListenerImplMixin {
	@Shadow
	@Final
	private Connection connection;

	@Shadow
	@Final
	private MinecraftServer server;

	@Shadow
	public abstract void disconnect(final Component reason);

	/** A LAN player can have joined since the picker opened. Reject the new guest before vanilla evicts a duplicate. */
	@Inject(method = "verifyLoginAndFinishConnectionSetup", at = @At("HEAD"), cancellable = true)
	private void couchcraft$checkGuestOnServer(final GameProfile profile, final CallbackInfo ci) {
		if (!this.connection.isMemoryConnection() || !profile.id().equals(GuestIds.of(profile.name()))) {
			return;
		}

		PlayerList players = this.server.getPlayerList();
		if (players.getPlayer(profile.id()) != null || players.getPlayerByName(profile.name()) != null) {
			this.disconnect(Component.translatable("couchcraft.join.on_server", profile.name()));
			ci.cancel();
		}
	}

	@WrapOperation(
		method = "handleHello",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/core/UUIDUtil;createOfflineProfile(Ljava/lang/String;)Lcom/mojang/authlib/GameProfile;")
	)
	private GameProfile couchcraft$profileId(final String name, final Operation<GameProfile> original) {
		UUID id = this.connection.isMemoryConnection() ? GuestIds.of(name) : null;
		return id != null ? new GameProfile(id, name) : original.call(name);
	}
}
