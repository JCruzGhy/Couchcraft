package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.couchcraft.gui.SharedWorldButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.worldselection.EditWorldScreen;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/** Adds "Shared world" to the menu to edit one. */
@Mixin(EditWorldScreen.class)
public abstract class EditWorldScreenMixin {
	/** In the gap above Save, which is as tall as a button: with the largest GUI scale there is no room for one more. */
	@WrapOperation(
		method = "<init>",
		slice = @Slice(
			from = @At(
				value = "FIELD",
				target = "Lnet/minecraft/client/gui/screens/worldselection/EditWorldScreen;OPTIMIZE_BUTTON:Lnet/minecraft/network/chat/Component;"
			)
		),
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;",
			ordinal = 1
		)
	)
	private LayoutElement couchcraft$addSharedWorld(
		final LinearLayout layout, final LayoutElement gap, final Operation<LayoutElement> original, @Local(argsOnly = true) final Minecraft minecraft,
		@Local(argsOnly = true) final LevelStorageSource.LevelStorageAccess world
	) {
		return original.call(layout, SharedWorldButton.of(minecraft, world.getLevelPath(LevelResource.ROOT), gap.getWidth()));
	}
}
