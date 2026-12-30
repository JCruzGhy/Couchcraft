package dev.couchcraft.compat.presencefootsteps.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.compat.presencefootsteps.StepsHeardOnce;
import java.util.stream.Stream;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Those whose steps sound around the player who is live. See {@link StepsHeardOnce}. */
@Mixin(targets = "eu.ha3.presencefootsteps.sound.FootstepsTargetSelector")
public abstract class FootstepsTargetSelectorMixin {
	@ModifyReturnValue(method = "getTargets", at = @At("RETURN"))
	private Stream<? extends Entity> couchcraft$heardOnce(final Stream<? extends Entity> targets) {
		return targets.filter(StepsHeardOnce::isForThisPlayer);
	}
}
