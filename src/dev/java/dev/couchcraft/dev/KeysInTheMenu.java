package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.gui.ModKeysScreen;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.mixin.access.KeyMappingAccessor;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLGamepad;

/** P2 presses keys of other mods from their menu, one by one. */
final class KeysInTheMenu extends Steps {
	private static final long FIND_TIMEOUT_MILLIS = 10_000L;

	private final VirtualPad pad;
	private final Supplier<List<KeyMapping>> keys;
	private boolean turning;
	private @Nullable Screen opened;

	/** @param keys asked for once P1 is in the world */
	KeysInTheMenu(final VirtualPad pad, final Supplier<List<KeyMapping>> keys) {
		this.pad = pad;
		this.keys = keys;
	}

	@Override
	void write() {
		this.keys.get().forEach(this::press);
	}

	private void press(final KeyMapping key) {
		String name = key.getCategory().label().getString() + ": " + Component.translatable(key.getName()).getString();
		this.tap(100L, this.pad, PadButton.BACK, "P2 presses BACK");
		this.at(50L, "P2 looks for '" + name + "'", () -> Harness.holdUntil(name, FIND_TIMEOUT_MILLIS, () -> this.isInSight(key)));
		this.at(100L, "a picture of the first one of each", () -> {
			if (rows().map(ModKeysScreen.Row::key).filter(Objects::nonNull).findFirst().orElse(null) == key) {
				Capture.request("keys-" + key.getName().replaceAll("\\W+", "-"));
			}
		});
		this.goTo(this.pad, 1, "P2 goes to it", widgets -> widgets.stream().filter(widget -> widget instanceof ModKeysScreen.Row row && row.key() == key).findFirst());
		this.tap(50L, this.pad, PadButton.A, "P2 presses A on it");
		this.at(300L, "check only P2 pressed it", () -> {
			this.opened = Players.get(1).gui.screen();
			boolean onlyP2 = Players.get(0).gui.screen() == null && clicks(0, key) == 0;
			check("key-" + key.getName(), !(this.opened instanceof ModKeysScreen) && onlyP2, "P2 pressed '" + name + "' and got " + this.opened);
			if (this.opened != null) {
				Capture.request("key-" + key.getName().replaceAll("\\W+", "-"));
			}
		});
		this.at(100L, "close what it opened", () -> Players.openScreen(1, null));
	}

	/** What the last key opened, if it did. */
	@Nullable Screen opened() {
		return this.opened;
	}

	private static Stream<ModKeysScreen.Row> rows() {
		return Players.get(1).gui.screen() instanceof ModKeysScreen screen
			? screen.children().stream()
				.filter(ContainerEventHandler.class::isInstance)
				.flatMap(list -> ((ContainerEventHandler)list).children().stream())
				.map(ModKeysScreen.Row.class::cast)
			: Stream.empty();
	}

	/** Pressing RB now and then until its mod is chosen, and then going down with the stick. */
	private boolean isInSight(final KeyMapping key) {
		boolean open = Players.get(1).gui.screen() instanceof ModKeysScreen;
		boolean chosen = rows().anyMatch(row -> row.key() == key);
		boolean visible = Players.widgets(1).stream().anyMatch(widget -> widget instanceof ModKeysScreen.Row row && row.key() == key);
		this.turning = open && !chosen && !this.turning;
		this.pad.button(PadButton.RB, this.turning);
		this.pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY, chosen && !visible ? 1.0F : 0.0F);
		return visible;
	}

	/** How many times they have pressed it since the mod last looked. */
	static int clicks(final int slot, final KeyMapping key) {
		int[] clicks = new int[1];
		Players.as(slot, minecraft -> clicks[0] = ((KeyMappingAccessor)key).couchcraft$clickCount());
		return clicks[0];
	}
}
