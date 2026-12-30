package dev.couchcraft.gui;

import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.config.SharedWorld;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** Whether a world always asks who is going to play. The same button where it is created, where it is edited, and in the settings while it is open. */
public final class SharedWorldButton {
	private SharedWorldButton() {
	}

	public static CycleButton<Boolean> create(final boolean shared, final int width, final CycleButton.OnValueChange<Boolean> onChange) {
		return CycleButton.onOffBuilder(shared)
			.withTooltip(value -> Tooltip.create(Component.translatable("couchcraft.worlds.shared_hint")))
			.create(0, 0, width, 20, Component.translatable("couchcraft.worlds.shared"), onChange);
	}

	/** Saved straight away, and not with the settings: it belongs to the world. */
	public static CycleButton<Boolean> of(final Minecraft minecraft, final Path world, final int width) {
		return create(SharedWorld.isMarked(world), width, (button, shared) -> {
			if (!SharedWorld.mark(world, shared)) {
				button.setValue(!shared);
				CouchToast.show(minecraft, CouchConfig.saveFailure());
			}
		});
	}
}
