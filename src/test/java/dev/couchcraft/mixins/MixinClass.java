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
 * One of Couchcraft's mixins or of its dev tools', read from its bytecode: a mixin class itself can't be loaded.
 *
 * @param targets the classes it changes
 * @param methods the methods its injectors name in those classes, as {@code name} or {@code name(descriptor)}
 * @param optional whether the classes it changes may not be there
 */
record MixinClass(String name, List<String> targets, List<String> methods, boolean optional) {
	private static final List<String> MODS = List.of("couchcraft", "couchcraft-dev");
	private static final String COMPAT_PREFIX = "couchcraft.compat.";
	private static final String CONFIG_SUFFIX = ".mixins.json";
	private static final String MIXIN_ANNOTATION = "Lorg/spongepowered/asm/mixin/Mixin;";
	private static final String PSEUDO_ANNOTATION = "Lorg/spongepowered/asm/mixin/Pseudo;";

	/** The mixins that apply here: the core ones, and those for the mods that are installed. Some can do without what they change. */
	static List<MixinClass> installed() throws IOException {
		List<MixinClass> mixins = new ArrayList<>();
		for (String mod : MODS) {
			for (String config : configs(mod)) {
				if (!config.startsWith(COMPAT_PREFIX) || FabricLoader.getInstance().isModLoaded(modOf(config))) {
					inConfig(mod, config).stream().filter(mixin -> !mixin.optional || mixin.targets.stream().allMatch(MixinClass::exists)).forEach(mixins::add);
				}
			}
		}

		return mixins;
	}

private static boolean exists(final String className) {
	return MixinClass.class.getClassLoader().getResource(className.replace('.', '/') + ".class") != null;
}

/** The IDs of the mods that have a compat mixin config, {@code couchcraft.compat.<mod>.mixins.json}. */
	static List<String> modsWithMixins() throws IOException {
		return configs("couchcraft").stream().filter(config -> config.startsWith(COMPAT_PREFIX)).map(MixinClass::modOf).toList();
	}

	private static String modOf(final String config) {
		return config.substring(COMPAT_PREFIX.length(), config.length() - CONFIG_SUFFIX.length());
	}

	private static List<String> configs(final String mod) throws IOException {
		return strings(readJson(mod, "fabric.mod.json"), "mixins");
	}

	private static List<MixinClass> inConfig(final String mod, final String config) throws IOException {
		JsonObject json = readJson(mod, config);
		String mixinPackage = json.get("package").getAsString();
		List<MixinClass> mixins = new ArrayList<>();
		for (String name : strings(json, "client")) {
			mixins.add(read(mod, name, mixinPackage + "." + name));
		}

		return mixins;
	}

	private static MixinClass read(final String mod, final String name, final String className) throws IOException {
		ClassNode node = new ClassNode();
		try (InputStream bytes = Files.newInputStream(resource(mod, className.replace('.', '/') + ".class"))) {
			new ClassReader(bytes).accept(node, ClassReader.SKIP_CODE);
		}

		AnnotationNode mixin = node.invisibleAnnotations.stream().filter(annotation -> annotation.desc.equals(MIXIN_ANNOTATION)).findFirst().orElseThrow();
		Stream<String> classes = listValue(mixin, "value").map(type -> ((Type)type).getClassName());
		Stream<String> classNames = listValue(mixin, "targets").map(String.class::cast);
		Stream<String> methods = node.methods.stream().flatMap(MixinClass::annotations).flatMap(annotation -> listValue(annotation, "method")).map(String.class::cast);
		boolean optional = node.invisibleAnnotations.stream().anyMatch(annotation -> annotation.desc.equals(PSEUDO_ANNOTATION));
		return new MixinClass(name, Stream.concat(classes, classNames).toList(), methods.distinct().toList(), optional);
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

	private static JsonObject readJson(final String mod, final String path) throws IOException {
		return JsonParser.parseString(Files.readString(resource(mod, path))).getAsJsonObject();
	}

	private static Path resource(final String mod, final String path) {
		return FabricLoader.getInstance().getModContainer(mod).orElseThrow().findPath(path).orElseThrow();
	}

	@Override
	public String toString() {
		return this.name;
	}
}
