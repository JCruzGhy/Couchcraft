package dev.couchcraft.compat.distanthorizons.mixin;

import com.seibel.distanthorizons.core.level.ClientLevelModule;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos2D;
import dev.couchcraft.compat.distanthorizons.PlayerHorizons;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** A tree of far terrain goes with the player it is for. */
@Mixin(ClientLevelModule.class)
public abstract class ClientLevelModuleMixin {
	@ModifyArg(
		method = "clientTick",
		at = @At(
			value = "INVOKE",
			target = "Lcom/seibel/distanthorizons/core/render/QuadTree/LodQuadTree;tryTick(Lcom/seibel/distanthorizons/core/pos/blockPos/DhBlockPos2D;)V"
		)
	)
	private DhBlockPos2D couchcraft$aroundItsPlayer(final DhBlockPos2D live) {
		return PlayerHorizons.center(live);
	}
}
