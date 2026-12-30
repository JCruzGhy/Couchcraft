package dev.couchcraft.compat.create.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Using a threshold switch that isn't looking at anything closed the game, for one player too: its range is empty, from 0 to -1. */
@Mixin(targets = "com.simibubi.create.content.redstone.thresholdSwitch.ThresholdSwitchScreen")
public abstract class ThresholdSwitchScreenMixin {
	@WrapOperation(method = "updateInputBoxes", at = @At(value = "INVOKE", target = "Ljava/lang/Math;clamp(JII)I"))
	private int couchcraft$clampToAnEmptyRange(final long value, final int min, final int max, final Operation<Integer> original) {
		return original.call(value, min, Math.max(min, max));
	}
}
