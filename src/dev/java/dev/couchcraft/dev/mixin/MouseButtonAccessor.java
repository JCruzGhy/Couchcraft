package dev.couchcraft.dev.mixin;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Whether vanilla will keep dragging after a virtual controller is unplugged. */
@Mixin(MouseHandler.class)
public interface MouseButtonAccessor {
	@Accessor("activeButton")
	@Nullable MouseButtonInfo couchcraft$activeButton();
}
