package dev.couchcraft.input;

import dev.couchcraft.compat.Compat;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.util.Optional;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;

/** Mods say on screen which key to press. Whoever plays with a controller is told the button instead. */
public final class ButtonNames {
	private ButtonNames() {
	}

	/** Empty for whoever is on the keyboard, and in menus, where buttons do other things. */
	public static Optional<Component> of(final KeyMapping key) {
		Minecraft minecraft = Minecraft.getInstance();
		PlayerContext player = Couch.current();
		if (!minecraft.isSameThread() || player == null || player.pad == null || minecraft.player == null || minecraft.gui.screen() != null) {
			return Optional.empty();
		}

		for (PadAction action : WorldControls.KEYS.keySet()) {
			if (Compat.keyInsteadOf(action, minecraft.player).filter(instead -> instead == key).isPresent()) {
				return Optional.of(symbol(player, action));
			}
		}

		Optional<PadAction> action = actionOf(minecraft.options, key);
		if (action.isPresent()) {
			return action.map(found -> symbol(player, found));
		}

		// "BACK › Quests"
		return ModKeys.isForTheMenu(key)
			? Optional.of(Component.empty().append(symbol(player, PadAction.PLAYER_LIST)).append(" › ").append(ModKeys.nameOf(key)))
			: Optional.empty();
	}

	/** The one that presses it: that of the same key of Minecraft's, for those of mods. */
	static Optional<PadAction> actionOf(final Options options, final KeyMapping key) {
		if (isSame(key, options.keyShift)) {
			return Optional.of(PadAction.SNEAK);
		}

		if (isSame(key, options.keyChat)) {
			return Optional.of(PadAction.CHAT);
		}

		return WorldControls.KEYS.entrySet().stream().filter(entry -> isSame(key, entry.getValue().apply(options))).findFirst().map(entry -> entry.getKey());
	}

	private static boolean isSame(final KeyMapping key, final KeyMapping minecrafts) {
		return key == minecrafts || !key.isUnbound() && key.same(minecrafts);
	}

	private static Component symbol(final PlayerContext player, final PadAction action) {
		ControlSettings controls = player.controls();
		return Component.literal(controls.button(action).symbol(player.pad.brand()));
	}
}
