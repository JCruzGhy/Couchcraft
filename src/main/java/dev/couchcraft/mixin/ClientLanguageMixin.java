package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.couchcraft.gui.Translations;
import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Add each language after the previous one's packs, before this one's overrides. Otherwise en_us hides es_mx. */
@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin {
	@Inject(
		method = "loadFrom",
		at = @At(value = "INVOKE", target = "Ljava/lang/String;format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;")
	)
	private static void couchcraft$addTranslations(
		final CallbackInfoReturnable<ClientLanguage> cir, @Local final Map<String, String> translations, @Local final String languageCode
	) {
		Translations.addTo(translations, List.of(languageCode));
	}
}
