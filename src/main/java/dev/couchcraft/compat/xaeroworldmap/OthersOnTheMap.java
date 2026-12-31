package dev.couchcraft.compat.xaeroworldmap;

import dev.couchcraft.compat.PlayerArrow;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

/** The other players on the map of the one who is looking at it, however far they are: the mod only knows of those nearby. */
public final class OthersOnTheMap {
	private static final int NAME_TOP = 8;
	private static final int NAME_BACKGROUND = 0x90000000;
	private static final int WHITE = 0xFFFFFFFF;

	private OthersOnTheMap() {
	}

	/**
	 * @param dimension that of the map
	 * @param x of the middle of the screen, in the world
	 * @param z the same
	 * @param scale GUI pixels for each block
	 */
	public static void draw(final GuiGraphicsExtractor graphics, final @Nullable ResourceKey<Level> dimension, final double x, final double z, final double scale) {
		Minecraft minecraft = Minecraft.getInstance();
		float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
		for (PlayerContext other : Couch.contexts()) {
			LocalPlayer player = other.player();
			if (other != Couch.current() && player != null && player.level().dimension() == dimension) {
				float right = (float)(graphics.guiWidth() / 2.0 + (player.getPosition(partialTick).x() - x) * scale);
				float down = (float)(graphics.guiHeight() / 2.0 + (player.getPosition(partialTick).z() - z) * scale);
				drawOne(graphics, minecraft.font, other, right, down, player.getYRot());
			}
		}
	}

	private static void drawOne(final GuiGraphicsExtractor graphics, final Font font, final PlayerContext player, final float x, final float y, final float yaw) {
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		int half = font.width(player.name()) / 2;
		graphics.fill(-half - 2, NAME_TOP - 1, half + 2, NAME_TOP + font.lineHeight, NAME_BACKGROUND);
		graphics.text(font, player.name(), -half, NAME_TOP, WHITE, false);
		// North is up, and somebody with no yaw looks south.
		pose.rotate((yaw + 180.0F) * Mth.DEG_TO_RAD);
		// Only whole pixels can be filled, so they are drawn twice as large as they are.
		pose.scale(0.5F, 0.5F);
		PlayerArrow.draw(player, (left, top, right, bottom, color) ->
			graphics.fill(Math.round(2.0F * left), Math.round(2.0F * top), Math.round(2.0F * right), Math.round(2.0F * bottom), color));
		pose.popMatrix();
	}
}
