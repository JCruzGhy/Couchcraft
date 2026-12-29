package dev.couchcraft.compat.iris.mixin;

import dev.couchcraft.context.Couch;
import net.irisshaders.iris.pipeline.transform.TransformPatcher;
import net.irisshaders.iris.pipeline.transform.WorldShaderTransformer;
import net.irisshaders.iris.pipeline.transform.vulkan.VulkanShaderPatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Iris remembers the shaders it has translated, as many as one player needs. With players in three dimensions they don't fit, so the
 * same ones were thrown away and translated again every time somebody travelled, with everybody's picture stopped meanwhile.
 */
@Mixin({TransformPatcher.class, VulkanShaderPatcher.class, WorldShaderTransformer.class})
public abstract class ShaderCachesMixin {
	@ModifyArg(method = "<clinit>", at = @At(value = "INVOKE", target = "Lio/github/douira/glsl_transformer/util/LRUCache;<init>(I)V"))
	private static int couchcraft$roomForEveryone(final int size) {
		return size * Couch.MAX_PLAYERS;
	}
}
