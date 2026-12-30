package dev.couchcraft.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.couchcraft.context.Couch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** What waits for the graphics card, like a picture of the screen, also comes back while P1 is live. See {@link BlockableEventLoopMixin}. */
@Mixin(RenderSystem.class)
public abstract class RenderSystemMixin {
	@ModifyVariable(method = "queueFencedTask", at = @At("HEAD"), argsOnly = true)
	private static Runnable couchcraft$rememberWhoItIsFor(final Runnable task) {
		return Couch.forWhoeverIsLive(task);
	}
}
