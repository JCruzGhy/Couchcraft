package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.renderer.LevelRenderer;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** Settings changed while the screen is split: every player must follow. */
final class GameplayOptions extends Steps {
	private static final Logger LOGGER = LogUtils.getLogger();

	private final Map<PlayerContext, Object> samplers = new IdentityHashMap<>();

	@Override
	void write() {
		this.at(500L, "improved transparency (Fabulous) on", () -> Players.changeOptions(options -> options.improvedTransparency().set(true)));
		// Its pipelines are compiled now, and what they draw is missing until they are ready.
		this.at(1_000L, "wait for a smooth frame rate", () -> Harness.holdUntilStable("improved transparency", 90_000L));
		this.capture(3_000L, "g16-improved-transparency");
		this.at(300L, "transparency, smooth lighting and clouds off, GUI scale 4", () -> Players.changeOptions(options -> {
			options.improvedTransparency().set(false);
			options.ambientOcclusion().set(false);
			options.guiScale().set(4);
			options.cloudStatus().set(CloudStatus.OFF);
		}));
		this.capture(4_000L, "g17-ao-off-gui4-no-clouds");
		this.at(300L, "all back, other texture filtering", () -> {
			this.rememberSamplers();
			Players.changeOptions(options -> {
				options.ambientOcclusion().set(true);
				options.guiScale().set(0);
				options.cloudStatus().set(CloudStatus.FANCY);
				// Anisotropic x8 unless a preset already has it (setting an option to its current value calls nothing).
				boolean anisotropic = options.textureFiltering().get() == TextureFilteringMethod.ANISOTROPIC;
				options.maxAnisotropyBit().set(anisotropic ? 2 : 3);
				options.textureFiltering().set(anisotropic ? TextureFilteringMethod.RGSS : TextureFilteringMethod.ANISOTROPIC);
			});
		});
		this.at(1_000L, "check every terrain sampler is new", this::checkSamplers);
		this.at(300L, "no filtering, render distance 6", () -> {
			this.rememberSamplers();
			Players.changeOptions(options -> {
				options.textureFiltering().set(TextureFilteringMethod.NONE);
				options.maxAnisotropyBit().set(2);
				options.renderDistance().set(6);
			});
		});
		this.capture(4_000L, "g18-render-distance-6");
		this.at(100L, "check every terrain sampler is new", this::checkSamplers);
		this.at(300L, "resource reload (F3+T)", () -> Couch.asPrimary(() -> Minecraft.getInstance().reloadResourcePacks()));
		this.at(1_000L, "wait for it", () -> Harness.holdUntil("resource reload", 120_000L, () -> Minecraft.getInstance().gui.overlay() == null));
		this.at(500L, "wait for a smooth frame rate", () -> Harness.holdUntilStable("after the reload", 90_000L));
		this.capture(1_500L, "g19-after-reload");
		this.at(300L, "fullscreen (F11)", () -> Players.changeOptions(GameplayOptions::toggleFullscreen));
		this.capture(4_000L, "g20-fullscreen");
		this.at(300L, "windowed again", () -> Players.changeOptions(GameplayOptions::toggleFullscreen));
		this.capture(4_000L, "g21-windowed");
	}

	/** What F11 does ({@code Minecraft#toggleFullscreen} is private): flip the option, whose callback switches the window. */
	private static void toggleFullscreen(final Options options) {
		options.fullscreen().set(!options.fullscreen().get());
	}

	/** Each player's {@link LevelRenderer} owns the terrain sampler (Sodium uses it too); a filtering change must replace all of them. */
	private void rememberSamplers() {
		this.samplers.clear();
		Couch.contexts().forEach(player -> this.samplers.put(player, sampler(player.levelRenderer)));
	}

	private void checkSamplers() {
		for (PlayerContext player : Couch.contexts()) {
			Object before = this.samplers.get(player);
			Object after = sampler(player.levelRenderer);
			check("terrain-sampler-" + Players.tag(player.slot), before != null && after != before, "sampler " + before + " -> " + after);
		}
	}

	private static @Nullable Object sampler(final LevelRenderer renderer) {
		try {
			Field field = LevelRenderer.class.getDeclaredField("chunkLayerSampler");
			field.setAccessible(true);
			return field.get(renderer);
		} catch (ReflectiveOperationException e) {
			LOGGER.warn("[Couchcraft/dev] No chunkLayerSampler field", e);
			return null;
		}
	}
}
