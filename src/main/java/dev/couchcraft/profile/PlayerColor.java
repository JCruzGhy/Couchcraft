package dev.couchcraft.profile;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** What tells someone apart on the screen: the line over their view, their cursor, their name and the light of their controller. */
public enum PlayerColor {
	YELLOW("couchcraft.color.yellow", 0xFFFFC400, PlayerColor.DARK),
	BLUE("couchcraft.color.blue", 0xFF2F5BFF, PlayerColor.LIGHT),
	RED("couchcraft.color.red", 0xFFE5372B, PlayerColor.LIGHT),
	GREEN("couchcraft.color.green", 0xFF16A05A, PlayerColor.LIGHT),
	PURPLE("couchcraft.color.purple", 0xFF9B45E0, PlayerColor.LIGHT),
	ORANGE("couchcraft.color.orange", 0xFFFF7A1A, PlayerColor.DARK),
	CYAN("couchcraft.color.cyan", 0xFF19C3D6, PlayerColor.DARK),
	PINK("couchcraft.color.pink", 0xFFFF6FB5, PlayerColor.DARK);

	private static final int DARK = 0xFF111111;
	private static final int LIGHT = 0xFFFFFFFF;

	private final String key;
	private final int argb;
	private final int ink;

	PlayerColor(final String key, final int argb, final int ink) {
		this.key = key;
		this.argb = argb;
		this.ink = ink;
	}

	public int argb() {
		return this.argb;
	}

	/** For text, which has no transparency. */
	public int rgb() {
		return this.argb & 0xFFFFFF;
	}

	/** What can be read on top of it. */
	public int ink() {
		return this.ink;
	}

	public Component label() {
		return Component.translatable(this.key).withColor(this.rgb());
	}

	/**
	 * A different one for each player: the one they want, unless somebody before them has it, or else one that nobody has.
	 *
	 * @param wanted null for whoever doesn't mind
	 */
	public static List<PlayerColor> share(final List<@Nullable PlayerColor> wanted) {
		Set<PlayerColor> free = EnumSet.allOf(PlayerColor.class);
		List<@Nullable PlayerColor> shared = new ArrayList<>();
		for (PlayerColor color : wanted) {
			shared.add(color != null && free.remove(color) ? color : null);
		}

		shared.replaceAll(color -> color != null ? color : takeFirst(free));
		return shared;
	}

	private static PlayerColor takeFirst(final Set<PlayerColor> free) {
		PlayerColor first = free.iterator().next();
		free.remove(first);
		return first;
	}
}
