package dev.couchcraft.dev;

import dev.couchcraft.dev.mixin.SoundEngineAccessor;
import dev.couchcraft.dev.mixin.SoundManagerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.MinecartSoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.resources.sounds.UnderLiquidAmbientSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;

/** The sounds that follow something for as long as it is there. */
final class PlayingSounds {
	private PlayingSounds() {
	}

	/** Without any volume, many wouldn't even start. The gameplay script puts it back when it ends. */
	static void turnOn() {
		Players.changeOptions(options -> options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.01));
	}

	static void turnOff() {
		Players.changeOptions(options -> options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.0));
	}

	/** One for each player who hears it on their own. */
	static long underWater() {
		return count(UnderLiquidAmbientSoundInstance.class);
	}

	static long minecarts() {
		return count(MinecartSoundInstance.class);
	}

	private static long count(final Class<? extends TickableSoundInstance> type) {
		SoundEngine engine = ((SoundManagerAccessor)Minecraft.getInstance().getSoundManager()).couchcraft$engine();
		return ((SoundEngineAccessor)engine).couchcraft$tickingSounds().stream().filter(type::isInstance).count();
	}
}
