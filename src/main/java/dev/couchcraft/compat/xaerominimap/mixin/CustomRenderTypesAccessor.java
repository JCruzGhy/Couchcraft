package dev.couchcraft.compat.xaerominimap.mixin;

import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "xaero.common.graphics.CustomRenderTypes")
public interface CustomRenderTypesAccessor {
	/** Plain colors, without a texture. */
	@Accessor("COLORED_WAYPOINTS_BGS")
	static RenderType couchcraft$plain() {
		throw new AssertionError();
	}
}
