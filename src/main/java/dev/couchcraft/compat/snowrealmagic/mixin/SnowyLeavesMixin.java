package dev.couchcraft.compat.snowrealmagic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.compat.NotFinal;
import dev.couchcraft.compat.snowrealmagic.SnowOfAll;
import dev.couchcraft.context.Couch;
import java.util.concurrent.ConcurrentMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Snow! Real Magic! knows one player: when they went to another dimension, or away, everybody's trees lost their snow. Each one has their own,
 * see {@code SharedState} and {@link SnowOfAll}.
 */
@NotFinal
@Mixin(targets = "snownee.snow.client.SnowyLeaves")
public abstract class SnowyLeavesMixin {
	@Unique
	private static final SnowOfAll<Object> couchcraft$ALL = new SnowOfAll<>();

	@WrapOperation(
		method = {"onChunkLoad", "lambda$onChunkLoad$0"},
		at = @At(value = "INVOKE", target = "Ljava/util/concurrent/ConcurrentMap;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),
		require = 2
	)
	private static Object couchcraft$remember(final ConcurrentMap<Long, Object> snow, final Object chunk, final Object data, final Operation<Object> original) {
		if (Couch.ready()) {
			couchcraft$ALL.add(Couch.current(), snow);
		}

		return original.call(snow, chunk, data);
	}

	@WrapOperation(
		method = "snowLevelAt",
		at = @At(value = "INVOKE", target = "Ljava/util/concurrent/ConcurrentMap;get(Ljava/lang/Object;)Ljava/lang/Object;")
	)
	private static Object couchcraft$ofAnyone(final ConcurrentMap<Long, Object> snow, final Object chunk, final Operation<Object> original) {
		Object found = couchcraft$ALL.in(chunk);
		return found == null ? original.call(snow, chunk) : found;
	}
}
