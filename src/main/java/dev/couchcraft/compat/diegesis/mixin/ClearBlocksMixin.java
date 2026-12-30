package dev.couchcraft.compat.diegesis.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.compat.diegesis.HiddenBlocksOfAll;
import dev.couchcraft.context.Couch;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What is in the way of somebody who is cooking. See {@link HiddenBlocksOfAll}. */
@Mixin(targets = "com.pockyl.diegesis.impl.client.render.ClearBlocks")
public abstract class ClearBlocksMixin {
	@Unique
	private static final HiddenBlocksOfAll couchcraft$ALL = new HiddenBlocksOfAll();

	@Shadow
	private static volatile LongOpenHashSet hidden;

	@Inject(method = "publish", at = @At("RETURN"))
	private static void couchcraft$remember(final CallbackInfo ci) {
		if (Couch.ready()) {
			couchcraft$ALL.change(Couch.current(), hidden);
		}
	}

	@ModifyReturnValue(method = "hides(Lnet/minecraft/core/BlockPos;)Z", at = @At("RETURN"))
	private static boolean couchcraft$forAnyone(final boolean hides, final BlockPos pos) {
		return hides || couchcraft$ALL.contains(pos.asLong());
	}

	@ModifyReturnValue(method = "hides(III)Z", at = @At("RETURN"))
	private static boolean couchcraft$forAnyone(final boolean hides, final int x, final int y, final int z) {
		return hides || couchcraft$ALL.contains(BlockPos.asLong(x, y, z));
	}
}
