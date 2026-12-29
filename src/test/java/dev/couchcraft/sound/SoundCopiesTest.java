package dev.couchcraft.sound;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

class SoundCopiesTest {
	private static final ResourceKey<Level> OVERWORLD = dimension("overworld");
	private static final ResourceKey<Level> NETHER = dimension("the_nether");
	private static final SoundKey ANVIL = anvilAt(10.0, 64.0, 10.0, OVERWORLD);

	private final SoundCopies copies = new SoundCopies();

	private static ResourceKey<Level> dimension(final String name) {
		return ResourceKey.create(Registries.DIMENSION, Identifier.withDefaultNamespace(name));
	}

	private static SoundKey anvilAt(final double x, final double y, final double z, final ResourceKey<Level> dimension) {
		SoundInstance instance = new SimpleSoundInstance(
			Identifier.withDefaultNamespace("block.anvil.land"), SoundSource.BLOCKS, 1.0F, 1.0F, RandomSource.create(0L),
			false, 0, SoundInstance.Attenuation.LINEAR, x, y, z, false
		);
		return SoundKey.of(instance, dimension);
	}

	@Test
	void oneSoundInFourWorldsPlaysOnce() {
		assertFalse(this.copies.isCopy(ANVIL, 0, 0L));
		assertTrue(this.copies.isCopy(ANVIL, 1, 10L));
		assertTrue(this.copies.isCopy(ANVIL, 2, 50L));
		assertTrue(this.copies.isCopy(ANVIL, 3, 100L));
	}

	@Test
	void aSoundRepeatedInOneWorldPlaysTwice() {
		assertFalse(this.copies.isCopy(ANVIL, 0, 0L));
		assertFalse(this.copies.isCopy(ANVIL, 0, 80L));
	}

	@Test
	void aSoundRepeatedInTwoWorldsPlaysTwice() {
		assertFalse(this.copies.isCopy(ANVIL, 0, 0L));
		assertTrue(this.copies.isCopy(ANVIL, 1, 5L));
		assertFalse(this.copies.isCopy(ANVIL, 0, 80L));
		assertTrue(this.copies.isCopy(ANVIL, 1, 85L));
	}

	@Test
	void aLateSoundIsNotACopy() {
		assertFalse(this.copies.isCopy(ANVIL, 0, 0L));
		assertFalse(this.copies.isCopy(ANVIL, 1, 120L));
	}

	@Test
	void theSamePlaceInAnotherDimensionIsAnotherSound() {
		assertFalse(this.copies.isCopy(ANVIL, 0, 0L));
		assertFalse(this.copies.isCopy(anvilAt(10.0, 64.0, 10.0, NETHER), 1, 0L));
	}

	/** These two positions used to have the same key, so the second sound was lost. */
	@Test
	void soundsInDifferentPlacesAreNeverCopies() {
		assertFalse(this.copies.isCopy(anvilAt(0.0, 65.5, 0.5, OVERWORLD), 0, 0L));
		assertFalse(this.copies.isCopy(anvilAt(0.0, 64.5, 31.5, OVERWORLD), 1, 0L));
	}
}
