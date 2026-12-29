package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.couchcraft.context.Couch;
import dev.couchcraft.sound.CreditsMusic;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.Music;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The end credits tick the sound engine and the music themselves. Both exist once, so a guest's credits leave them alone.
 * They also greet the player by name, which has to be the name of whoever is reading.
 */
@Mixin(WinScreen.class)
public abstract class WinScreenMixin {
	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/MusicManager;tick()V"))
	private boolean couchcraft$musicOnce(final MusicManager instance) {
		return !Couch.isGuestActive();
	}

	@WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundManager;tick(Z)V"))
	private boolean couchcraft$soundOnce(final SoundManager instance, final boolean paused) {
		return !Couch.isGuestActive();
	}

	@WrapWithCondition(
		method = "removed", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/MusicManager;stopPlaying(Lnet/minecraft/sounds/Music;)V")
	)
	private boolean couchcraft$lastReaderStopsTheMusic(final MusicManager instance, final Music music) {
		return !CreditsMusic.isAnyoneReadingBesides((Screen)(Object)this);
	}

	@ModifyExpressionValue(method = "addPoemFile", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/User;getName()Ljava/lang/String;"))
	private String couchcraft$greetTheReader(final String hostName) {
		return Couch.isGuestActive() ? Couch.current().name() : hostName;
	}
}
