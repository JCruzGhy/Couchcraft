package dev.couchcraft.dev;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

/** What mods keep to themselves, for the checks: Couchcraft isn't compiled with them. What is static belongs to whoever is live. */
final class InsideMods {
	private InsideMods() {
	}

	/** One of {@code target}, or a static one if it is a class. */
	static @Nullable Object field(final Object target, final String name) {
		try {
			for (Class<?> type : typesOf(target).toList()) {
				for (Field field : type.getDeclaredFields()) {
					if (field.getName().equals(name)) {
						field.setAccessible(true);
						return field.get(target);
					}
				}
			}
		} catch (IllegalAccessException e) {
			throw new IllegalStateException("Could not read " + name + " of " + target, e);
		}

		throw new IllegalStateException("No " + name + " in " + target);
	}

	/** Calls one of {@code target}, or a static one if it is a class. */
	static @Nullable Object call(final Object target, final String name, final Object... arguments) {
		try {
			Method method = typesOf(target)
				.flatMap(type -> Stream.of(type.getDeclaredMethods()))
				.filter(candidate -> candidate.getName().equals(name) && candidate.getParameterCount() == arguments.length)
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("No " + name + " in " + target));
			method.setAccessible(true);
			return method.invoke(target, arguments);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Could not call " + name + " of " + target, e);
		}
	}

	private static Stream<Class<?>> typesOf(final Object target) {
		Class<?> first = target instanceof Class<?> type ? type : target.getClass();
		return Stream.<Class<?>>iterate(first, type -> type != null, Class::getSuperclass);
	}

	static Class<?> type(final String className) {
		try {
			return Class.forName(className);
		} catch (ClassNotFoundException e) {
			throw new IllegalStateException(e);
		}
	}
}
