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
 * How much each player's picture changes from one frame to the next while nothing moves, and how many of ten thousand values jump: one
 * {@code NOISE} line in the log for each. The numbers are only of part of the lower half, to the left, where neither the hand nor the hotbar
 * are. A map of the whole picture goes with the captures: the brighter a place, the more it changes.
 */
public final class Noise {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int FRAMES = 24;
	/** Of 255. A change as large as this is seen as a spark. */
	private static final int SPARK = 8;
	/** The map has one pixel for each square of so many. */
	private static final int MAP_SCALE = 3;
	/** A place that changes by eight of 255 in every frame is white. */
	private static final int MAP_GAIN = 32;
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
		private double sparks;
		private int @Nullable [] map;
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
		long sparks = 0L;
		long brightness = 0L;
		long values = 0L;
		for (int y = (int)(image.getHeight() * TOP); y < image.getHeight() * BOTTOM; y++) {
			for (int x = (int)(image.getWidth() * LEFT); x < image.getWidth() * RIGHT; x++) {
				int now = image.getPixel(x, y);
				int before = view.last == null ? now : view.last.getPixel(x, y);
				for (int shift = 0; shift < 24; shift += 8) {
					int difference = Math.abs((now >> shift & 0xFF) - (before >> shift & 0xFF));
					change += difference;
					sparks += difference >= SPARK ? 1L : 0L;
					brightness += now >> shift & 0xFF;
					values++;
				}
			}
		}

		if (view.last != null) {
			addToMap(view, image);
			view.last.close();
		}

		view.last = image;
		view.frames++;
		view.change += (double)change / values;
		view.sparks += 10_000.0 * sparks / values;
		view.brightness += (double)brightness / values;
		if (VIEWS.values().stream().allMatch(each -> each.frames == FRAMES)) {
			finish();
		}
	}

	private static void addToMap(final View view, final NativeImage image) {
		int width = image.getWidth() / MAP_SCALE;
		int height = image.getHeight() / MAP_SCALE;
		if (view.map == null) {
			view.map = new int[width * height];
		}

		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int now = image.getPixel(x * MAP_SCALE, y * MAP_SCALE);
				int before = view.last.getPixel(x * MAP_SCALE, y * MAP_SCALE);
				for (int shift = 0; shift < 24; shift += 8) {
					view.map[y * width + x] += Math.abs((now >> shift & 0xFF) - (before >> shift & 0xFF));
				}
			}
		}
	}

	private static void drawMap(final View view, final String file) {
		int width = view.last.getWidth() / MAP_SCALE;
		NativeImage picture = new NativeImage(width, view.map.length / width, false);
		for (int i = 0; i < view.map.length; i++) {
			int grey = Math.min(255, view.map[i] * MAP_GAIN / (3 * (FRAMES - 1)));
			picture.setPixel(i % width, i / width, 0xFF000000 | grey << 16 | grey << 8 | grey);
		}

		Capture.save(picture, file);
	}

	private static void finish() {
		VIEWS.forEach((slot, view) -> {
			drawMap(view, "noise-" + name + "-" + Players.tag(slot));
			view.last.close();
			LOGGER.info(
				"[Couchcraft/dev] NOISE {} {} change={} brightness={} sparks={}",
				name,
				Players.tag(slot),
				String.format(Locale.ROOT, "%.3f", view.change / (FRAMES - 1)),
				String.format(Locale.ROOT, "%.1f", view.brightness / FRAMES),
				String.format(Locale.ROOT, "%.1f", view.sparks / (FRAMES - 1))
			);
		});
		VIEWS.clear();
		name = null;
	}
}
