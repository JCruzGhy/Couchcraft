package dev.couchcraft.dev;

import dev.couchcraft.profile.Profiles;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.storage.LevelResource;

/** Who the test world says its owner is, once it is closed. Without Couchcraft, whoever opens it gets that player's things. */
final class OwnerOfWorld {
	private static final String OWNER = "singleplayer_uuid";
	private static final UUID ANOTHER_ACCOUNT = new UUID(0L, 7L);

	private OwnerOfWorld() {
	}

	/** Whoever has played, it has to be the account. */
	static void check(final Minecraft minecraft) {
		try {
			UUID owner = read(minecraft).getCompoundOrEmpty("Data").read(OWNER, UUIDUtil.CODEC).orElse(null);
			Checks.check("account-stays-owner", account().equals(owner), "the world belongs to " + owner);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** As if the account had played until now on another one, so it has to inherit from it. */
	static void giveToAnotherAccount(final Minecraft minecraft) {
		check(minecraft);
		try {
			CompoundTag root = read(minecraft);
			root.getCompoundOrEmpty("Data").store(OWNER, UUIDUtil.CODEC, ANOTHER_ACCOUNT);
			NbtIo.writeCompressed(root, levelData(minecraft));
			Path players = world(minecraft).resolve(LevelResource.PLAYER_DATA_DIR.id());
			Files.move(players.resolve(account() + ".dat"), players.resolve(ANOTHER_ACCOUNT + ".dat"));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static UUID account() {
		return Profiles.get().account().id();
	}

	private static CompoundTag read(final Minecraft minecraft) throws IOException {
		return NbtIo.readCompressed(levelData(minecraft), NbtAccounter.unlimitedHeap());
	}

	private static Path levelData(final Minecraft minecraft) {
		return world(minecraft).resolve("level.dat");
	}

	private static Path world(final Minecraft minecraft) {
		return minecraft.getLevelSource().getLevelPath(System.getProperty("couchcraft.devWorld"));
	}
}
