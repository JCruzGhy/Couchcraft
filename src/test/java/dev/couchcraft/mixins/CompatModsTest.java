package dev.couchcraft.mixins;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** {@link MixinApplicationTest} skips the mixins of a mod that isn't installed; this keeps compatTest from skipping any. */
@Tag("compat")
class CompatModsTest {
	/** Their files have to be put by hand where {@code build.gradle} says. Without them, this says so instead of failing. */
	private static final Set<String> NOT_ON_MODRINTH = Set.of("create", "reviveteammates");

	@ParameterizedTest(name = "{0}")
	@MethodSource("dev.couchcraft.mixins.MixinClass#modsWithMixins")
	void isInstalled(final String modId) {
		boolean installed = FabricLoader.getInstance().isModLoaded(modId);
		assumeFalse(!installed && NOT_ON_MODRINTH.contains(modId), modId + " is only on CurseForge, and its file is not there");
		assertTrue(installed, "add " + modId + " to compatMods in build.gradle");
	}
}
