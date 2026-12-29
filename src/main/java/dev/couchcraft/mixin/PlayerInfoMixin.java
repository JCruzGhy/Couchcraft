package dev.couchcraft.mixin;

import com.mojang.authlib.GameProfile;
import dev.couchcraft.profile.Skins;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The body, the hand and the face in the list of players all get the skin from here. */
@Mixin(PlayerInfo.class)
public abstract class PlayerInfoMixin {
	@Shadow
	@Final
	private GameProfile profile;

	@Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
	private void couchcraft$skinOfTheProfile(final CallbackInfoReturnable<PlayerSkin> cir) {
		PlayerSkin skin = Skins.of(this.profile.id());
		if (skin != null) {
			cir.setReturnValue(skin);
		}
	}
}
