package dev.couchcraft.compat.xaerominimap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.couchcraft.compat.PlayerArrow;
import dev.couchcraft.compat.xaerolib.mixin.XaeroBufferProviderInvoker;
import dev.couchcraft.compat.xaerominimap.mixin.CustomRenderTypesAccessor;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;

/** The other players on the minimap: an arrow, instead of the white dot of any player. */
public final class OthersOnTheMinimap {
	/** What the mod turns the map by, in degrees, when north is up. */
	private static final double NORTH_UP = 90.0;
	private static double angle = NORTH_UP;

	private OthersOnTheMinimap() {
	}

	/** @param degrees what the map that is being drawn is turned by */
	public static void turnedBy(final double degrees) {
		angle = degrees;
	}

	/** @return whether it is one of them, and has been drawn */
	public static boolean draw(final Entity entity, final PoseStack pose, final XaeroBufferProviderInvoker buffers) {
		PlayerContext other = Couch.contexts().stream().filter(player -> player != Couch.current() && isThem(player, entity)).findFirst().orElse(null);
		if (other == null) {
			return false;
		}

		VertexConsumer buffer = buffers.couchcraft$getBuffer(CustomRenderTypesAccessor.couchcraft$plain());
		Matrix4f matrix = new Matrix4f(pose.last().pose()).rotateZ((float)Math.toRadians(entity.getYRot() + 180.0 + angle - NORTH_UP));
		PlayerArrow.draw(other, (left, top, right, bottom, color) -> {
			buffer.addVertex(matrix, left, bottom, 0.0F).setColor(color);
			buffer.addVertex(matrix, right, bottom, 0.0F).setColor(color);
			buffer.addVertex(matrix, right, top, 0.0F).setColor(color);
			buffer.addVertex(matrix, left, top, 0.0F).setColor(color);
		});
		return true;
	}

	/** In the world of who is looking, the others are other objects. */
	private static boolean isThem(final PlayerContext player, final Entity entity) {
		LocalPlayer theirs = player.player();
		return theirs != null && theirs.getUUID().equals(entity.getUUID());
	}
}
