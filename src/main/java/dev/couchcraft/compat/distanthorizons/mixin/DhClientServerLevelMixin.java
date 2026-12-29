package dev.couchcraft.compat.distanthorizons.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.seibel.distanthorizons.core.level.ClientLevelModule;
import com.seibel.distanthorizons.core.level.DhClientServerLevel;
import com.seibel.distanthorizons.core.render.RenderBufferHandler;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import dev.couchcraft.compat.distanthorizons.PlayerHorizons;
import dev.couchcraft.context.Couch;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One dimension of a world opened on this computer. What it does with its tree of far terrain, it does with those of {@link PlayerHorizons} too. */
@Mixin(DhClientServerLevel.class)
public abstract class DhClientServerLevelMixin {
	@Unique
	private final PlayerHorizons couchcraft$horizons = new PlayerHorizons((DhClientServerLevel)(Object)this);

	@Shadow
	@Final
	public ClientLevelModule clientside;

	@WrapMethod(method = "clientTick")
	private void couchcraft$tickEveryTree(final Operation<Void> original) {
		if (!this.couchcraft$horizons.tick(this.clientside)) {
			original.call();
		}
	}

	/** It is the live player's world, which can be another dimension. The colors of the terrain come from it. */
	@ModifyReturnValue(method = "getClientLevelWrapper", at = @At("RETURN"))
	private @Nullable IClientLevelWrapper couchcraft$worldOfThisDimension(final @Nullable IClientLevelWrapper live) {
		return Couch.isSplit() ? this.couchcraft$horizons.world(live) : live;
	}

	@WrapMethod(method = "getRenderBufferHandler")
	private @Nullable RenderBufferHandler couchcraft$drawTheirTree(final Operation<RenderBufferHandler> original) {
		return Couch.isGuestActive() ? this.couchcraft$horizons.buffersFor(Couch.current()) : original.call();
	}

	@Inject(method = "onWorldGenTaskComplete", at = @At("TAIL"))
	private void couchcraft$showToGuests(final long pos, final CallbackInfo ci) {
		this.couchcraft$horizons.forEachGuest(tree -> tree.reloadPos(pos));
	}

	@Inject(method = "clearRenderCache", at = @At("TAIL"))
	private void couchcraft$clearGuests(final boolean clearExistingData, final CallbackInfo ci) {
		this.couchcraft$horizons.forEachGuest(tree -> tree.clearRenderCache(clearExistingData));
	}

	@Inject(method = "close", at = @At("HEAD"))
	private void couchcraft$closeGuests(final CallbackInfo ci) {
		this.couchcraft$horizons.close();
	}
}
