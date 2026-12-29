package dev.couchcraft.render;

import dev.couchcraft.input.PadBrand;
import dev.couchcraft.input.PadButton;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;

/**
 * A controller drawn out of simple shapes, one GUI pixel at a time. It isn't an image because without Fabric API the game doesn't load
 * the textures of a mod.
 */
public final class ControllerPicture {
	public static final int WIDTH = 112;
	public static final int HEIGHT = 80;
	private static final int BODY = 0xFF3A3A42;
	private static final int EDGE = 0xFFD6D6DE;
	private static final int PART = 0xFF1A1A20;
	private static final int RING = 0xFF9696A0;
	/** On the left half. What is the same on both sides is drawn twice. */
	private static final ScreenPosition UPPER = new ScreenPosition(27, 30);
	private static final ScreenPosition LOWER = new ScreenPosition(42, 49);
	private static final int BUTTON_GAP = 8;
	private static final Map<PadBrand, ControllerPicture> PICTURES = new EnumMap<>(PadBrand.class);

	private final int[][] pixels = new int[HEIGHT][WIDTH];
	private final List<Block> blocks = new ArrayList<>();
	private final ScreenPosition dpad;
	private final ScreenPosition leftStick;
	private final ScreenPosition rightStick = mirrored(LOWER);
	private final ScreenPosition buttons = mirrored(UPPER);

	/** A rectangle of a single color. */
	private record Block(int left, int top, int right, int bottom, int color) {
	}

	private interface Shape {
		boolean has(int x, int y);
	}

	/** PlayStation's has the left stick and the D-pad the other way round. */
	private ControllerPicture(final PadBrand brand) {
		this.dpad = brand == PadBrand.PLAYSTATION ? UPPER : LOWER;
		this.leftStick = brand == PadBrand.PLAYSTATION ? LOWER : UPPER;
		this.paint();
		this.collectBlocks();
	}

	public static ControllerPicture of(final PadBrand brand) {
		return PICTURES.computeIfAbsent(brand, ControllerPicture::new);
	}

	/** Where that button is in the picture. Pressing a stick is on its edge, so it can be told from moving it. */
	public ScreenPosition spot(final PadButton button) {
		return switch (button) {
			case A -> moved(this.buttons, 0, BUTTON_GAP);
			case B -> moved(this.buttons, BUTTON_GAP, 0);
			case X -> moved(this.buttons, -BUTTON_GAP, 0);
			case Y -> moved(this.buttons, 0, -BUTTON_GAP);
			case DPAD_UP -> moved(this.dpad, 0, -6);
			case DPAD_DOWN -> moved(this.dpad, 0, 6);
			case DPAD_LEFT -> moved(this.dpad, -6, 0);
			case DPAD_RIGHT -> moved(this.dpad, 6, 0);
			case LT -> new ScreenPosition(27, 5);
			case RT -> mirrored(new ScreenPosition(27, 5));
			case LB -> new ScreenPosition(22, 12);
			case RB -> mirrored(new ScreenPosition(22, 12));
			case L3 -> moved(this.leftStick, -4, 5);
			case R3 -> moved(this.rightStick, 4, 5);
			case BACK -> new ScreenPosition(46, 26);
			case START -> mirrored(new ScreenPosition(46, 26));
		};
	}

	public ScreenPosition leftStick() {
		return this.leftStick;
	}

	public ScreenPosition rightStick() {
		return this.rightStick;
	}

	public void draw(final GuiGraphicsExtractor graphics, final int x, final int y) {
		for (Block block : this.blocks) {
			graphics.fill(x + block.left, y + block.top, x + block.right, y + block.bottom, block.color);
		}
	}

	// ---------------------------------------------------------------- the drawing

