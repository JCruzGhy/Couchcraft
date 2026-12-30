package dev.couchcraft.compat.architectury.mixin;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Architectury sends what is too big for one packet in parts, and puts them back together under the ID of whoever sent them. What comes
 * from the server has none, because a client only has one player. Here each gets their own: the recipes of REI go to everyone at once when
 * somebody comes in, and with their parts mixed up the last to finish was thrown out of the world.
 */
@Mixin(targets = "dev.architectury.networking.transformers.SplitPacketTransformer")
public abstract class SplitPacketTransformerMixin {
	@ModifyArg(
		method = "inbound",
		at = @At(
			value = "INVOKE",
			target = "Ldev/architectury/networking/transformers/SplitPacketTransformer$PartKey;<init>(Ldev/architectury/networking/NetworkManager$Side;Ljava/util/UUID;)V"
		)
	)
	private @Nullable UUID couchcraft$partsOfEachPlayer(final @Nullable UUID sender) {
		PlayerContext receiver = Couch.current();
		return sender != null || receiver == null || receiver.profile() == null ? sender : receiver.profile().id();
	}
}
