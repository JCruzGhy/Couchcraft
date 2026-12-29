package dev.couchcraft.sound;

import java.util.Comparator;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** One player's head: where it is and which way it faces. */
record Ear(ResourceKey<Level> dimension, Vec3 position, Vec3 forward, Vec3 up) {
	/** The ear closest to {@code sound} in its dimension: the same coordinates in another one are somewhere else. */
	static Ear nearest(final List<Ear> ears, final Vec3 sound, final @Nullable ResourceKey<Level> dimension) {
		List<Ear> sameDimension = ears.stream().filter(ear -> ear.dimension.equals(dimension)).toList();
		// Nobody is there for a moment while a player changes dimension.
		List<Ear> candidates = sameDimension.isEmpty() ? ears : sameDimension;
		return candidates.stream().min(Comparator.comparingDouble(ear -> ear.position.distanceToSqr(sound))).orElseThrow();
	}

	/** {@code world} as this ear hears it: right, up and backwards from the head. */
	Vec3 toListenerSpace(final Vec3 world) {
		Vec3 delta = world.subtract(this.position);
		return new Vec3(delta.dot(this.forward.cross(this.up)), delta.dot(this.up), -delta.dot(this.forward));
	}
}
