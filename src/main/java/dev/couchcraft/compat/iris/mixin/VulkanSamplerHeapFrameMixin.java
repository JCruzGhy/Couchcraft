package dev.couchcraft.compat.iris.mixin;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * With Vulkan, Iris remembers which texture it last put in each place of its descriptor heap, by the handle of its view, and skips it when it is
 * the same one. But the driver gives the handle of a destroyed view to another. That one was taken for the old one and never put in its place, so
 * the graphics card read a texture that was gone: it stopped answering or the device was lost, most often on entering a world, when many are
 * destroyed and made. Minecraft destroys them between submissions, so whatever was remembered is only good for one. Each program asks again for
 * all it uses, which writes them again.
 */
@Mixin(targets = "net.irisshaders.iris.vulkan.VulkanSamplerHeap$Frame", remap = false)
public abstract class VulkanSamplerHeapFrameMixin {
	@Shadow
	@Final
	private Long2ObjectMap<?> written;

	@Inject(method = "begin", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/Long2ObjectMap;clear()V"))
	private void couchcraft$forgetLastSubmission(final CallbackInfo ci) {
		this.written.clear();
	}
}
