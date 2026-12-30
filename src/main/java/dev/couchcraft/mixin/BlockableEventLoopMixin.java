package dev.couchcraft.mixin;

import dev.couchcraft.context.Couch;
import net.minecraft.client.Minecraft;
import net.minecraft.util.thread.BlockableEventLoop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The game's list of things to do before the next frame. P1 is live by then, so each one remembers who it was for. */
@Mixin(BlockableEventLoop.class)
public abstract class BlockableEventLoopMixin {
	@ModifyVariable(method = "schedule", at = @At("HEAD"), argsOnly = true)
	private Runnable couchcraft$rememberWhoItIsFor(final Runnable task) {
		return (Object)this instanceof Minecraft minecraft && minecraft.isSameThread() ? Couch.forWhoeverIsLive(task) : task;
	}
}
