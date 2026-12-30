package dev.couchcraft.compat.skniro_furniture.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A book desk without a book has no pages, so its page went from 0 to -1. That threw everybody out of the world whenever its contents were
 * sent again, for one player too, and it would have happened again on coming back.
 */
@Mixin(targets = "com.skniro.skniro_furniture.block.entity.BookDeskBlockEntity")
public abstract class BookDeskBlockEntityMixin {
	@WrapOperation(method = {"loadAdditional", "setCurrentPage"}, at = @At(value = "INVOKE", target = "Ljava/lang/Math;clamp(JII)I"), require = 2)
	private int couchcraft$clampWithoutPages(final long page, final int first, final int last, final Operation<Integer> original) {
		return original.call(page, first, Math.max(first, last));
	}
}
