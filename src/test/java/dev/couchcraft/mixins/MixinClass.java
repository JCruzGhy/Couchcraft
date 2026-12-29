package dev.couchcraft.mixins;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * One of Couchcraft's mixins, read from its bytecode: a mixin class itself can't be loaded.
 *
 * @param targets the classes it changes
 * @param methods the methods its injectors name in those classes, as {@code name} or {@code name(descriptor)}
 */
record MixinClass(String name, List<String> targets, List<String> methods) {
	private static final String COMPAT_PREFIX = "couchcraft.compat.";
	private static final String CONFIG_SUFFIX = ".mixins.json";
	private static final String MIXIN_ANNOTATION = "Lorg/spongepowered/asm/mixin/Mixin;";

	/** The mixins that apply here: the core ones, and those for the mods that are installed. */
	static List<MixinClass> installed() throws IOException {
		List<MixinClass> mixins = new ArrayList<>();
		for (String config : configs()) {
			if (!config.startsWith(COMPAT_PREFIX) || FabricLoader.getInstance().isModLoaded(modOf(config))) {
				mixins.addAll(inConfig(config));
			}
		}

		return mixins;
	}

	/** The IDs of the mods that have a compat mixin config, {@code couchcraft.compat.<mod>.mixins.json}. */
	static List<String> modsWithMixins() throws IOException {
		return configs().stream().filter(config -> config.startsWith(COMPAT_PREFIX)).map(MixinClass::modOf).toList();
	}

	private static String modOf(final String config) {
		return config.substring(COMPAT_PREFIX.length(), config.length() - CONFIG_SUFFIX.length());
	}

	private static List<String> configs() throws IOException {
		return strings(readJson("fabric.mod.json"), "mixins");
	}

	private static List<MixinClass> inConfig(final String config) throws IOException {
		JsonObject json = readJson(config);
		String mixinPackage = json.get("package").getAsString();
		List<MixinClass> mixins = new ArrayList<>();
		for (String name : strings(json, "client")) {
			mixins.add(read(name, mixinPackage + "." + name));
		}

		return mixins;
	}

	private static MixinClass read(final String name, final String className) throws IOException {
		ClassNode node = new ClassNode();
		try (InputStream bytes = Files.newInputStream(resource(className.replace('.', '/') + ".class"))) {
			new ClassReader(bytes).accept(node, ClassReader.SKIP_CODE);
		}

		AnnotationNode mixin = node.invisibleAnnotations.stream().filter(annotation -> annotation.desc.equals(MIXIN_ANNOTATION)).findFirst().orElseThrow();
		Stream<String> classes = listValue(mixin, "value").map(type -> ((Type)type).getClassName());
		Stream<String> classNames = listValue(mixin, "targets").map(String.class::cast);
		Stream<String> methods = node.methods.stream().flatMap(MixinClass::annotations).flatMap(annotation -> listValue(annotation, "method")).map(String.class::cast);
		return new MixinClass(name, Stream.concat(classes, classNames).toList(), methods.distinct().toList());
	}

	private static Stream<AnnotationNode> annotations(final MethodNode method) {
		return Stream.of(method.visibleAnnotations, method.invisibleAnnotations).filter(Objects::nonNull).flatMap(List::stream);
	}

	/** The elements of an annotation's array {@code key}, or nothing. ASM lists the values as key, value, key, value. */
	private static Stream<?> listValue(final AnnotationNode annotation, final String key) {
		int index = annotation.values == null ? -1 : annotation.values.indexOf(key);
		return index < 0 ? Stream.empty() : ((List<?>)annotation.values.get(index + 1)).stream();
	}

	private static List<String> strings(final JsonObject json, final String key) {
		return json.getAsJsonArray(key).asList().stream().map(JsonElement::getAsString).toList();
	}

	private static JsonObject readJson(final String path) throws IOException {
		return JsonParser.parseString(Files.readString(resource(path))).getAsJsonObject();
	}

	private static Path resource(final String path) {
		return FabricLoader.getInstance().getModContainer("couchcraft").orElseThrow().findPath(path).orElseThrow();
	}

	@Override
	public String toString() {
		return this.name;
	}
}
