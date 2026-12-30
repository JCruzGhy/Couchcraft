package dev.couchcraft.dev;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.render.Compositor;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** Pictures of the whole window in {@code couchcraft-dev/}, each with a line in the log about every player at that moment. */
public final class Capture {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final AtomicInteger WRITING = new AtomicInteger();
	private static @Nullable String pending;

	private Capture() {
	}

	/** Takes it at the end of this frame. */
	static void request(final String name) {
		pending = name;
	}

	/** Whether every picture is in its file. */
	static boolean isIdle() {
		return pending == null && WRITING.get() == 0;
	}

	/** Called once this frame's picture is complete. */
	public static void takePending(final Minecraft minecraft) {
		if (pending == null) {
			return;
		}

		String name = pending;
		pending = null;
		RenderTarget target = Couch.isSplit() ? Compositor.target() : minecraft.gameRenderer.mainRenderTarget();
		if (target == null) {
			Checks.fail("capture", "nothing to capture for " + name, null);
			return;
		}

		logState(minecraft, name);
		WRITING.incrementAndGet();
		Screenshot.takeScreenshot(target, image -> Util.ioPool().execute(() -> write(image, file(name))));
	}

	/** Another picture that goes with them. It is closed once written. */
	static void save(final NativeImage image, final String name) {
		WRITING.incrementAndGet();
		Util.ioPool().execute(() -> write(image, file(name)));
	}

	private static Path file(final String name) {
		return Minecraft.getInstance().gameDirectory.toPath().resolve("couchcraft-dev").resolve(name + ".png");
	}

	private static void write(final NativeImage image, final Path file) {
		try (image) {
			Files.createDirectories(file.getParent());
			image.writeToFile(file);
			LOGGER.info("[Couchcraft/dev] Captured {}", file);
		} catch (IOException e) {
			Checks.fail("capture", "could not write " + file, e);
		} finally {
			WRITING.decrementAndGet();
		}
	}

	private static void logState(final Minecraft minecraft, final String name) {
		LOGGER.info(
			"[Couchcraft/dev] State at {}: {} players, paused={}, fps={}", name, Couch.contexts().size(), minecraft.isPaused(), minecraft.getFps()
		);
		for (PlayerContext context : Couch.contexts()) {
			LocalPlayer player = context.player();
			LOGGER.info(
				"[Couchcraft/dev]   P{} {} viewport={} frame={} target={}x{} player={} screen={}",
				context.slot + 1,
				context.name(),
				context.viewport(),
				context.frame(),
				context.gameRenderer.mainRenderTarget().width,
				context.gameRenderer.mainRenderTarget().height,
				player == null ? "none" : player.level().dimension().identifier() + " " + player.blockPosition().toShortString(),
				context.gui.screen() == null ? "none" : context.gui.screen().getClass().getSimpleName()
			);
		}
	}
}
