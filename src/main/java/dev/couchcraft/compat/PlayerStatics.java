package dev.couchcraft.compat;

import dev.couchcraft.context.PlayerContext;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * For mods that keep what "the" player is doing in statics: every player gets their own copy, swapped with the rest of their state.
 * <p>
 * The fields are reached by reflection, so Couchcraft needs no compile-time dependency on the mods. They are resolved when the game
 * starts: a renamed one fails there, with a clear message, and not in the middle of a game.
 */
final class PlayerStatics implements ContextCompat {
	private final List<Static> statics = new ArrayList<>();
	private final Map<PlayerContext, Object[]> values = new IdentityHashMap<>();

	/** @param fresh what it holds for somebody who has just come in */
	private record Static(VarHandle field, Supplier<Object> fresh) {
	}

	/** Those that hold nothing for somebody who has just come in: null, zero or false. */
	PlayerStatics empty(final String className, final String... fieldNames) throws ReflectiveOperationException {
		for (String fieldName : fieldNames) {
			VarHandle field = find(className, fieldName);
			Object nothing = Array.get(Array.newInstance(field.varType(), 1), 0);
			this.statics.add(new Static(field, () -> nothing));
		}

		return this;
	}

	/** @param fresh what it holds for somebody who has just come in: a new object each time, if it can change inside */
	PlayerStatics fresh(final String className, final String fieldName, final Supplier<Object> fresh) throws ReflectiveOperationException {
		this.statics.add(new Static(find(className, fieldName), fresh));
		return this;
	}

	/** One that starts like that of whoever is live, for what the mod replaces instead of changing it inside. */
	PlayerStatics copied(final String className, final String fieldName) throws ReflectiveOperationException {
		VarHandle field = find(className, fieldName);
		this.statics.add(new Static(field, field::get));
		return this;
	}

	/** One that starts with the first of its kind, as idle as it gets. */
	PlayerStatics first(final String className, final String fieldName) throws ReflectiveOperationException {
		VarHandle field = find(className, fieldName);
		this.statics.add(new Static(field, () -> field.varType().getEnumConstants()[0]));
		return this;
	}

	/** Those that start with a new object of their own type. */
	PlayerStatics made(final String className, final String... fieldNames) throws ReflectiveOperationException {
		for (String fieldName : fieldNames) {
			VarHandle field = find(className, fieldName);
			Constructor<?> constructor = field.varType().getDeclaredConstructor();
			constructor.setAccessible(true);
			this.statics.add(new Static(field, () -> make(constructor)));
		}

		return this;
	}

	private static Object make(final Constructor<?> constructor) {
		try {
			return constructor.newInstance();
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Could not make another " + constructor.getDeclaringClass(), e);
		}
	}

	private static VarHandle find(final String className, final String fieldName) throws ReflectiveOperationException {
		// Not initialized here: the class may read the mod's settings, which may not be loaded yet.
		Class<?> owner = Class.forName(className, false, PlayerStatics.class.getClassLoader());
		Field field = owner.getDeclaredField(fieldName);
		if (Modifier.isFinal(field.getModifiers())) {
			throw new IllegalAccessException(field + " is final: its class needs a mixin with @NotFinal");
		}

		return MethodHandles.privateLookupIn(owner, MethodHandles.lookup()).findStaticVarHandle(owner, fieldName, field.getType());
	}

	@Override
	public void create(final PlayerContext context) {
		this.values.put(context, this.statics.stream().map(field -> field.fresh.get()).toArray());
	}

	@Override
	public void save(final PlayerContext context) {
		// P1's are the mod's own, taken the first time P1 stops being live.
		Object[] saved = this.values.computeIfAbsent(context, ignored -> new Object[this.statics.size()]);
		for (int i = 0; i < saved.length; i++) {
			saved[i] = this.statics.get(i).field.get();
		}
	}

	@Override
	public void load(final PlayerContext context) {
		Object[] saved = this.values.get(context);
		if (saved != null) {
			for (int i = 0; i < saved.length; i++) {
				this.statics.get(i).field.set(saved[i]);
			}
		}
	}

	@Override
	public void destroy(final PlayerContext context) {
		this.values.remove(context);
	}
}
