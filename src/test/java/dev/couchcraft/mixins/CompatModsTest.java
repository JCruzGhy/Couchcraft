package dev.couchcraft.mixins;

import static org.junit.jupiter.api.Assertions.assertTrue;

import net.fabricmc.loader.api.FabricLoader;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** {@link MixinApplicationTest} skips the mixins of a mod that isn't installed; this keeps compatTest from skipping any. */
@Tag("compat")
class CompatModsTest {
	@ParameterizedTest(name = "{0}")
	@MethodSource("dev.couchcraft.mixins.MixinClass#modsWithMixins")
	void isInstalled(final String modId) {
		assertTrue(FabricLoader.getInstance().isModLoaded(modId), "add " + modId + " to compatMods in build.gradle");
	}
}
