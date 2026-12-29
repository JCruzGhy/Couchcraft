package dev.couchcraft.dev;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.ScreenLayout;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Screenshot;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * How much each player's picture changes from one frame to the next while nothing moves: one {@code NOISE} line in the log for each. Only
 * looks at part of the lower half, to the left, where neither the hand nor the hotbar are.
 */
public final class Noise {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int FRAMES = 24;
	private static final double LEFT = 0.1;
	private static final double RIGHT = 0.6;
	private static final double TOP = 0.55;
	private static final double BOTTOM = 0.8;

	private static final Map<Integer, View> VIEWS = new TreeMap<>();
	private static @Nullable String name;
	private static int asked;

	private Noise() {
	}

	/** One player's, over the frames looked at so far. */
	private static final class View {
		private @Nullable NativeImage last;
		private int frames;
		private double change;
		private double brightness;
	}

	static void begin(final String part) {
		VIEWS.clear();
		asked = 0;
		name = part;
	}

	/** Whether every frame has been looked at: the pictures arrive some frames later. */
	static boolean isDone() {
		return name == null;
	}

	/** Called once this frame's picture is complete. */
	public static void look() {
		if (name == null || asked == FRAMES) {
			return;
		}

		asked++;
		for (PlayerContext player : Couch.contexts()) {
			if (!ScreenLayout.isHidden(player)) {
				View view = VIEWS.computeIfAbsent(player.slot, slot -> new View());
				Screenshot.takeScreenshot(player.gameRenderer.mainRenderTarget(), image -> compare(view, image));
			}
		}
	}

	private static void compare(final View view, final NativeImage image) {
		long change = 0L;
		long brightness = 0L;
		long values = 0L;
		for (int y = (int)(image.getHeight() * TOP); y < image.getHeight() * BOTTOM; y++) {
			for (int x = (int)(image.getWidth() * LEFT); x < image.getWidth() * RIGHT; x++) {
				int now = image.getPixel(x, y);
				int before = view.last == null ? now : view.last.getPixel(x, y);
				for (int shift = 0; shift < 24; shift += 8) {
					change += Math.abs((now >> shift & 0xFF) - (before >> shift & 0xFF));
					brightness += now >> shift & 0xFF;
					values++;
				}
			}
		}

		if (view.last != null) {
			view.last.close();
		}

		view.last = image;
		view.frames++;
		view.change += (double)change / values;
		view.brightness += (double)brightness / values;
		if (VIEWS.values().stream().allMatch(each -> each.frames == FRAMES)) {
			finish();
		}
	}

	private static void finish() {
		VIEWS.forEach((slot, view) -> {
			view.last.close();
			LOGGER.info(
				"[Couchcraft/dev] NOISE {} {} change={} brightness={}",
				name,
				Players.tag(slot),
				String.format(Locale.ROOT, "%.3f", view.change / (FRAMES - 1)),
				String.format(Locale.ROOT, "%.1f", view.brightness / FRAMES)
			);
		});
		VIEWS.clear();
		name = null;
	}
}
