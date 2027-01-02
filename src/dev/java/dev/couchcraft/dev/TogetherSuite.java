package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.blaze3d.platform.NativeImage;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Guests;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.context.ThreePlayerLayout;
import dev.couchcraft.context.Viewport;
import dev.couchcraft.gui.ControlsScreen;
import dev.couchcraft.gui.SkinScreen;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Skins;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.lwjgl.sdl.SDLGamepad;

/** What each player has of their own, what they feel in their controller, and how they share the window and find each other. */
final class TogetherSuite extends Suite {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	private static final int RIGHT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_RIGHT_TRIGGER;

	/** In blocks. */
	private static final double TOGETHER = 5.0;
	private static final String SKIN = "couch-test.png";

	private final VirtualPad pad = new VirtualPad("Virtual Pad A");
	private final VirtualPad host = new VirtualPad("Virtual Pad B");
	private PlayerSkin skinBefore;

	@Override
	void write() {
		this.join(this.pad);
		this.ownOptions();
		this.ownSkin();
		this.vibration();
		this.goingToP1();
		this.threePlayers();
		this.wholeWindow();
		this.skinOfTheAccount();
	}

	private void openCouchScreen() {
		this.tap(300L, this.pad, PadButton.START, "P2 pauses");
		this.press(this.pad, 1, Component.translatable("couchcraft.menu.open"));
	}

	private void ownOptions() {
		this.openCouchScreen();
		this.press(this.pad, 1, Component.translatable("couchcraft.settings.controls"), 1);
		this.at(100L, "wait for the controls", () -> Harness.holdUntil("P2's controls", 5_000L, () -> Players.get(1).gui.screen() instanceof ControlsScreen));
		Component asEveryone = Component.translatable("couchcraft.controls.as_everyone");
		this.press(this.pad, 1, CommonComponents.optionNameValue(Component.translatable("options.autoJump"), asEveryone));
		String fov = CommonComponents.optionNameValue(Component.translatable("options.fov"), asEveryone).getString();
		this.goTo(this.pad, 1, "P2 goes to the field of view", widgets -> widgets.stream()
			.filter(widget -> widget instanceof AbstractSliderButton && widget.getMessage().getString().equals(fov))
			.findFirst());
		this.at(100L, "P2 holds A on it", () -> this.pad.button(PadButton.A, true));
		for (int step = 1; step <= 16; step++) {
			this.tap(50L, this.pad, PadButton.DPAD_RIGHT, "and goes right " + step);
		}

		this.capture(100L, "t01-own-options");
		this.at(100L, "P2 lets go", () -> this.pad.button(PadButton.A, false));
		for (int menu = 1; menu <= 3; menu++) {
			this.tap(200L, this.pad, PadButton.B, "P2 goes back");
		}

		this.at(300L, "check only P2 changed", () -> {
			int own = Players.get(1).controls().fov(70);
			check("own-fov", own > 85 && Players.get(0).controls().fov(70) == 70, "P2 has " + own + ", P1 has " + Players.get(0).controls().fov(70));
			check("own-auto-jump", Players.get(1).controls().autoJump(false) && !Players.get(0).controls().autoJump(false), "P2 climbs blocks alone, P1 doesn't");
		});
		this.capture(300L, "t02-wider-view");
	}

	/** One of the game's, and then an image of their own. */
	private void ownSkin() {
		this.at(100L, "an image in the folder", TogetherSuite::saveSkin);
		this.openCouchScreen();
		this.press(this.pad, 1, Component.translatable("couchcraft.settings.skin"), 1);
		this.press(this.pad, 1, Component.literal("wide/zuri"));
		this.capture(300L, "t07-skins");
		this.at(0L, "check P1 sees it", () -> checkSkin("skin-of-the-game", 0, 1, "entity/player/wide/zuri", PlayerModelType.WIDE));
		this.press(this.pad, 1, Component.literal(SKIN));
		this.at(500L, "check P1 sees it", () -> checkSkin("skin-of-their-own", 0, 1, "couchcraft:skins/", PlayerModelType.SLIM));
		for (int menu = 1; menu <= 3; menu++) {
			this.tap(200L, this.pad, PadButton.B, "P2 goes back");
		}

		this.at(300L, "P2 in front of P1", () -> {
			String p1 = Players.name(0);
			Harness.command("execute at " + p1 + " rotated as " + p1 + " run tp " + Players.name(1) + " ^ ^ ^3 facing entity " + p1);
		});
		this.capture(700L, "t08-own-skin");
	}

