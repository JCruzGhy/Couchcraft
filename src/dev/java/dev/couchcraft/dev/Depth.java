package dev.couchcraft.dev;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.renderer.GameRenderer;
import org.jspecify.annotations.Nullable;

/**
 * How far everything is for each player, as Minecraft knows it when other mods draw in the world. Goes with the captures, and the four bytes
 * of a pixel are those of its number: two pictures of one place can be compared exactly, but they are nothing to look at.
 */
public final class Depth {
	private static final Set<Integer> TAKEN = new HashSet<>();
	private static @Nullable String name;

	private Depth() {
	}

	static void request(final String part) {
		TAKEN.clear();
		name = part;
	}

	/** Once this player's world is drawn, and before the hand clears it. */
	public static void look(final GameRenderer renderer) {
		if (name == null) {
			return;
		}

		for (PlayerContext player : Couch.contexts()) {
			if (player.gameRenderer == renderer && TAKEN.add(player.slot)) {
				take(renderer.mainRenderTarget(), "depth-" + name + "-" + Players.tag(player.slot));
			}
		}

		if (TAKEN.size() == Couch.contexts().size()) {
			name = null;
		}
	}

	private static void take(final RenderTarget target, final String file) {
		GpuTexture depth = target.getDepthTexture();
		int width = target.width;
		int height = target.height;
		GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> "Depth", GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_MAP_READ, 4L * width * height);
		RenderSystem.getDevice().createCommandEncoder().copyTextureToBuffer(depth, buffer, 0L, 0);
		RenderSystem.queueFencedTask(() -> {
			NativeImage picture = new NativeImage(width, height, false);
			try (GpuBufferSlice.MappedView read = buffer.map(true, false)) {
				for (int i = 0; i < width * height; i++) {
					picture.setPixelABGR(i % width, i / width, read.data().getInt(4 * i));
				}
			}

			buffer.close();
			Capture.save(picture, file);
		});
	}
}
