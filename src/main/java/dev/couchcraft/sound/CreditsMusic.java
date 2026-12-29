package dev.couchcraft.sound;

import dev.couchcraft.context.Couch;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import org.jspecify.annotations.Nullable;

/**
 * The game has one music player and each player asks it for the song of their screen or dimension. While someone reads the end
 * credits everyone asks for theirs, or the credits and the End would keep replacing each other's song.
 */
public final class CreditsMusic {
	private CreditsMusic() {
	}

	public static @Nullable Music insteadOf(final @Nullable Music music) {
		return isAnyoneReadingBesides(null) ? Musics.CREDITS : music;
	}

	/** Whether other credits stay open when {@code closing} does. */
	public static boolean isAnyoneReadingBesides(final @Nullable Screen closing) {
		return Couch.contexts().stream().map(context -> context.gui.screen()).anyMatch(screen -> screen instanceof WinScreen && screen != closing);
	}
}
