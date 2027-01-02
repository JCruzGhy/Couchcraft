package dev.couchcraft.profile;

import com.mojang.authlib.GameProfile;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.config.CouchConfig;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.server.players.NameAndId;
import org.jspecify.annotations.Nullable;

/**
 * Who someone on the couch is. The {@link #id} is fixed for the life of the profile, and it is what the world saves the
 * player's inventory, XP, advancements and spawn under, so renaming a profile keeps all of that.
 */
public final class Profile {
	final UUID id;
	String name;
	private final boolean account;
	/** The controller this profile last played with, used to pre-select it when that controller joins again. */
	@Nullable String lastDevice;
	long lastPlayed;
	/** Null while this profile hasn't changed any. Always for the account, whose controls are {@link CouchConfig#controls}. */
	@Nullable ControlSettings controls;
	/** See {@link Skins}. Null for the one Minecraft gives them. */
	@Nullable String skin;
	/** Null only until {@link Profiles} gives it one. */
	PlayerColor color;
	/** Whoever plays with it has been shown what each button does. */
	boolean knowsController;

	Profile(final UUID id, final String name) {
		this(id, name, false);
	}

	private Profile(final UUID id, final String name, final boolean account) {
		this.id = id;
		this.name = name;
		this.account = account;
	}

	static Profile ofAccount(final NameAndId account) {
		return new Profile(account.id(), account.name(), true);
	}

	Profile copy() {
		Profile copy = new Profile(this.id, this.name, this.account);
		copy.lastDevice = this.lastDevice;
		copy.lastPlayed = this.lastPlayed;
		copy.controls = this.controls;
		copy.knowsController = this.knowsController;
		copy.skin = this.skin;
		copy.color = this.color;
		return copy;
	}

	public UUID id() {
		return this.id;
	}

	public String name() {
		return this.name;
	}

	/** Whether it is the Minecraft account the game was started with, which has its own name, and a skin to go back to. */
	public boolean isAccount() {
		return this.account;
	}

	/** Who the server lets in. The account's also says where its skin is. */
	public GameProfile gameProfile() {
		return this.account ? Minecraft.getInstance().getGameProfile() : new GameProfile(this.id, this.name);
	}

	public @Nullable String lastDevice() {
		return this.lastDevice;
	}

	public long lastPlayed() {
		return this.lastPlayed;
	}

	public @Nullable String skin() {
		return this.skin;
	}

	public PlayerColor color() {
		return this.color;
	}

	/** Taken for granted of the account: whoever opens their own world isn't interrupted. */
	public boolean knowsController() {
		return this.account || this.knowsController;
	}

	/** How controllers behave for whoever plays with this profile: the account's settings until they change something. */
	public ControlSettings controls() {
		return this.controls != null ? this.controls : CouchConfig.get().controls;
	}
}
