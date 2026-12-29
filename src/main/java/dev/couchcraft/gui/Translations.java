package dev.couchcraft.gui;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import net.minecraft.locale.Language;
import org.slf4j.Logger;

/**
 * Couchcraft's texts, in {@code assets/couchcraft/lang/}. Minecraft reads languages from resource packs, and a mod's files are only
 * one of those with Fabric API installed, which Couchcraft doesn't need.
 */
public final class Translations {
	private static final Logger LOGGER = LogUtils.getLogger();
	/** The file of each language. All its variants use it: Mexican Spanish ({@code es_mx}) reads {@code es_es}. */
	static final Map<String, String> FILES = Map.of("en", "en_us", "es", "es_es");

	private Translations() {
	}

	/** @param codes the language in use, after the ones that fill in what it doesn't translate */
	public static void addTo(final Map<String, String> translations, final List<String> codes) {
		for (String code : codes) {
			String file = FILES.get(code.split("_")[0]);
			if (file != null) {
				read(file, translations);
			}
		}
	}

	private static void read(final String file, final Map<String, String> translations) {
		try (InputStream json = Translations.class.getResourceAsStream("/assets/couchcraft/lang/" + file + ".json")) {
			Language.loadFromJson(json, translations::put);
		} catch (IOException e) {
			LOGGER.warn("[Couchcraft] Could not read the {} texts", file, e);
		}
	}
}
