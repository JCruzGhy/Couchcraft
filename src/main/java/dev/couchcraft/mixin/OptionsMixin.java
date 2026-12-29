package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.context.Couch;
import dev.couchcraft.input.ModKeys;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Saving the options sends them to the server as {@code ClientInformation}, but only on the live player's connection. Every player
 * shares the one {@link Options}, so the others would keep what they sent when they joined. That includes the render distance, which
 * caps how far the server sends each player chunks ({@code ChunkMap#getPlayerViewDistance}), and the chat and skin settings.
 */
@Mixin(Options.class)
public abstract class OptionsMixin {
	@Unique
	private static boolean couchcraft$broadcasting;

	@Shadow
	@Final
	public KeyMapping[] keyMappings;

	@Shadow
	public abstract void broadcastOptions();

	/** Fabric API adds those of the other mods at the start of {@code load}. */
	@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;load()V"))
	private void couchcraft$tellModKeysApart(final Options instance, final Operation<Void> original) {
		ModKeys.setMinecrafts(this.keyMappings);
		original.call(instance);
	}

	@Inject(method = "broadcastOptions", at = @At("HEAD"), cancellable = true)
	private void couchcraft$everyoneSendsOptions(final CallbackInfo ci) {
		if (couchcraft$broadcasting || !Couch.isSplit()) {
			return;
		}

		couchcraft$broadcasting = true;
		try {
			Couch.forEachPlayer(this::broadcastOptions);
		} finally {
			couchcraft$broadcasting = false;
		}

		ci.cancel();
	}
}
