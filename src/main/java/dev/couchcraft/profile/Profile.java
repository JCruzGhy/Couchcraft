package dev.couchcraft.profile;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.config.CouchConfig;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * A couch guest's identity. The {@link #id} is fixed for the life of the profile, and it is what the world saves the
 * player's inventory, XP, advancements and spawn under, so renaming a profile keeps all of that.
 */
public final class Profile {
	final UUID id;
	String name;
	/** The controller this profile last played with, used to pre-select it when that controller joins again. */
	@Nullable String lastDevice;
	long lastPlayed;
	/** Null while this profile hasn't changed any. */
	@Nullable ControlSettings controls;
	/** See {@link Skins}. Null for the one Minecraft gives them. */
	@Nullable String skin;
	/** Whoever plays with it has been shown what each button does. */
	boolean knowsController;

	Profile(final UUID id, final String name) {
		this.id = id;
		this.name = name;
	}

	Profile copy() {
		Profile copy = new Profile(this.id, this.name);
		copy.lastDevice = this.lastDevice;
		copy.lastPlayed = this.lastPlayed;
		copy.controls = this.controls;
		copy.knowsController = this.knowsController;
		copy.skin = this.skin;
		return copy;
	}

	public UUID id() {
		return this.id;
	}

	public String name() {
		return this.name;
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

	public boolean knowsController() {
		return this.knowsController;
	}

	/** How controllers behave for whoever plays with this profile: P1's settings until they change something. */
	public ControlSettings controls() {
		return this.controls != null ? this.controls : CouchConfig.get().controls;
	}
}
