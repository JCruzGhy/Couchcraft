package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.couchcraft.gui.Translations;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** See {@link Translations}. They go in first, so a resource pack can still replace them. */
@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin {
	@ModifyExpressionValue(method = "loadFrom", at = @At(value = "NEW", target = "()Ljava/util/HashMap;"))
	private static HashMap<String, String> couchcraft$addTranslations(
		final HashMap<String, String> translations, @Local(argsOnly = true) final List<String> codes
	) {
		Translations.addTo(translations, codes);
		return translations;
	}
}
