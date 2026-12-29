package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Guests;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.io.IOException;
import java.net.InetAddress;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;

/**
 * Someone comes in from another game with the name of P2: see {@link LanFriend}. They must not get P2's things or permissions, nor
 * throw P2 out. The world only opens to this computer, because without accounts anyone could come in.
 */
final class LanSuite extends Suite {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final long FRIEND_TIMEOUT_MILLIS = 180_000L;
	private static final int DIAMONDS = 5;
	/** What they try to put on themselves with a command. */
	private static final String TAG = "couchcraft_lan";

	private UUID guestId = new UUID(0L, 0L);

	@Override
	void write() {
		this.at(500L, "P2 joins", () -> Guests.requestAdd(profile()));
		this.at(100L, "wait for P2", () -> Harness.holdUntil("P2 in the world", 60_000L, () -> Players.areIn(2)));
		this.at(500L, "P2 has diamonds, and the world opens to this computer", () -> {
			this.guestId = Players.get(1).profileId();
			onServer(server -> {
				server.getPlayerList().getPlayer(this.guestId).getInventory().add(new ItemStack(Items.DIAMOND, DIAMONDS));
				open(server);
			});
		});
		this.at(100L, "wait for the other game", () -> Harness.holdUntil("someone else called " + LanFriend.NAME, FRIEND_TIMEOUT_MILLIS, () -> playersOnline() == 3));
		this.at(2_000L, "both try a command", () -> onServer(server -> everyoneWithThatName(server).forEach(player ->
			server.getCommands().performPrefixedCommand(player.createCommandSourceStack(), "tag @s add " + TAG))));
		this.at(1_000L, "check who is who", () -> onServer(this::checkBoth));
		this.at(100L, "check P2 is still in", () -> check("lan-guest-stays", Players.areIn(2), Couch.contexts().size() + " players on the couch (expected 2)"));
		this.capture(100L, "l01-two-with-the-same-name");
		this.at(300L, "P2 leaves", () -> Guests.requestRemove(Players.get(1)));
		this.at(1_000L, "and wants to come back while the other is in", () -> Guests.requestAdd(profile()));
		this.capture(1_500L, "l02-the-name-is-taken");
		this.at(100L, "check who is in", () -> check(
			"lan-name-taken", Couch.contexts().size() == 1 && playersOnline() == 2, Couch.contexts().size() + " on the couch (expected 1), " + playersOnline() + " online (expected 2)"
		));
	}

	/** With the fixed ID of another name, as after renaming it, so that only the name is the same. */
	private static Profile profile() {
		return Profiles.get().all().stream().filter(profile -> profile.name().equals(LanFriend.NAME)).findFirst().orElseGet(() -> {
			Profile profile = Players.createProfile(Profiles.get());
			if (Profiles.get().rename(profile, LanFriend.NAME) != null) {
				throw new IllegalStateException("Could not rename the LAN test profile");
			}

			return profile;
		});
	}

	private static void open(final IntegratedServer server) {
		try {
			server.setUsesAuthentication(false);
			server.getConnection().startTcpServerListener(InetAddress.getLoopbackAddress(), LanFriend.PORT);
			LOGGER.info("[Couchcraft/dev] Waiting for the other game: gradlew runClient -PcouchFriend");
		} catch (IOException e) {
			Checks.fail("lan-open", "could not open the world to this computer", e);
		}
	}

	private void checkBoth(final IntegratedServer server) {
		List<ServerPlayer> players = everyoneWithThatName(server);
		ServerPlayer guest = players.stream().filter(player -> player.getUUID().equals(this.guestId)).findFirst().orElse(null);
		ServerPlayer friend = players.stream().filter(player -> !player.getUUID().equals(this.guestId)).findFirst().orElse(null);
		check("lan-both-in", guest != null && friend != null, players.size() + " players called " + LanFriend.NAME + " (expected 2)");
		if (guest != null && friend != null) {
			check("lan-guest-commands", guest.entityTags().contains(TAG), "P2 can use commands");
			check("lan-friend-commands", !friend.entityTags().contains(TAG), "the other can't");
			int mine = guest.getInventory().countItem(Items.DIAMOND);
			int theirs = friend.getInventory().countItem(Items.DIAMOND);
			check("lan-own-things", mine >= DIAMONDS && theirs == 0, "P2 has " + mine + " diamonds, the other " + theirs + " (expected 0)");
		}
	}

	private static List<ServerPlayer> everyoneWithThatName(final IntegratedServer server) {
		return server.getPlayerList().getPlayers().stream().filter(player -> player.getGameProfile().name().equals(LanFriend.NAME)).toList();
	}

	/** As P1 sees it. */
	private static int playersOnline() {
		return Players.get(0).player().connection.getOnlinePlayers().size();
	}

	private static void onServer(final Consumer<IntegratedServer> action) {
		IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
		server.execute(() -> action.accept(server));
	}
}
