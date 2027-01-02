package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import dev.couchcraft.profile.Skins;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** The body, the hand and the face in the list of players all get the skin from here. */
@Mixin(PlayerInfo.class)
public abstract class PlayerInfoMixin {
	@Shadow
	@Final
	private GameProfile profile;

	@ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
	private PlayerSkin couchcraft$skinOfTheProfile(final PlayerSkin own) {
		return Skins.of(this.profile.id(), own);
	}
}
