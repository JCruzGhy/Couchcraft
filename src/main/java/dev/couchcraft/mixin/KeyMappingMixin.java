package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.input.ButtonNames;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** See {@link ButtonNames}. */
@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
	@ModifyReturnValue(method = "getTranslatedKeyMessage", at = @At("RETURN"))
	private Component couchcraft$onTheirController(final Component onKeyboard) {
		return ButtonNames.of((KeyMapping)(Object)this).orElse(onKeyboard);
	}
}
