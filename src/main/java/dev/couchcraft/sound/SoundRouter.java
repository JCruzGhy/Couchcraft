package dev.couchcraft.sound;

import com.mojang.blaze3d.audio.ListenerTransform;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One pair of speakers, up to four players.
 * <p>
 * Every guest has its own copy of the world, so the server sends each world the same sounds. {@link SoundCopies Copies} are
 * dropped here. Positional sounds are then expressed relative to the <em>nearest</em> player's head, with the OpenAL listener
 * parked at the origin, so every player hears what is close to them with correct distance and direction.
 */
public final class SoundRouter {
	public static final ListenerTransform ORIGIN_LISTENER = new ListenerTransform(Vec3.ZERO, new Vec3(0.0, 0.0, -1.0), new Vec3(0.0, 1.0, 0.0));
	private static final SoundCopies COPIES = new SoundCopies();
	private static final Map<SoundInstance, Origin> ORIGINS = new WeakHashMap<>();
	private static final List<Ear> EARS = new ArrayList<>();

	private SoundRouter() {
	}

	/** Which player's world a sound belongs to. Without a dimension, none: it's a menu's. */
	private record Origin(int player, @Nullable ResourceKey<Level> dimension, WeakReference<ClientLevel> world) {
		static Origin live() {
			PlayerContext player = Couch.current();
			ClientLevel level = Minecraft.getInstance().level;
			return new Origin(player == null ? 0 : player.slot, level == null ? null : level.dimension(), new WeakReference<>(level));
		}

		boolean isWorldGone() {
			return this.dimension != null
				&& Couch.contexts().stream().map(PlayerContext::player).noneMatch(player -> player != null && player.level() == this.world.get());
		}
	}

	/** Snapshot every player's head, once per frame, on the render thread. */
	public static void updateEars() {
		EARS.clear();
		for (PlayerContext context : Couch.contexts()) {
			Camera camera = context.gameRenderer.mainCamera();
			LocalPlayer player = context.player();
			if (camera.isInitialized() && player != null) {
				EARS.add(new Ear(player.level().dimension(), camera.position(), new Vec3(camera.forwardVector()), new Vec3(camera.upVector())));
			}
		}
	}

	/**
	 * Notes whose sound this is. Must happen when a player asks for it: the engine starts delayed and ticking sounds later,
	 * during P1's turn.
	 */
	public static void remember(final SoundInstance instance) {
		ORIGINS.computeIfAbsent(instance, key -> Origin.live());
	}

	private static Origin originOf(final SoundInstance instance) {
		remember(instance);
		return ORIGINS.get(instance);
	}

	/** False if this sound already started for another player: see {@link SoundCopies}. */
	public static boolean shouldPlay(final SoundInstance instance) {
		Origin origin = originOf(instance);
		return !origin.isWorldGone()
			&& (!Couch.isSplit() || !COPIES.isCopy(SoundKey.of(instance, origin.dimension), origin.player, Util.getMillis()));
	}

	/**
	 * Whether it belongs to a world with nobody in it, because a guest left or changed dimension. Vanilla stops every sound then, but the
	 * others go on hearing theirs. What follows something in that world would never end, like the water around a guest who left under it,
	 * and would keep the whole world in memory.
	 */
	public static boolean isLeftBehind(final SoundInstance instance) {
		return originOf(instance).isWorldGone();
	}

	/** World position to listener space of the nearest player. Relative sounds are already in listener space. */
	public static Vec3 toListenerSpace(final Vec3 world, final SoundInstance instance) {
		if (!Couch.isSplit() || instance.isRelative() || EARS.isEmpty()) {
			return world;
		}

		return Ear.nearest(EARS, world, originOf(instance).dimension).toListenerSpace(world);
	}
}
