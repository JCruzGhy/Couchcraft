package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.config.SharedWorld;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.HostRelay;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.profile.Profiles;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.LevelResource;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLGamepad;

/**
 * A world that Ana and Luis share: either of them opens it, alone or with the other, with any controller, and finds only their own things.
 * One leaves and the other goes on. It needs a world that nobody has played in.
 */
final class ProfilesSuite extends Suite {
	private static final String MOUNT = "couch_mount";

	private final VirtualPad padA = new VirtualPad("Virtual Pad A");
	private final VirtualPad padB = new VirtualPad("Virtual Pad B");
	private final Belongings ana = new Belongings("Ana", Items.GOLD_INGOT, 4, 2);
	private final Belongings luis = new Belongings("Luis", Items.DIAMOND, 3, 7);
	private final Belongings account = new Belongings(Profiles.get().account().name(), Items.EMERALD, 5, 3);

	/** The account makes the world, and marks it. */
	@Override
	void write() {
		this.at(0L, "Ana and Luis have profiles", () -> {
			ensureProfile(this.ana.owner());
			ensureProfile(this.luis.owner());
			Players.skipGuides();
		});
		this.padForHost(this.padA);
		this.at(300L, "things for the account", () -> this.account.giveTo(0, 10));
		this.tap(500L, this.padA, PadButton.START, "P1 pauses");
		this.capture(500L, "p01-pause");
		this.press(this.padA, 0, Component.translatable("couchcraft.menu.open"));
		this.push(500L, this.padA, SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY, 1.0F, 1_500L, "P1 scrolls to the end");
		this.press(this.padA, 0, CommonComponents.optionNameValue(Component.translatable("couchcraft.settings.shared_world"), CommonComponents.OPTION_OFF));
		this.at(300L, "check it is marked", () -> check("world-marked", SharedWorld.isMarked(folder()), "the world asks who plays"));
		this.capture(100L, "p02-settings");
		this.tap(300L, this.padA, PadButton.B, "P1 closes the settings");
		this.tap(300L, this.padA, PadButton.B, "and the pause menu");
		this.leave(this, this.padA, false, Opening.as(this.padA, "Luis", "p03-who-plays"), new LuisAlone(), OwnerOfWorld::check, this.account);
	}

	private static void ensureProfile(final String name) {
		if (Profiles.get().all().stream().noneMatch(profile -> profile.name().equals(name)) && Profiles.get().create(name) == null) {
			throw new IllegalStateException("Could not make a profile for " + name);
		}
	}

	private static Path folder() {
		return Minecraft.getInstance().getSingleplayerServer().getWorldPath(LevelResource.ROOT);
	}

	/** Whoever is playing saves and quits. */
	private void leave(
		final Suite suite, final VirtualPad host, final boolean together, final AtTheTitle way, final Suite next, final Consumer<Minecraft> onceClosed, final Belongings... leaving
	) {
		suite.at(500L, "remember where everyone is", () -> List.of(leaving).forEach(Belongings::rememberPlace));
		Component last = together ? Component.translatable("couchcraft.leave.everyone") : CommonComponents.disconnectButtonLabel(true);
		if (together) {
			suite.saveAndQuit(host);
		} else {
			suite.tap(500L, host, PadButton.START, "P1 pauses");
		}

		suite.closeWith(host, last, way, next, onceClosed);
	}

	/** @param players how many are left with him in P1's place */
	private static void waitForLuis(final Suite suite, final int players) {
		suite.at(200L, "wait for Luis", () ->
			Harness.holdUntil("Luis has P1's place", 60_000L, () -> !HostRelay.isRunning() && Players.areIn(players)));
	}

	private final class LuisAlone extends Suite {
		private final ProfilesSuite all = ProfilesSuite.this;

		@Override
		void write() {
			this.at(500L, "check Luis has nothing yet", () -> {
				check("first-time-is-Luis", Players.name(0).equals("Luis"), "P1 is " + Players.name(0));
				Belongings.checkNothingOf("first-time", 0, Set.of(this.all.account));
				check("first-time-level", Players.get(0).player().experienceLevel == 0, "level " + Players.get(0).player().experienceLevel);
			});
			this.capture(100L, "p04-luis-alone");
			this.at(100L, "things for Luis", () -> this.all.luis.giveTo(0, 40));
			this.at(6_000L, "Luis has landed", () -> {});
			this.all.leave(this, this.all.padA, false, Opening.as(this.all.padA, "Ana", "p05-who-plays-after-luis"), new AnaThenLuis(), OwnerOfWorld::check, this.all.luis);
		}
	}

	private final class AnaThenLuis extends Suite {
		private final ProfilesSuite all = ProfilesSuite.this;

		@Override
		void write() {
			this.at(500L, "check Ana has nothing of anybody's", () -> {
				check("alone-is-Ana", Players.name(0).equals("Ana"), "P1 is " + Players.name(0));
				Belongings.checkNothingOf("alone", 0, Set.of(this.all.account, this.all.luis));
			});
			this.at(100L, "things for Ana", () -> this.all.ana.giveTo(0, -40));
			this.joinAs(this.all.padB, "Luis");
			this.at(500L, "check Luis has his things as a guest", () -> this.all.luis.checkWith("guest", 1, Set.of(this.all.account, this.all.ana)));
			this.capture(500L, "p06-ana-and-luis");
			this.relay();
			this.joinAs(this.all.padA, "Ana");
			this.at(500L, "check Ana has her things", () -> this.all.ana.checkWith("back", 1, Set.of(this.all.account, this.all.luis)));
			this.capture(500L, "p09-luis-and-ana");
			this.all.leave(
				this, this.all.padB, true, Opening.as(this.all.padB, "Ana", "p10-who-plays-after-both"),
				new TheOtherWayRound(), OwnerOfWorld::giveToAnotherAccount, this.all.luis, this.all.ana
			);
		}

