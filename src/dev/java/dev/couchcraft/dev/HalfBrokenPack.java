package dev.couchcraft.dev;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** A shader pack that makes everything look orange, except in one dimension, where it doesn't compile. */
final class HalfBrokenPack {
	static final String NAME = "couchcraft-half-broken";
	static final ResourceKey<Level> BROKEN_IN = Level.NETHER;

	private static final String VERTEX = """
		#version 120
		varying vec2 place;

		void main() {
			gl_Position = ftransform();
			place = gl_MultiTexCoord0.st;
		}
		""";
	private static final String FRAGMENT = """
		#version 120
		uniform sampler2D colortex0;
		varying vec2 place;

		void main() {
			gl_FragColor = vec4(texture2D(colortex0, place).rgb * vec3(1.0, 0.75, 0.55), 1.0);
		}
		""";
	private static final String BROKEN_FRAGMENT = FRAGMENT.replace("texture2D", "thisDoesNotExist");
	/** By the names packs use for the overworld, the End and the Nether. */
	private static final Map<String, String> FRAGMENTS = Map.of("world0", FRAGMENT, "world1", FRAGMENT, "world-1", BROKEN_FRAGMENT);

	private HalfBrokenPack() {
	}

	static void writeIn(final Path shaderPacks) {
		FRAGMENTS.forEach((dimension, fragment) -> {
			try {
				Path directory = Files.createDirectories(shaderPacks.resolve(NAME).resolve("shaders").resolve(dimension));
				Files.writeString(directory.resolve("final.vsh"), VERTEX);
				Files.writeString(directory.resolve("final.fsh"), fragment);
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		});
	}
}
