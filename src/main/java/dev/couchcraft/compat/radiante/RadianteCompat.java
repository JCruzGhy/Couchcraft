package dev.couchcraft.compat.radiante;

import com.mojang.logging.LogUtils;
import dev.couchcraft.compat.Compat;
import dev.couchcraft.compat.ContextCompat;
import dev.couchcraft.context.PlayerContext;
import java.lang.invoke.MethodHandleProxies;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import org.slf4j.Logger;

/**
 * Radiante keeps a lot from one frame to the next, and takes the view of a second player for the next frame of the first one. Our copy
 * of it, {@code JCruzGhy/Radiante}, can keep a view for each camera, and here it is told whose turn it is.
 * <p>
 * The original doesn't have {@code RadianteViews}. It is reached by name, so Couchcraft doesn't need either of them to compile.
 */
public final class RadianteCompat implements ContextCompat {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String VIEWS = "com.g2806.radiante.api.RadianteViews";
	/** The one the host has, which is always there. */
	private static final int MAIN = 0;

	private final Map<PlayerContext, Integer> guests = new IdentityHashMap<>();
	private final IntSupplier create;
	private final IntConsumer select;
	private final IntConsumer close;

	private RadianteCompat(final Class<?> views) throws ReflectiveOperationException {
		MethodHandles.Lookup lookup = MethodHandles.publicLookup();
		MethodType takesView = MethodType.methodType(void.class, int.class);
		this.create = MethodHandleProxies.asInterfaceInstance(IntSupplier.class, lookup.findStatic(views, "create", MethodType.methodType(int.class)));
		this.select = MethodHandleProxies.asInterfaceInstance(IntConsumer.class, lookup.findStatic(views, "select", takesView));
		this.close = MethodHandleProxies.asInterfaceInstance(IntConsumer.class, lookup.findStatic(views, "close", takesView));
	}

	/** Only called when Radiante is installed. */
	public static void register() {
		try {
			Compat.register(new RadianteCompat(Class.forName(VIEWS)));
			LOGGER.info("[Couchcraft] Radiante found: every player gets their own view");
		} catch (ReflectiveOperationException e) {
			LOGGER.warn("[Couchcraft] This Radiante draws for one player only. With guests it will be slow and mix their worlds: use the one at github.com/JCruzGhy/Radiante", e);
			Compat.register(new OriginalRadiante());
		}
	}

	@Override
	public void create(final PlayerContext context) {
		this.guests.put(context, this.create.getAsInt());
	}

	/** Radiante keeps everything by view, so there is nothing to take back. */
	@Override
	public void save(final PlayerContext context) {
	}

	@Override
	public void load(final PlayerContext context) {
		this.select.accept(this.guests.getOrDefault(context, MAIN));
	}

	@Override
	public void destroy(final PlayerContext context) {
		Integer view = this.guests.remove(context);
		if (view != null) {
			this.close.accept(view);
		}
	}
}
