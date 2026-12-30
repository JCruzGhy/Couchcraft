package dev.couchcraft.compat;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** These mods are reached by reflection, so nothing else notices when an update renames something. */
@Tag("compat")
class SharedStateTest {
	@ParameterizedTest(name = "{0}")
	@MethodSource("installed")
	void theModStillHasTheFieldsWeSwap(final SharedState.Mod mod) {
		assertDoesNotThrow(mod::statics);
	}

	static List<SharedState.Mod> installed() {
		return SharedState.MODS.stream().filter(SharedState.Mod::isInstalled).toList();
	}
}
