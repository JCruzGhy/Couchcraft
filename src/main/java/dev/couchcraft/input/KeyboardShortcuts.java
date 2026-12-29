package dev.couchcraft.input;

import com.mojang.blaze3d.platform.InputConstants;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Guests;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.gui.CouchScreen;
import dev.couchcraft.gui.CouchToast;
import dev.couchcraft.gui.ProfileSelectScreen;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** What P1 can do from the keyboard, holding the left Ctrl and Shift. */
public final class KeyboardShortcuts {
	private static final Map<Integer, Consumer<Minecraft>> SHORTCUTS = Map.of(
		InputConstants.KEY_C, KeyboardShortcuts::toggleSettings,
		InputConstants.KEY_J, KeyboardShortcuts::addPlayer,
		InputConstants.KEY_K, KeyboardShortcuts::removeLastPlayer,
		InputConstants.KEY_L, KeyboardShortcuts::changeTwoPlayerLayout
	);
	/** So holding a shortcut down does it once. */
	private static final Set<Integer> HELD = new HashSet<>();

	private KeyboardShortcuts() {
	}

	public static void poll(final Minecraft minecraft) {
		boolean modifiers = minecraft.isWindowActive()
			&& InputConstants.isKeyDown(InputConstants.KEY_LCONTROL)
			&& InputConstants.isKeyDown(InputConstants.KEY_LSHIFT);
		SHORTCUTS.forEach((key, action) -> {
			if (!modifiers || !InputConstants.isKeyDown(key)) {
				HELD.remove(key);
			} else if (HELD.add(key)) {
				action.accept(minecraft);
			}
		});
	}

	/** Also from the title screen, and again to close it. */
	private static void toggleSettings(final Minecraft minecraft) {
		Screen open = minecraft.gui.screen();
		if (open instanceof CouchScreen settings) {
			settings.onClose();
		} else {
			minecraft.gui.setScreen(new CouchScreen(open));
		}
	}

	/** P1 picks the profile. The new player has no controller until one presses START. */
	private static void addPlayer(final Minecraft minecraft) {
		Component problem = Guests.seatProblem(minecraft);
		if (problem != null) {
			CouchToast.show(minecraft, problem);
			return;
		}

		Screen open = minecraft.gui.screen();
		minecraft.gui.setScreen(new ProfileSelectScreen(open, null, null, profile -> {
			minecraft.gui.setScreen(open);
			Guests.requestAdd(profile);
		}, () -> minecraft.gui.setScreen(open)));
	}

	private static void removeLastPlayer(final Minecraft minecraft) {
		PlayerContext last = Couch.contexts().getLast();
		if (!last.primary) {
			Guests.requestRemove(last);
		}
	}

	private static void changeTwoPlayerLayout(final Minecraft minecraft) {
		CouchConfig config = CouchConfig.get();
		config.twoPlayerLayout = config.twoPlayerLayout.other();
		if (!CouchConfig.save()) {
			CouchToast.show(minecraft, Component.translatable("couchcraft.settings.save_failed"));
		}

		ScreenLayout.markDirty();
	}
}
