package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.authlib.GameProfile;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.context.HostSeat;
import dev.couchcraft.net.GuestLogins;
import dev.couchcraft.net.SavedOwner;
import java.util.UUID;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.players.NameAndId;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The owner is whoever has P1's place, and the guests are family. */
@Mixin(IntegratedServer.class)
public abstract class IntegratedServerMixin {
	@ModifyExpressionValue(
		method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getGameProfile()Lcom/mojang/authlib/GameProfile;")
	)
	private GameProfile couchcraft$profileOwnsIt(final GameProfile account) {
		return HostSeat.gameProfile(account);
	}

	/** The terrain that is loaded first is the one around whoever is coming in. */
	@ModifyExpressionValue(
		method = "selectLevelLoadFocusPos", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/WorldData;getSinglePlayerUUID()Ljava/util/UUID;")
	)
	private @Nullable UUID couchcraft$loadAroundTheHost(final @Nullable UUID lastOwner) {
		GameProfile host = ((IntegratedServer)(Object)this).getSingleplayerProfile();
		return host == null || SavedOwner.inherits(host.id()) ? lastOwner : host.id();
	}

	/** Runs on the server thread. If the world allows commands, couch guests may use them like the host. */
	@Inject(method = "getProfilePermissions", at = @At("HEAD"), cancellable = true)
	private void couchcraft$guestsAreFamily(final NameAndId nameAndId, final CallbackInfoReturnable<LevelBasedPermissionSet> cir) {
		if (CouchConfig.get().guestsInheritCheats
			&& GuestLogins.contains(nameAndId.id())
			&& ((IntegratedServer)(Object)this).getWorldData().isAllowCommands()) {
			cir.setReturnValue(LevelBasedPermissionSet.GAMEMASTER);
		}
	}
}
