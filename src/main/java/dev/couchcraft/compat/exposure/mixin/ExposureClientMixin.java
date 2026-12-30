package dev.couchcraft.compat.exposure.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import io.github.mortuusars.exposure.ExposureClient;
import io.github.mortuusars.exposure.util.cycles.Cycles;
import java.util.Map;
import java.util.WeakHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A photograph waits here to be taken in the middle of the next picture of the game. With one list for everyone, that was the picture of
 * whoever was drawn first: P2 pressed the button and the photograph was of what P1 was looking at.
 */
@Mixin(ExposureClient.class)
public abstract class ExposureClientMixin {
	@Unique
	private static final Map<PlayerContext, Cycles> couchcraft$OF_GUESTS = new WeakHashMap<>();

	@ModifyReturnValue(method = "cycles", at = @At("RETURN"))
	private static Cycles couchcraft$ofThisPlayer(final Cycles ofP1) {
		return Couch.isGuestActive() ? couchcraft$OF_GUESTS.computeIfAbsent(Couch.current(), guest -> new Cycles()) : ofP1;
	}
}