	/** All of one color, with thin arms. */
	private static void saveSkin() {
		try (NativeImage image = new NativeImage(64, 64, true)) {
			image.fillRect(0, 0, 64, 64, 0xFF20C0A0);
			image.fillRect(54, 20, 2, 12, 0);
			Files.createDirectories(Skins.folder());
			image.writeToFile(Skins.folder().resolve(SKIN));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** As {@code viewer} sees {@code wearer}, who in their world is just another player. */
	private static PlayerSkin skinOf(final int viewer, final int wearer) {
		return Players.get(viewer).player().connection.getPlayerInfo(Players.get(wearer).profile().id()).getSkin();
	}

	private static void checkSkin(final String name, final int viewer, final int wearer, final String texture, final PlayerModelType model) {
		PlayerSkin skin = skinOf(viewer, wearer);
		String path = skin.body().texturePath().toString();
		check(name, path.contains(texture) && skin.model() == model, Players.tag(wearer) + " wears " + path + ", " + skin.model());
	}

	/** P1 plays with it. They try one of the game's and an image, and go back to the one they had. */
	private void skinOfTheAccount() {
		Component own = Component.translatable("couchcraft.skin.account");
		// Or P2 would only see P3.
		this.at(300L, "P3 leaves", () -> Guests.requestRemove(Players.get(2)));
		this.at(500L, "remember what P1 looks like", () -> this.skinBefore = skinOf(1, 0));
		this.openSkinsOfP1();
		this.capture(300L, "t09-skins-of-the-account");
		this.at(0L, "check the cursor is on their own", () -> {
			String text = Players.textUnderCursor(0);
			check("account-starts-on-its-own-skin", text.equals(own.getString()), "P1's cursor is on '" + text + "'");
		});
		this.press(this.host, 0, Component.literal("wide/zuri"));
		this.at(300L, "check P2 sees it", () -> checkSkin("account-skin-of-the-game", 1, 0, "entity/player/wide/zuri", PlayerModelType.WIDE));
		this.press(this.host, 0, Component.literal(SKIN));
		this.at(500L, "check P2 sees it", () -> checkSkin("account-skin-of-their-own", 1, 0, "couchcraft:skins/", PlayerModelType.SLIM));
		this.backToTheWorld();
		this.at(300L, "P1 in front of P2, with an empty hand", () -> {
			String p2 = Players.name(1);
			Harness.command("clear " + Players.name(0));
			Harness.command("execute at " + p2 + " run fill ~-4 ~-1 ~-4 ~4 ~-1 ~4 minecraft:stone");
			Harness.command("execute at " + p2 + " rotated as " + p2 + " run tp " + Players.name(0) + " ^ ^ ^3 facing entity " + p2);
		});
		this.capture(700L, "t10-p1-with-another-skin");
		this.at(0L, "P1 looks at who is playing", () -> this.host.button(PadButton.BACK, true));
		this.capture(900L, "t11-faces-of-the-list");
		this.at(300L, "and lets go", () -> this.host.button(PadButton.BACK, false));
		this.openSkinsOfP1();
		this.press(this.host, 0, own);
		this.at(300L, "check P1 is as before", () -> check(
			"account-goes-back-to-its-own", Players.get(0).profile().skin() == null && skinOf(1, 0).equals(this.skinBefore), "P1 wears " + skinOf(1, 0)
		));
		this.capture(300L, "t12-the-account-with-its-own");
		this.backToTheWorld();
	}

	private void openSkinsOfP1() {
		this.tap(300L, this.host, PadButton.START, "P1 pauses");
		this.press(this.host, 0, Component.translatable("couchcraft.menu.open"));
		this.press(this.host, 0, Component.translatable("couchcraft.settings.skin"));
		this.at(100L, "wait for the skins", () -> Harness.holdUntil("P1's skins", 5_000L, () -> Players.get(0).gui.screen() instanceof SkinScreen));
	}

	private void backToTheWorld() {
		for (int menu = 1; menu <= 3; menu++) {
			this.tap(200L, this.host, PadButton.B, "P1 goes back");
		}
	}

	private void vibration() {
		this.at(300L, "P2 in survival, on wood, which takes three seconds", () -> {
			Harness.command("gamemode survival " + Players.name(1));
			Harness.command("effect give " + Players.name(1) + " minecraft:resistance infinite 4 true");
			// Up where nothing else can hurt them.
			Harness.command("execute as " + Players.name(1) + " at @s run tp @s ~ 200 ~ 0 90");
			Harness.command("execute at " + Players.name(1) + " run fill ~-1 ~-3 ~-1 ~1 ~-1 ~1 minecraft:oak_planks");
		});
		this.at(1_000L, "forget what was felt", this.pad::takeVibration);
		this.at(100L, "P2 stands still", () -> {});
		this.at(400L, "check it doesn't vibrate", () -> this.checkVibration("still", 0.0F, 0.0F));
		this.at(0L, "P2 mines", () -> this.pad.trigger(RIGHT_TRIGGER, true));
		this.at(400L, "check it's felt", () -> this.checkVibration("mining", 0.1F, 0.25F));
		this.at(3_200L, "check the block breaking is felt more", () -> {
			this.pad.trigger(RIGHT_TRIGGER, false);
			this.checkVibration("block-breaks", 0.3F, 0.4F);
		});
		this.at(300L, "TNT nearby", () -> {
			this.pad.takeVibration();
			Harness.command("execute at " + Players.name(1) + " run summon minecraft:tnt ~ ~ ~6 {fuse:1}");
		});
		this.at(100L, "wait for the explosion", () -> Harness.holdUntil("an explosion", 5_000L, this.pad::hasVibrated));
		this.at(100L, "check it's felt", () -> this.checkVibration("explosion", 0.4F, 1.0F));
		this.at(100L, "P2 with a bow", () -> {
			Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with minecraft:bow");
			Harness.command("give " + Players.name(1) + " minecraft:arrow 4");
			Players.get(1).player().getInventory().setSelectedSlot(0);
		});
		this.at(700L, "P2 draws it", () -> {
			this.pad.takeVibration();
			this.pad.trigger(LEFT_TRIGGER, true);
		});
		this.at(1_300L, "check it's felt", () -> {
			this.checkVibration("drawing", 0.2F, 0.35F);
			this.pad.trigger(LEFT_TRIGGER, false);
		});
		this.at(300L, "check letting go is felt", () -> this.checkVibration("shot", 0.45F, 0.55F));
	}

	private void checkVibration(final String name, final float least, final float most) {
		float felt = this.pad.takeVibration();
		check("vibration-" + name, felt >= least && felt <= most, String.format("%.2f (expected %.2f to %.2f)", felt, least, most));
	}

	private void goingToP1() {
		this.at(100L, "P2 far away, in the Nether", () -> Harness.command("execute in minecraft:the_nether run tp " + Players.name(1) + " 0 100 0"));
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 in the Nether", 30_000L, () -> Players.areIn(2) && !sameWorld(1, 0)));
		this.tap(500L, this.pad, PadButton.START, "P2 pauses");
		this.capture(300L, "t03-go-to");
		this.at(0L, "turn travel off with the menu open", () -> CouchConfig.get().canGoToPlayers = false);
		this.pressGoTo(0);
		this.at(500L, "check the old button", () -> {
			CouchConfig.get().canGoToPlayers = true;
			check("travel-disabled", !sameWorld(1, 0), "P2 is still in the Nether");
		});
		this.tap(300L, this.pad, PadButton.START, "P2 pauses again");
		this.pressGoTo(0);
		this.at(500L, "wait for P2", () -> Harness.holdUntil("P2 back", 30_000L, () -> Players.areIn(2) && sameWorld(1, 0)));
		this.at(300L, "check P2 is beside P1", () -> checkTogether("goes-to-p1", 1, 0));
	}

	private void pressGoTo(final int destination) {
		this.goTo(this.pad, 1, "P2 goes to the button", widgets -> widgets.stream()
			.filter(widget -> widget.getMessage().getString().equals(Component.translatable("couchcraft.goto.one", Players.name(destination)).getString()))
			.findFirst());
		this.tap(50L, this.pad, PadButton.A, "P2 presses A on it");
	}

	private void threePlayers() {
		this.at(300L, "P3 joins", Players::addGuest);
		this.waitForPlayers(3);
		for (ThreePlayerLayout layout : ThreePlayerLayout.values()) {
			this.at(300L, layout.name(), () -> {
				CouchConfig.get().threePlayerLayout = layout;
				ScreenLayout.markDirty();
			});
			this.capture(700L, "t04-" + layout.name().toLowerCase().replace('_', '-'));
			this.at(0L, "check P1 has the wide view", () -> {
				Viewport wide = Players.get(0).viewport();
				int area = wide.width() * wide.height();
				boolean widest = Couch.contexts().stream().skip(1L).allMatch(player -> player.viewport().width() * player.viewport().height() < area);
				check("layout-" + layout.name(), widest, "P1 has " + wide);
			});
		}

		this.at(100L, "P3 far away, on something", () -> {
			Harness.command("execute as " + Players.name(2) + " at @s run tp @s ~200 200 ~");
			Harness.command("execute at " + Players.name(2) + " run fill ~-2 ~-1 ~-2 ~2 ~-1 ~2 stone");
		});
		this.tap(500L, this.pad, PadButton.START, "P2 pauses");
		this.press(this.pad, 1, Component.translatable("couchcraft.goto.several"));
		this.goTo(this.pad, 1, "P2 goes to P3's name", widgets -> widgets.stream()
			.filter(widget -> widget.getMessage().getString().endsWith(Players.name(2)))
			.findFirst());
		this.tap(50L, this.pad, PadButton.A, "P2 presses A on it");
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 with P3", 10_000L, () -> distance(1, 2) < TOGETHER));
		this.at(300L, "check P2 is still with P3", () -> checkTogether("goes-to-p3", 1, 2));
		this.at(100L, "P1's layout again", () -> {
			CouchConfig.get().threePlayerLayout = ThreePlayerLayout.WIDE_TOP;
			ScreenLayout.markDirty();
		});
	}

	private void wholeWindow() {
		this.padForHost(this.host);
		this.openCouchScreen();
		this.goTo(this.pad, 1, "P2 goes to their screen", widgets -> widgets.stream()
			.filter(widget -> widget.getMessage().getString().equals(CommonComponents.optionNameValue(
				Component.translatable("couchcraft.settings.screen"), ScreenLayout.partOf(Players.get(1)).label()
			).getString()))
			.findFirst());
		this.tap(50L, this.pad, PadButton.A, "P2 presses A on it");
		this.press(this.pad, 1, Component.translatable("couchcraft.settings.whole_window"));
		this.at(500L, "check P2 has it all", () -> {
			Viewport view = Players.get(1).viewport();
			int width = Minecraft.getInstance().getWindow().getWidth();
			check("whole-window", view.width() == width && ScreenLayout.isHidden(Players.get(0)) && Players.areIn(3), "P2 has " + view + " of " + width);
		});
		this.capture(300L, "t05-whole-window");
		this.tap(300L, this.host, PadButton.A, "P1 presses a button");
		this.at(500L, "check everyone is back", () -> check(
			"window-shared-again", !ScreenLayout.isHidden(Players.get(0)) && Players.get(1).viewport().width() < Minecraft.getInstance().getWindow().getWidth(),
			"P2 has " + Players.get(1).viewport()
		));
		this.capture(300L, "t06-shared-again");
	}

	private static boolean sameWorld(final int a, final int b) {
		return Players.get(a).player().level().dimension() == Players.get(b).player().level().dimension();
	}

	private static void checkTogether(final String name, final int a, final int b) {
		check(name, sameWorld(a, b) && distance(a, b) < TOGETHER, String.format("%s is %.1f blocks from %s", Players.tag(a), distance(a, b), Players.tag(b)));
	}

	private static double distance(final int a, final int b) {
		return Players.get(a).player().position().distanceTo(Players.get(b).player().position());
	}
}
