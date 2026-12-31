package dev.couchcraft.compat;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class StaticFieldsTest {
	/** One of each kind that there is, reached by nobody else. */
	private static final class Mod {
		private static boolean flag = true;
		private static byte small = 1;
		private static short few = 2;
		private static char letter = 'c';
		private static int number = 4;
		private static long many = 5L;
		private static float part = 6.5F;
		private static double exact = 7.25;
		private static String text = "text";
		private static int[] list = {8};
		private static Secret secret = Secret.ONE;
		private static Supplier<String> maker = () -> "made";
	}

	private enum Secret {
		ONE, OTHER
	}

	private static final class Other {
		private static int number = 40;
	}

	@Test
	void whatOnePlayerLeavesIsThereWhenTheyComeBack() throws ReflectiveOperationException {
		StaticFields fields = StaticFields.of(Mod.class, fieldsOf(Mod.class));
		Object[] first = new Object[fieldsOf(Mod.class).size()];
		fields.read(first, 0);
		assertArrayEquals(new Object[]{true, (byte)1, (short)2, 'c', 4, 5L, 6.5F, 7.25, "text", Mod.list, Secret.ONE, Mod.maker}, first);
		Object[] second = {false, (byte)-1, (short)-2, 'z', -4, -5L, -6.5F, -7.25, null, null, Secret.OTHER, null};
		fields.write(second, 0);
		assertEquals(-4, Mod.number);
		assertEquals(Secret.OTHER, Mod.secret);
		Object[] read = new Object[second.length];
		fields.read(read, 0);
		assertArrayEquals(second, read);
		fields.write(first, 0);
		assertEquals("made", Mod.maker.get());
	}

	@Test
	void eachClassHasItsPlaceAmongTheOthers() throws ReflectiveOperationException {
		Object[] values = {"before", null, "after"};
		StaticFields.of(Other.class, fieldsOf(Other.class)).read(values, 1);
		assertArrayEquals(new Object[]{"before", 40, "after"}, values);
	}

	private static List<Field> fieldsOf(final Class<?> owner) {
		return Arrays.stream(owner.getDeclaredFields()).filter(field -> Modifier.isStatic(field.getModifiers()) && !field.isSynthetic()).toList();
	}
}
