package dev.couchcraft.gui;

import dev.couchcraft.context.Guests;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.profile.Profile;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Someone who is already playing brings in another: who they are, and then which of the free controllers they get. */
public final class AddPlayer {
	private AddPlayer() {
	}

	/** @param back where to go afterwards, or null for the game */
	public static void start(final Minecraft minecraft, final @Nullable Screen back) {
		Component problem = Guests.addProblem(minecraft);
		if (problem != null) {
			CouchToast.show(minecraft, problem);
			return;
		}

		minecraft.gui.setScreen(new ProfileSelectScreen(
			back, null, null, profile -> chooseController(minecraft, back, profile), () -> minecraft.gui.setScreen(back)
		));
	}

	private static void chooseController(final Minecraft minecraft, final @Nullable Screen back, final Profile profile) {
		List<Gamepad> free = PadOwners.free();
		if (free.size() == 1) {
			join(minecraft, back, profile, free.getFirst());
		} else {
			minecraft.gui.setScreen(PadSelectScreen.joining(
				profile, pad -> join(minecraft, back, profile, pad), () -> minecraft.gui.setScreen(back)
			));
		}
	}

	private static void join(final Minecraft minecraft, final @Nullable Screen back, final Profile profile, final Gamepad pad) {
		minecraft.gui.setScreen(back);
		Guests.requestAdd(profile, pad);
	}
}
