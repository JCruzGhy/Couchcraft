package dev.couchcraft.sound;

import com.mojang.blaze3d.audio.ListenerTransform;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One pair of speakers, up to four players.
 * <p>
 * Every guest has its own copy of the world, so the server sends each world the same sounds. {@link SoundCopies Copies} stay silent, and
 * a sound goes on for as long as someone is in one of the worlds it is in. Positional sounds are expressed relative to the
 * <em>nearest</em> player's head, with the OpenAL listener parked at the origin, so every player hears what is close to them with correct
 * distance and direction.
 */
public final class SoundRouter {
	public static final ListenerTransform ORIGIN_LISTENER = new ListenerTransform(Vec3.ZERO, new Vec3(0.0, 0.0, -1.0), new Vec3(0.0, 1.0, 0.0));
	private static final SoundCopies COPIES = new SoundCopies();
	private static final Map<SoundInstance, SoundOrigin> ORIGINS = new WeakHashMap<>();
	private static final List<Ear> EARS = new ArrayList<>();

	private SoundRouter() {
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
		ORIGINS.computeIfAbsent(instance, SoundOrigin::live);
	}

	private static SoundOrigin originOf(final SoundInstance instance) {
		remember(instance);
		return ORIGINS.get(instance);
	}

	/** False if this sound already started for another player: see {@link SoundCopies}. */
	public static boolean shouldPlay(final SoundInstance instance) {
		SoundOrigin origin = originOf(instance);
		if (origin.isWorldGone()) {
			return false;
		}

		SoundInstance original = Couch.isSplit()
			? COPIES.originalOf(instance, SoundKey.of(instance, origin.dimension), origin.player, Util.getMillis())
			: null;
		if (original != null) {
			addCopy(original, instance);
		}

		return original == null;
	}

	private static void addCopy(final SoundInstance original, final SoundInstance copy) {
		originOf(original).copies.add(copy);
		originOf(copy).playInstead(original);
	}

	/** What plays instead of {@code instance}, if it is a copy. */
	public static @Nullable SoundInstance originalOf(final SoundInstance instance) {
		SoundOrigin origin = ORIGINS.get(instance);
		return origin == null ? null : origin.original();
	}

	/**
	 * Vanilla stops every sound when the player changes world, but here the others go on hearing theirs. So each one ends when nobody is
	 * left in the worlds it is in. Otherwise, what follows something in a world would never end, like the water around a guest who left
	 * under it, and would keep that whole world in memory.
	 */
	public static void endLeftBehind(final SoundEngine engine, final Set<SoundInstance> playing) {
		COPIES.forgetOld(Util.getMillis());
		for (SoundInstance instance : List.copyOf(playing)) {
			SoundOrigin origin = originOf(instance);
			origin.copies.removeIf(copy -> originOf(copy).isWorldGone());
			if (!origin.isWorldGone()) {
				continue;
			}

			if (origin.copies.isEmpty()) {
				engine.stop(instance);
			} else if (instance instanceof TickableSoundInstance) {
				// It follows something in the world that is gone. In the others, the same thing goes on.
				engine.stop(instance);
				handOver(engine, origin);
			}
		}
	}

	private static void handOver(final SoundEngine engine, final SoundOrigin origin) {
		SoundInstance heir = origin.copies.removeFirst();
		originOf(heir).playInstead(null);
		origin.copies.forEach(copy -> addCopy(heir, copy));
		origin.copies.clear();
		engine.play(heir);
	}

	/** World position to listener space of the nearest player. Relative sounds are already in listener space. */
	public static Vec3 toListenerSpace(final Vec3 world, final SoundInstance instance) {
		if (!Couch.isSplit() || instance.isRelative() || EARS.isEmpty()) {
			return world;
		}

		return Ear.nearest(EARS, world, originOf(instance).dimension).toListenerSpace(world);
	}
}
