package dev.couchcraft.sound;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** What makes two sounds the same one heard from two copies of the world. The position is in half blocks. */
record SoundKey(Identifier sound, SoundSource source, boolean relative, long x, long y, long z, @Nullable ResourceKey<Level> dimension) {
	static SoundKey of(final SoundInstance instance, final @Nullable ResourceKey<Level> dimension) {
		return new SoundKey(
			instance.getIdentifier(),
			instance.getSource(),
			instance.isRelative(),
			Math.round(instance.getX() * 2.0),
			Math.round(instance.getY() * 2.0),
			Math.round(instance.getZ() * 2.0),
			dimension
		);
	}
}
