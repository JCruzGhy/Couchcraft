package dev.couchcraft.sound;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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

	private static SoundInstance anvil(final double x, final double y, final double z) {
		return new SimpleSoundInstance(
			Identifier.withDefaultNamespace("block.anvil.land"), SoundSource.BLOCKS, 1.0F, 1.0F, RandomSource.create(0L),
			false, 0, SoundInstance.Attenuation.LINEAR, x, y, z, false
		);
	}

	private static SoundKey anvilAt(final double x, final double y, final double z, final ResourceKey<Level> dimension) {
		return SoundKey.of(anvil(x, y, z), dimension);
	}

	private boolean isCopy(final SoundKey key, final int player, final long now) {
		return this.copies.originalOf(anvil(10.0, 64.0, 10.0), key, player, now) != null;
	}

	@Test
	void everyCopyKnowsWhichOnePlays() {
		SoundInstance first = anvil(10.0, 64.0, 10.0);
		SoundInstance again = anvil(10.0, 64.0, 10.0);
		assertNull(this.copies.originalOf(first, ANVIL, 0, 0L));
		assertSame(first, this.copies.originalOf(anvil(10.0, 64.0, 10.0), ANVIL, 1, 5L));
		assertNull(this.copies.originalOf(again, ANVIL, 0, 50L));
		assertSame(again, this.copies.originalOf(anvil(10.0, 64.0, 10.0), ANVIL, 1, 55L));
	}

	@Test
	void noSoundIsKeptForLong() {
		this.copies.originalOf(anvil(10.0, 64.0, 10.0), ANVIL, 0, 0L);
		this.copies.forgetOld(119L);
		assertFalse(this.copies.isEmpty());
		this.copies.forgetOld(120L);
		assertTrue(this.copies.isEmpty());
	}

	@Test
	void oneSoundInFourWorldsPlaysOnce() {
		assertFalse(this.isCopy(ANVIL, 0, 0L));
		assertTrue(this.isCopy(ANVIL, 1, 10L));
		assertTrue(this.isCopy(ANVIL, 2, 50L));
		assertTrue(this.isCopy(ANVIL, 3, 100L));
	}

	@Test
	void aSoundRepeatedInOneWorldPlaysTwice() {
		assertFalse(this.isCopy(ANVIL, 0, 0L));
		assertFalse(this.isCopy(ANVIL, 0, 80L));
	}

	@Test
	void aSoundRepeatedInTwoWorldsPlaysTwice() {
		assertFalse(this.isCopy(ANVIL, 0, 0L));
		assertTrue(this.isCopy(ANVIL, 1, 5L));
		assertFalse(this.isCopy(ANVIL, 0, 80L));
		assertTrue(this.isCopy(ANVIL, 1, 85L));
	}

	@Test
	void aLateSoundIsNotACopy() {
		assertFalse(this.isCopy(ANVIL, 0, 0L));
		assertFalse(this.isCopy(ANVIL, 1, 120L));
	}

	@Test
	void theSamePlaceInAnotherDimensionIsAnotherSound() {
		assertFalse(this.isCopy(ANVIL, 0, 0L));
		assertFalse(this.isCopy(anvilAt(10.0, 64.0, 10.0, NETHER), 1, 0L));
	}

	/** These two positions used to have the same key, so the second sound was lost. */
	@Test
	void soundsInDifferentPlacesAreNeverCopies() {
		assertFalse(this.isCopy(anvilAt(0.0, 65.5, 0.5, OVERWORLD), 0, 0L));
		assertFalse(this.isCopy(anvilAt(0.0, 64.5, 31.5, OVERWORLD), 1, 0L));
	}
}