	private void paint() {
		this.add(onBothSides(roundedBox(19, 1, 36, 12, 3)), PART, EDGE);
		this.add(onBothSides(roundedBox(15, 9, 42, 17, 3)), PART, EDGE);
		Shape middle = roundedBox(14, 14, WIDTH - 15, 58, 10);
		Shape grips = onBothSides(grip(22, 30, 16, 15, 66, 9));
		this.add((x, y) -> middle.has(x, y) || grips.has(x, y), BODY, EDGE);
		for (ScreenPosition stick : List.of(this.leftStick, this.rightStick)) {
			this.add(disc(stick, 8), PART, RING);
			this.add(disc(stick, 5), BODY, RING);
		}

		this.add(cross(this.dpad), PART, RING);
		for (PadButton button : List.of(PadButton.A, PadButton.B, PadButton.X, PadButton.Y)) {
			this.add(disc(this.spot(button), 4), PART, RING);
		}

		this.add(onBothSides(roundedBox(44, 25, 49, 28, 1)), PART, RING);
	}

	private void add(final Shape shape, final int fill, final int edge) {
		for (int y = 0; y < HEIGHT; y++) {
			for (int x = 0; x < WIDTH; x++) {
				if (shape.has(x, y)) {
					boolean inside = shape.has(x - 1, y) && shape.has(x + 1, y) && shape.has(x, y - 1) && shape.has(x, y + 1);
					this.pixels[y][x] = inside ? fill : edge;
				}
			}
		}
	}

	/** Joins pixels of the same color, first along each row and then with the same stretch of the rows below. */
	private void collectBlocks() {
		boolean[][] done = new boolean[HEIGHT][WIDTH];
		for (int y = 0; y < HEIGHT; y++) {
			for (int x = 0; x < WIDTH; x++) {
				int color = this.pixels[y][x];
				if (color != 0 && !done[y][x]) {
					int right = x + 1;
					while (right < WIDTH && this.pixels[y][right] == color && !done[y][right]) {
						right++;
					}

					int bottom = y + 1;
					while (bottom < HEIGHT && this.isAll(color, x, right, bottom)) {
						bottom++;
					}

					for (int row = y; row < bottom; row++) {
						Arrays.fill(done[row], x, right, true);
					}

					this.blocks.add(new Block(x, y, right, bottom, color));
				}
			}
		}
	}

	private boolean isAll(final int color, final int left, final int right, final int y) {
		for (int x = left; x < right; x++) {
			if (this.pixels[y][x] != color) {
				return false;
			}
		}

		return true;
	}

	// ---------------------------------------------------------------- shapes

	private static ScreenPosition moved(final ScreenPosition from, final int x, final int y) {
		return new ScreenPosition(from.x() + x, from.y() + y);
	}

	private static ScreenPosition mirrored(final ScreenPosition position) {
		return new ScreenPosition(WIDTH - 1 - position.x(), position.y());
	}

	private static Shape onBothSides(final Shape shape) {
		return (x, y) -> shape.has(x, y) || shape.has(WIDTH - 1 - x, y);
	}

	private static boolean isNear(final double x, final double y, final double radius) {
		return Math.hypot(x, y) <= radius + 0.3;
	}

	private static Shape disc(final ScreenPosition middle, final int radius) {
		return (x, y) -> isNear(x - middle.x(), y - middle.y(), radius);
	}

	private static Shape cross(final ScreenPosition middle) {
		return (x, y) -> {
			int dx = Math.abs(x - middle.x());
			int dy = Math.abs(y - middle.y());
			return Math.min(dx, dy) <= 2 && Math.max(dx, dy) <= 8;
		};
	}

	private static Shape roundedBox(final int left, final int top, final int right, final int bottom, final int radius) {
		return (x, y) -> isNear(x - Math.clamp(x, left + radius, right - radius), y - Math.clamp(y, top + radius, bottom - radius), radius);
	}

	/** From one end to the other, getting narrower. */
	private static Shape grip(final int fromX, final int fromY, final int fromRadius, final int toX, final int toY, final int toRadius) {
		double dx = toX - fromX;
		double dy = toY - fromY;
		return (x, y) -> {
			double along = Math.clamp(((x - fromX) * dx + (y - fromY) * dy) / (dx * dx + dy * dy), 0.0, 1.0);
			return isNear(x - fromX - along * dx, y - fromY - along * dy, fromRadius + (toRadius - fromRadius) * along);
		};
	}
}