		/** The guest is riding, which is the hardest to take from one place to the other. */
		private void relay() {
			// In a random world he may be under water, where nobody rides.
			this.at(100L, "somewhere dry for Luis", () -> {
				Harness.command("execute at Luis run fill ~-2 150 ~-2 ~2 150 ~2 minecraft:stone");
				Harness.command("execute at Luis run tp Luis ~ 151 ~");
			});
			this.at(1_000L, "a mount for Luis", () -> {
				Harness.command("execute at Luis run summon minecraft:pig ~ ~ ~ {NoAI:1b,PersistenceRequired:1b,Tags:[\"" + MOUNT + "\"]}");
				Harness.command("ride Luis mount @e[tag=" + MOUNT + ",limit=1]");
			});
			this.at(1_000L, "check he rides it", () -> {
				check("rides-as-guest", Players.get(1).player().isPassenger(), "Luis is riding");
				this.all.ana.rememberPlace();
				this.all.luis.rememberPlace();
			});
			this.saveAndQuit(this.all.padA);
			this.capture(500L, "p07-leaving-with-luis-in");
			this.press(this.all.padA, 0, Component.translatable("couchcraft.leave.alone", "Luis"));
			waitForLuis(this, 1);
			this.at(1_000L, "check Luis is P1, with the same", () -> {
				this.all.luis.checkWith("relay", 0, Set.of(this.all.account, this.all.ana));
				check("relay-mount", Players.get(0).player().isPassenger(), "Luis is still riding");
				check("relay-pad", this.all.padB.isOf(Couch.primary()), "P1 has the controller Luis had");
				check("relay-whole-window", !Couch.isSplit() && Couch.primary().frame() == null, "P1 has the whole window");
				countMounts();
			});
			this.capture(500L, "p08-luis-goes-on");
		}

		private static void countMounts() {
			IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
			server.execute(() -> {
				int[] mounts = new int[1];
				server.getAllLevels().forEach(level -> level.getAllEntities().forEach(entity -> mounts[0] += entity.entityTags().contains(MOUNT) ? 1 : 0));
				check("relay-one-mount", mounts[0] == 1, mounts[0] + " mounts in the world");
			});
		}
	}

	/** Each with the controller of the other, and in the other order. */
	private final class TheOtherWayRound extends Suite {
		private final ProfilesSuite all = ProfilesSuite.this;
		private @Nullable LocalPlayer third;

		@Override
		void write() {
			this.at(500L, "check Ana opened it with hers", () -> this.all.ana.checkWith("swapped", 0, Set.of(this.all.account, this.all.luis)));
			this.joinAs(this.all.padA, "Luis");
			this.at(500L, "check Luis has his", () -> this.all.luis.checkWith("swapped", 1, Set.of(this.all.account, this.all.ana)));
			this.capture(500L, "p11-the-other-way-round");
			this.relayWithThree();
			this.at(100L, "the world no longer asks", () -> SharedWorld.mark(folder(), false));
			this.all.leave(this, this.all.padA, true, Opening.withoutAsking(this.all.padA), new AsAlways(), OwnerOfWorld::check, this.all.luis, this.all.account);
		}

		/** The third is the account, which inherits the things of the one that had the world, and goes on playing meanwhile. */
		private void relayWithThree() {
			this.at(100L, "the account comes in too", () -> Players.addGuest(Profiles.get().account()));
			this.waitForPlayers(3);
			this.at(500L, "check the account inherits", () -> this.all.account.checkWith("inherits", 2, Set.of(this.all.ana, this.all.luis)));
			this.at(100L, "something new for it", () -> this.all.account.levelUp(2));
			this.at(500L, "remember them", () -> {
				this.third = Players.get(2).player();
				this.all.luis.rememberPlace();
			});
			this.saveAndQuit(this.all.padB);
			this.press(this.all.padB, 0, Component.translatable("couchcraft.leave.alone", "Luis"));
			waitForLuis(this, 2);
			this.at(500L, "check who is who", () -> {
				this.all.luis.checkWith("relay-with-three", 0, Set.of(this.all.account, this.all.ana));
				check("third-stays", Players.get(2).player() == this.third && this.third.connection.getConnection().isConnected(), "P3 never left the world");
			});
			this.capture(500L, "p11b-luis-and-the-third");
		}
	}

	private final class AsAlways extends Suite {
		private final ProfilesSuite all = ProfilesSuite.this;

		@Override
		void write() {
			this.at(500L, "check the account has its things", () -> this.all.account.checkWith("as-always", 0, Set.of(this.all.ana, this.all.luis)));
			this.capture(500L, "p12-the-account-as-always");
			this.at(0L, "wait for the captures", () -> Harness.holdUntil("captures written", 30_000L, Capture::isIdle));
			this.tap(500L, this.all.padA, PadButton.START, "P1 pauses");
			this.goTo(this.all.padA, 0, Component.translatable("couchcraft.menu.close_game"));
			this.at(100L, "P1 closes the game", () -> {
				this.all.padA.button(PadButton.A, true);
				Harness.expectClosing();
			});
		}
	}
}
