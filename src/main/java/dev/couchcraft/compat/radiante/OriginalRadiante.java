package dev.couchcraft.compat.radiante;

import dev.couchcraft.compat.ContextCompat;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.gui.CouchToast;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** The Radiante that is not ours. It works with guests as badly as {@link RadianteCompat} says, so whoever lets one in is told why. */
final class OriginalRadiante implements ContextCompat {
	@Override
	public void create(final PlayerContext context) {
		CouchToast.show(Minecraft.getInstance(), Component.translatable("couchcraft.radiante.original"));
	}

	@Override
	public void save(final PlayerContext context) {
	}

	@Override
	public void load(final PlayerContext context) {
	}

	@Override
	public void destroy(final PlayerContext context) {
	}
}
