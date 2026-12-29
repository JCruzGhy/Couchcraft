package dev.couchcraft.dev;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Guests;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.dev.mixin.MenuControlsInvoker;
import dev.couchcraft.input.MenuControls;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLKeycode;

/** The players of a script, by slot: 0 is P1. */
final class Players {
	private Players() {
	}

	static PlayerContext get(final int slot) {
		return Couch.contexts()
			.stream()
			.filter(player -> player.slot == slot)
			.findFirst()
			.orElseThrow(() -> new IllegalStateException("No player in slot " + slot));
	}

	/** Runs {@code action} with that player live. */
	static void as(final int slot, final Consumer<Minecraft> action) {
		try (Couch.Scope ignored = Couch.enter(get(slot))) {
			action.accept(Minecraft.getInstance());
		}
	}

	static boolean is(final int slot, final Predicate<Minecraft> condition) {
		try (Couch.Scope ignored = Couch.enter(get(slot))) {
			return condition.test(Minecraft.getInstance());
		}
	}

	/** Their name in the game, which commands need. */
	static String name(final int slot) {
		LocalPlayer player = get(slot).player();
		return player == null ? get(slot).name() : player.getGameProfile().name();
	}

	/** Adds a guest with a free profile, or a new one. One for each step: the profile is taken once they join. */
	static void addGuest() {
		Profile free = Profiles.get().suggestFor(null);
		if (free == null) {
			free = Profiles.get().create(Profiles.get().suggestName());
			if (free == null) {
				throw new IllegalStateException("Could not save the test profile");
			}
		}

		Guests.requestAdd(free);
	}

	/** Whether there are that many, all of them in the world with no screen open. */
	static boolean areIn(final int count) {
		return Couch.contexts().size() == count && Couch.contexts().stream().allMatch(player -> player.player() != null && player.gui.screen() == null);
	}

	static void forEach(final Consumer<Integer> action) {
		Couch.contexts().stream().map(player -> player.slot).toList().forEach(action);
	}

	/** As in the game: "P1". */
	static String tag(final int slot) {
		return "P" + (slot + 1);
	}

	/** Opens it for them, or closes the one they have. */
	static void openScreen(final int slot, final @Nullable Screen screen) {
		as(slot, minecraft -> minecraft.gui.setScreen(screen));
	}

	/** Clicks the first button on their screen with that text. */
	static void click(final int slot, final Component text) {
		as(slot, minecraft -> buttons(minecraft.gui.screen())
			.filter(button -> button.active && button.getMessage().getString().equals(text.getString()))
			.findFirst()
			.orElseThrow(() -> new IllegalStateException("No button says " + text.getString()))
			.onPress(new KeyEvent(InputConstants.KEY_RETURN, SDLKeycode.SDLK_RETURN, 0, false)));
	}

	/** What the button under their controller's cursor says. */
	static String textUnderCursor(final int slot) {
		String[] text = {"nothing"};
		as(slot, minecraft -> buttons(minecraft.gui.screen())
			.filter(button -> isUnderCursor(slot, button))
			.findFirst()
			.ifPresent(button -> text[0] = button.getMessage().getString()));
		return text[0];
	}

	/** Only with that player live. */
	static boolean isUnderCursor(final int slot, final AbstractWidget widget) {
		Window window = Minecraft.getInstance().getWindow();
		MenuControls menu = get(slot).controller.menu();
		return widget.getRectangle().containsPoint((int)menu.cursorGuiX(window), (int)menu.cursorGuiY(window));
	}

	/** To a place in GUI pixels, as if the stick had taken it there. */
	static void moveCursor(final int slot, final int x, final int y) {
		as(slot, minecraft -> ((MenuControlsInvoker)(Object)get(slot).controller.menu()).couchcraft$moveToMiddle(minecraft, new ScreenRectangle(x, y, 1, 1)));
	}

	/** Puts their cursor on the first widget of that kind. */
	static <T extends AbstractWidget> void pointAt(final int slot, final Class<T> kind, final Predicate<T> which) {
		as(slot, minecraft -> {
			T widget = widgets(minecraft.gui.screen(), kind).filter(AbstractWidget::isActive).filter(which).findFirst()
				.orElseThrow(() -> new IllegalStateException("No such " + kind.getSimpleName()));
			moveCursor(slot, widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2);
		});
	}

	static Stream<SlotWidget> slots(final GuiEventListener widget) {
		return widgets(widget, SlotWidget.class);
	}

	private static Stream<AbstractButton> buttons(final GuiEventListener widget) {
		return widgets(widget, AbstractButton.class);
	}

	private static <T extends AbstractWidget> Stream<T> widgets(final GuiEventListener widget, final Class<T> kind) {
		if (kind.isInstance(widget)) {
			return Stream.of(kind.cast(widget));
		}

		return widget instanceof ContainerEventHandler container ? container.children().stream().flatMap(child -> widgets(child, kind)) : Stream.empty();
	}

	/** As P1 does from the menu. */
	static void changeOptions(final Consumer<Options> change) {
		as(0, minecraft -> change.accept(minecraft.options));
	}

	static void checkCount(final String name, final int expected) {
		Checks.check(name, Couch.contexts().size() == expected, Couch.contexts().size() + " players (expected " + expected + ")");
	}

	static void checkDimension(final int slot, final ResourceKey<Level> expected) {
		ResourceKey<Level> dimension = get(slot).player().level().dimension();
		Checks.check("dimension-" + tag(slot) + "-" + expected.identifier().getPath(), dimension == expected, tag(slot) + " in " + dimension.identifier());
	}
}
