package dev.couchcraft.mixins;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Checks every mixin against the real classes. When an update of Minecraft or of a supported mod moves something a mixin
 * needs, this fails with that mixin's name; without it, the first sign is the game crashing at launch or misbehaving.
 */
@Tag("mixins")
class MixinApplicationTest {
	private static final ClassLoader GAME = MixinApplicationTest.class.getClassLoader();

	@ParameterizedTest(name = "{0}")
	@MethodSource("dev.couchcraft.mixins.MixinClass#installed")
	void appliesToEveryTarget(final MixinClass mixin) {
		assertFalse(mixin.targets().isEmpty(), "no targets found");
		for (String target : mixin.targets()) {
			// Loading a class is what applies its mixins. It must not be initialized: there is no running game here.
			assertDoesNotThrow(() -> Class.forName(target, false, GAME), target);
		}
	}

	/** Mixin is satisfied when an injector finds one of the methods it lists, so it says nothing if another is gone. */
	@ParameterizedTest(name = "{0}")
	@MethodSource("dev.couchcraft.mixins.MixinClass#installed")
	void findsEveryMethodItNames(final MixinClass mixin) throws IOException {
		for (String target : mixin.targets()) {
			List<MethodNode> existing = methodsOf(target);
			for (String wanted : mixin.methods()) {
				boolean found = existing.stream().anyMatch(method -> wanted.equals(method.name) || wanted.equals(method.name + method.desc));
				assertTrue(found, target + " has no method " + wanted);
			}
		}
	}

	private static List<MethodNode> methodsOf(final String className) throws IOException {
		ClassNode node = new ClassNode();
		try (InputStream bytes = GAME.getResourceAsStream(className.replace('.', '/') + ".class")) {
			new ClassReader(bytes).accept(node, ClassReader.SKIP_CODE);
		}

		return node.methods;
	}
}
