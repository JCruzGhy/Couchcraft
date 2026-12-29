package dev.couchcraft.dev.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.couchcraft.dev.Harness;
import dev.couchcraft.input.Gamepads;
import java.util.Set;
import org.lwjgl.sdl.SDLJoystick;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Whoever picks up a controller while a script plays would come into its game. */
@Mixin(Gamepads.class)
public abstract class GamepadsMixin {
	@WrapWithCondition(method = "refresh", at = @At(value = "INVOKE", target = "Ljava/util/Set;add(Ljava/lang/Object;)Z"))
	private static boolean couchcraft$onlyVirtualOnes(final Set<Object> present, final Object id) {
		return !Harness.isPlaying() || SDLJoystick.SDL_IsJoystickVirtual((Integer)id);
	}
}
