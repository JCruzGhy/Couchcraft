package dev.couchcraft.compat.roughlyenoughitems;

import dev.couchcraft.compat.ContextCompat;
import dev.couchcraft.context.PlayerContext;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;

/** REI remembers the last inventory opened anywhere, even when the other player is the one looking up a recipe. */
public final class RecipeHistory implements ContextCompat {
	public static final class Pages {
		public @Nullable Screen previous;
		public @Nullable AbstractContainerScreen<?> container;
		public LinkedHashSet<?> recipes = new LinkedHashSet<>();
	}

	public interface Runtime {
		void couchcraft$savePages(Pages pages);

		void couchcraft$loadPages(Pages pages);
	}

	private final Runtime runtime;
	private final Map<PlayerContext, Pages> histories = new IdentityHashMap<>();

	public RecipeHistory(final Runtime runtime) {
		this.runtime = runtime;
	}

	@Override
	public void create(final PlayerContext context) {
		this.histories.put(context, new Pages());
	}

	@Override
	public void save(final PlayerContext context) {
		this.runtime.couchcraft$savePages(this.histories.computeIfAbsent(context, ignored -> new Pages()));
	}

	@Override
	public void load(final PlayerContext context) {
		this.runtime.couchcraft$loadPages(this.histories.get(context));
	}

	@Override
	public void destroy(final PlayerContext context) {
		this.histories.remove(context);
	}
}
