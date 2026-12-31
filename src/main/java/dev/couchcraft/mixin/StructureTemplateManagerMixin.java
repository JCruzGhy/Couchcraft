package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.LoadedOnce;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Several mods bring buildings of older versions of Minecraft, and loading them could close the game while the terrain was made: {@link LoadedOnce}. */
@Mixin(StructureTemplateManager.class)
public abstract class StructureTemplateManagerMixin {
	@WrapOperation(
		method = "get",
		at = @At(value = "INVOKE", target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;")
	)
	private Object couchcraft$loadOutsideTheMap(
		final Map<Object, Object> buildings, final Object id, final Function<Object, Object> load, final Operation<Object> original
	) {
		return LoadedOnce.get(buildings, id, load);
	}
}
