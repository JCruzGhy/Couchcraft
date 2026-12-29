package dev.couchcraft.sound;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Whose world a sound belongs to, and in whose else it is. */
final class SoundOrigin {
	final int player;
	final @Nullable ResourceKey<Level> dimension;
	/** Null if it is everybody's: a menu's, or the music. */
	private final @Nullable WeakReference<ClientLevel> world;
	/** The same sound in the worlds of other players, silent while this one plays. */
	final List<SoundInstance> copies = new ArrayList<>();
	/** The one that plays, if this is a copy. Weak, or neither would ever be forgotten. */
	private WeakReference<SoundInstance> original = new WeakReference<>(null);

	private SoundOrigin(final int player, final @Nullable ClientLevel level, final boolean everybodys) {
		this.player = player;
		this.dimension = level == null ? null : level.dimension();
		this.world = level == null || everybodys ? null : new WeakReference<>(level);
	}

	/** Of a sound that whoever is live asks for. */
	static SoundOrigin live(final SoundInstance instance) {
		PlayerContext player = Couch.current();
		return new SoundOrigin(player == null ? 0 : player.slot, Minecraft.getInstance().level, instance.getSource() == SoundSource.MUSIC);
	}

	/** Whether nobody is in that world any more, because they left or changed dimension. */
	boolean isWorldGone() {
		return this.world != null
			&& Couch.contexts().stream().map(PlayerContext::player).noneMatch(player -> player != null && player.level() == this.world.get());
	}

	@Nullable SoundInstance original() {
		return this.original.get();
	}

	void playInstead(final @Nullable SoundInstance original) {
		this.original = new WeakReference<>(original);
	}
}
