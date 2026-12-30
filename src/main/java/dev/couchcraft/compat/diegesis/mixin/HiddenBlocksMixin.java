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

/** The pots and boards that are drawn piece by piece. See {@link HiddenBlocksOfAll}. */
@Mixin(targets = "com.pockyl.diegesis.impl.client.HiddenBlocks")
public abstract class HiddenBlocksMixin {
	@Unique
	private static final HiddenBlocksOfAll couchcraft$ALL = new HiddenBlocksOfAll();

	@Shadow
	private static volatile LongOpenHashSet hiddenPacked;

	@Inject(method = "sync", at = @At("RETURN"))
	private static void couchcraft$remember(final CallbackInfo ci) {
		if (Couch.ready()) {
			couchcraft$ALL.change(Couch.current(), hiddenPacked);
		}
	}

	@ModifyReturnValue(method = "isHidden(Lnet/minecraft/core/BlockPos;)Z", at = @At("RETURN"))
	private static boolean couchcraft$byAnyone(final boolean hidden, final BlockPos pos) {
		return hidden || couchcraft$ALL.contains(pos.asLong());
	}

	@ModifyReturnValue(method = "isHidden(III)Z", at = @At("RETURN"))
	private static boolean couchcraft$byAnyone(final boolean hidden, final int x, final int y, final int z) {
		return hidden || couchcraft$ALL.contains(BlockPos.asLong(x, y, z));
	}
}
