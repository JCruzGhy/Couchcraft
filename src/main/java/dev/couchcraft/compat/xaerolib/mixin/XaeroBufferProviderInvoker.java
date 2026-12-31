package dev.couchcraft.compat.xaerolib.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "xaero.lib.client.graphics.XaeroBufferProvider")
public interface XaeroBufferProviderInvoker {
	@Invoker("getBuffer")
	BufferBuilder couchcraft$getBuffer(RenderType type);
}
