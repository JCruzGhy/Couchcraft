package dev.couchcraft.profile;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import dev.couchcraft.config.ConfigFiles;
import dev.couchcraft.mixin.access.SkinManagerAccessor;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * What everyone on the couch looks like. Each profile can keep the name of a skin: of those that come with the game, like
 * {@code slim/alex}, or of an image in {@code config/couchcraft-skins}, like {@code ana.png}. Without one, the Minecraft account has its
 * own, and the others, who have no account to get it from, the one Minecraft gives them.
 * <p>
 * It is only for the views on this computer. Whoever joins over the network sees the one they would have without Couchcraft.
 */
public final class Skins {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String FOLDER = "couchcraft-skins";
	private static final String IMAGE = ".png";
	private static final List<String> CHARACTERS = List.of("alex", "ari", "efe", "kai", "makena", "noor", "steve", "sunny", "zuri");
	private static final List<String> BUILT_IN = Stream.of("slim", "wide")
		.flatMap(arms -> CHARACTERS.stream().map(character -> arms + "/" + character)).toList();
	/** The outer column of an arm, which is empty when arms are three pixels wide. */
	private static final int ARM_X = 54;
	private static final int ARM_Y = 20;
	private static final int OLD_HEIGHT = 32;
	private static final Map<String, CompletableFuture<PlayerSkin>> IMAGES = new HashMap<>();

	private Skins() {
	}

	/** Those of the game: every character with thin arms, and then with wide ones. */
	public static List<String> ofTheGame() {
		return BUILT_IN;
	}

	public static Path folder() {
		return ConfigFiles.path(FOLDER);
	}

	/** The images in the folder now, which is made if it isn't there. */
	public static List<String> images() {
		try {
			Files.createDirectories(folder());
			try (Stream<Path> files = Files.list(folder())) {
				return files.map(file -> file.getFileName().toString()).filter(Skins::isImage).sorted().toList();
			}
		} catch (IOException e) {
			LOGGER.warn("[Couchcraft] Could not look for skins in {}", folder(), e);
			return List.of();
		}
	}

	private static boolean isImage(final String name) {
		return name.toLowerCase(Locale.ROOT).endsWith(IMAGE);
	}

	/**
	 * What the player with that ID looks like: as they chose, if they play here and have chosen.
	 *
	 * @param own as Minecraft shows them
	 */
	public static PlayerSkin of(final UUID id, final PlayerSkin own) {
		Profile profile = Profiles.get().byId(id);
		return profile == null ? own : over(own, profile.skin());
	}

	/** What {@code profile} looks like. */
	public static PlayerSkin shown(final Profile profile) {
		return shown(profile, profile.skin());
	}

	/** What {@code profile} would look like with the skin of that name, or with null, without choosing any. */
	public static PlayerSkin shown(final Profile profile, final @Nullable String name) {
		PlayerSkin own = Minecraft.getInstance().getSkinManager().get(profile.gameProfile()).getNow(Optional.empty())
			.orElseGet(() -> DefaultPlayerSkin.get(profile.id()));
		return over(own, name);
	}

	/** The cape and the elytra are of the account, and stay with it. */
	static PlayerSkin over(final PlayerSkin own, final @Nullable String name) {
		PlayerSkin chosen = name == null ? null : named(name);
		return chosen == null ? own : new PlayerSkin(chosen.body(), own.cape(), own.elytra(), chosen.model(), chosen.secure());
	}

	/** Null if there is no such skin, or while its image loads. */
	private static @Nullable PlayerSkin named(final String name) {
		if (isImage(name)) {
			return IMAGES.computeIfAbsent(name, Skins::load).getNow(null);
		}

		if (!BUILT_IN.contains(name)) {
			return null;
		}

		PlayerModelType model = name.startsWith("slim/") ? PlayerModelType.SLIM : PlayerModelType.WIDE;
		return new PlayerSkin(new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace("entity/player/" + name)), null, null, model, true);
	}

	/** Reads the images again when they are next needed, in case they have changed. */
	public static void forgetImages() {
		IMAGES.clear();
	}

	private static CompletableFuture<PlayerSkin> load(final String name) {
		Path file = folder().resolve(name).normalize();
		if (!folder().equals(file.getParent())) {
			// Someone wrote a path in the file with the profiles.
			return CompletableFuture.completedFuture(null);
		}

		Identifier texture = Identifier.fromNamespaceAndPath("couchcraft", "skins/" + UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8)));
		return CompletableFuture.supplyAsync(() -> modelOf(file), Util.ioPool())
			// It never downloads anything: the file is there.
			.thenCompose(model -> ((SkinManagerAccessor)Minecraft.getInstance().getSkinManager()).couchcraft$downloader()
				.downloadAndRegisterSkin(texture, file, file.toUri().toString(), true)
				.thenApply(body -> new PlayerSkin(body, null, null, model, true)))
			.exceptionally(problem -> {
				LOGGER.warn("[Couchcraft] Could not use {} as a skin", file, problem);
				return null;
			});
	}

	private static PlayerModelType modelOf(final Path file) {
		try (InputStream stream = Files.newInputStream(file); NativeImage image = NativeImage.read(stream)) {
			return hasThinArms(image) ? PlayerModelType.SLIM : PlayerModelType.WIDE;
		} catch (IOException e) {
			throw new IllegalArgumentException("Not an image: " + file, e);
		}
	}

	private static boolean hasThinArms(final NativeImage image) {
		return image.getWidth() > ARM_X && image.getHeight() > OLD_HEIGHT && ARGB.alpha(image.getPixel(ARM_X, ARM_Y)) == 0;
	}
}
