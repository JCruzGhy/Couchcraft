package dev.couchcraft.dev;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.context.TwoPlayerLayout;
import dev.couchcraft.gui.FloatingKeyboard;
import dev.couchcraft.input.MenuControls;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.navigation.ScreenPosition;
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

	static Profile createProfile(final Profiles profiles) {
		Profile profile = profiles.create(profiles.suggestName());
		if (profile == null) {
			throw new IllegalStateException("Could not save the test profile");
		}

		return profile;
	}

	/** Everyone but the Minecraft account, which P1 plays with. */
	static List<Profile> guestProfiles(final Profiles profiles) {
		return profiles.all().stream().filter(profile -> !profile.isAccount()).toList();
	}

	/** As many as that for the guests. */
	static void ensureProfiles(final Profiles profiles, final int count) {
		for (int i = guestProfiles(profiles).size(); i < count; i++) {
			createProfile(profiles);
		}
	}

	static void addGuest() {
		List<Profile> free = Profiles.get().all().stream().filter(profile -> Profiles.playerUsing(profile) == null && !Arrivals.isComing(profile)).toList();
		addGuest(free.isEmpty() ? createProfile(Profiles.get()) : free.getFirst());
	}

	/** With a controller that nobody presses. */
	static void addGuest(final Profile profile) {
		Profiles.get().markKnowsController(profile);
		Arrivals.add(profile);
	}

	/** All of them in the same frame, each with a profile of their own. */
	static void addGuests(final int count) {
		ensureProfiles(Profiles.get(), count);
		guestProfiles(Profiles.get()).stream().limit(count).forEach(Players::addGuest);
	}

	/** So the picture of the controller doesn't come up in the scripts that aren't about it. */
	static void skipGuides() {
		Profiles.get().all().forEach(Profiles.get()::markKnowsController);
	}

	/** Into open air, where nothing is in the way. */
	static void lift(final int slot) {
		Harness.command("execute as " + name(slot) + " at @s run tp @s ~ 200 ~");
	}

	static int hotbarSlot(final int slot) {
		return get(slot).player().getInventory().getSelectedSlot();
	}

	static void checkNoScreen(final String name, final int slot) {
		Checks.check(name, get(slot).gui.screen() == null, tag(slot) + " screen = " + get(slot).gui.screen());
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

	static void layOut(final TwoPlayerLayout layout) {
		CouchConfig.get().twoPlayerLayout = layout;
		ScreenLayout.markDirty();
	}

	/** Opens it for them, or closes the one they have. */
	static void openScreen(final int slot, final @Nullable Screen screen) {
		as(slot, minecraft -> minecraft.gui.setScreen(screen));
	}

	/** Where the cursor of their controller is, in GUI pixels. */
	static ScreenPosition cursor(final int slot) {
		ScreenPosition[] position = new ScreenPosition[1];
		as(slot, minecraft -> {
			Window window = minecraft.getWindow();
			MenuControls menu = get(slot).controller.menu();
			position[0] = new ScreenPosition((int)menu.cursorGuiX(window), (int)menu.cursorGuiY(window));
		});
		return position[0];
	}

	static boolean isUnderCursor(final int slot, final AbstractWidget widget) {
		ScreenPosition cursor = cursor(slot);
		return widget.getRectangle().containsPoint(cursor.x(), cursor.y());
	}

	/** What it says in the text box they are writing in. */
	static String focusedText(final int slot) {
		ComponentPath path = get(slot).gui.screen().getCurrentFocusPath();
		return switch (path == null ? null : path.leafComponent()) {
			case EditBox box -> box.getValue();
			case MultiLineEditBox box -> box.getValue();
			case null, default -> "";
		};
	}

	/** What the button under the cursor says. */
	static String textUnderCursor(final int slot) {
		return widgets(slot).stream()
			.filter(widget -> widget instanceof AbstractButton && isUnderCursor(slot, widget))
			.findFirst()
			.map(widget -> widget.getMessage().getString())
			.orElse("nothing");
	}

	/** Everything a controller can click right now, and can be seen: the keys on screen if there are any, or else what is on their screen. */
	static List<AbstractWidget> widgets(final int slot) {
		FloatingKeyboard keyboard = get(slot).controller.menu().keyboard();
		if (keyboard != null) {
			return keyboard.keys();
		}

		Screen screen = get(slot).gui.screen();
		return screen == null ? List.of() : widgetsIn(screen, screen.getRectangle()).toList();
	}

	/** Not those of a row that has been scrolled away: they still say they are where they were last drawn. */
	private static Stream<AbstractWidget> widgetsIn(final ContainerEventHandler container, final ScreenRectangle visible) {
		return container.children().stream().flatMap(child -> {
			ScreenRectangle place = child.getRectangle();
			if (child instanceof AbstractWidget widget && !widget.isActive()) {
				return Stream.empty();
			}

			if (child instanceof ContainerEventHandler inner) {
				return visible.intersects(place) ? widgetsIn(inner, inner instanceof AbstractScrollArea ? place : visible) : Stream.empty();
			}

			return child instanceof AbstractWidget widget && visible.encompasses(place) ? Stream.of(widget) : Stream.empty();
		});
	}

	/** Clicks a button straight away, for what only P1's mouse does or takes too many steps to be worth it. */
	static void click(final int slot, final Component text) {
		as(slot, minecraft -> widgets(slot).stream()
			.filter(widget -> widget instanceof AbstractButton && widget.getMessage().getString().equals(text.getString()))
			.map(AbstractButton.class::cast)
			.findFirst()
			.orElseThrow(() -> new IllegalStateException("No button says " + text.getString()))
			.onPress(new KeyEvent(InputConstants.KEY_RETURN, SDLKeycode.SDLK_RETURN, 0, false)));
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
