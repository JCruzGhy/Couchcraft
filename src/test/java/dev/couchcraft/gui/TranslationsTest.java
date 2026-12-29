package dev.couchcraft.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.couchcraft.context.ScreenPart;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LdcInsnNode;

class TranslationsTest {
	private static final ModContainer MOD = FabricLoader.getInstance().getModContainer("couchcraft").orElseThrow();
	private static final Pattern KEY = Pattern.compile("couchcraft\\.[a-z]+\\.[a-z0-9_]+");
	private static final Pattern PLACEHOLDER = Pattern.compile("%s");

	private static Map<String, String> texts(final String... codes) {
		Map<String, String> texts = new HashMap<>();
		Translations.addTo(texts, List.of(codes));
		return texts;
	}

	/** Every language but English, which is where the others get what they don't translate. */
	static Stream<String> translated() {
		return Translations.FILES.values().stream().filter(file -> !file.equals("en_us"));
	}

	@Test
	void everyFileInTheFolderIsUsed() throws IOException {
		try (Stream<Path> files = Files.list(MOD.findPath("assets/couchcraft/lang").orElseThrow())) {
			Set<String> names = files.map(file -> file.getFileName().toString().replace(".json", "")).collect(Collectors.toSet());
			assertEquals(names, Set.copyOf(Translations.FILES.values()));
		}
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("translated")
	void everyTextIsTranslated(final String language) {
		Map<String, String> english = texts("en_us");
		Map<String, String> other = texts(language);

		assertEquals(new TreeSet<>(english.keySet()), new TreeSet<>(other.keySet()));
		english.forEach((key, text) -> assertEquals(placeholders(text), placeholders(other.get(key)), key));
	}

	private static long placeholders(final String text) {
		return PLACEHOLDER.matcher(text).results().count();
	}

	@Test
	void theCodeAndTheFilesHaveTheSameKeys() throws IOException {
		assertEquals(new TreeSet<>(texts("en_us").keySet()), keysInTheCode());
	}

	private static Set<String> keysInTheCode() throws IOException {
		Set<String> keys = new TreeSet<>();
		for (ScreenPart part : ScreenPart.values()) {
			keys.add(((TranslatableContents)part.label().getContents()).getKey());
		}

		try (Stream<Path> files = Files.walk(MOD.findPath("dev/couchcraft").orElseThrow())) {
			for (Path file : files.filter(path -> path.toString().endsWith(".class")).toList()) {
				ClassNode node = new ClassNode();
				new ClassReader(Files.readAllBytes(file)).accept(node, ClassReader.SKIP_DEBUG);
				node.methods.forEach(method -> method.instructions.forEach(instruction -> {
					if (instruction instanceof LdcInsnNode constant && constant.cst instanceof String text && KEY.matcher(text).matches()) {
						keys.add(text);
					}
				}));
			}
		}

		return keys;
	}

	@Test
	void theVariantsOfALanguageShareItsFile() {
		assertEquals(texts("es_es"), texts("en_us", "es_mx"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"es_mx", "es_ar", "es_es"})
	void spanishSurvivesEnglishResourcesAndRespectsUserOverrides(final String code, @TempDir final Path root) throws IOException {
		Path lang = Files.createDirectories(root.resolve("assets/couchcraft/lang"));
		Files.copy(MOD.findPath("assets/couchcraft/lang/en_us.json").orElseThrow(), lang.resolve("en_us.json"));
		Files.writeString(lang.resolve(code + ".json"), "{\"couchcraft.profiles.rename\":\"Personalizado\"}");
		PackLocationInfo info = new PackLocationInfo("test", Component.empty(), PackSource.DEFAULT, Optional.empty());
		try (var resources = new MultiPackResourceManager(PackType.CLIENT_RESOURCES, List.of(new PathPackResources(info, root)))) {
			ClientLanguage language = ClientLanguage.loadFrom(resources, List.of("en_us", code), false);
			assertEquals("Nuevo perfil", language.getOrDefault("couchcraft.profiles.new", ""));
			assertEquals("Personalizado", language.getOrDefault("couchcraft.profiles.rename", ""));
		}
	}

	@Test
	void otherLanguagesReadEnglish() {
		assertEquals(texts("en_us"), texts("en_us", "de_de"));
		assertTrue(texts("de_de").isEmpty());
	}
}
