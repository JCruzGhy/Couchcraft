package dev.couchcraft.compat;

import static java.lang.constant.ConstantDescs.CD_Object;
import static java.lang.constant.ConstantDescs.CD_int;
import static java.lang.constant.ConstantDescs.CD_void;
import static java.lang.constant.ConstantDescs.INIT_NAME;
import static java.lang.constant.ConstantDescs.MTD_void;

import java.lang.classfile.ClassFile;
import java.lang.classfile.CodeBuilder;
import java.lang.constant.ClassDesc;
import java.lang.constant.MethodTypeDesc;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Reads and writes the statics of one class, all at once. This runs hundreds of times in each frame with a hundred mods, and Java is slow with
 * a handle that it doesn't know beforehand. So a small class is written for each owner that does what its own code would do: it is hidden inside
 * it, which is what lets it reach what is private.
 */
public interface StaticFields {
	/** Puts what they hold in {@code values}, from {@code first} on. */
	void read(Object[] values, int first);

	/** Takes what they hold from there. */
	void write(Object[] values, int first);

	/** @param fields of {@code owner}, static and not final */
	static StaticFields of(final Class<?> owner, final List<Field> fields) throws ReflectiveOperationException {
		ClassDesc itself = ClassDesc.of(owner.getPackageName(), "CouchcraftStatics");
		MethodTypeDesc arguments = MethodTypeDesc.of(CD_void, CD_Object.arrayType(), CD_int);
		byte[] code = ClassFile.of().build(itself, type -> type
			.withFlags(ClassFile.ACC_FINAL | ClassFile.ACC_SYNTHETIC)
			.withInterfaceSymbols(describe(StaticFields.class))
			.withMethodBody(INIT_NAME, MTD_void, ClassFile.ACC_PUBLIC, method -> method.aload(0).invokespecial(CD_Object, INIT_NAME, MTD_void).return_())
			.withMethodBody("read", arguments, ClassFile.ACC_PUBLIC, method -> {
				for (int i = 0; i < fields.size(); i++) {
					Field field = fields.get(i);
					place(method, i).getstatic(describe(owner), field.getName(), describe(field.getType()));
					box(method, field.getType());
					method.aastore();
				}

				method.return_();
			})
			.withMethodBody("write", arguments, ClassFile.ACC_PUBLIC, method -> {
				for (int i = 0; i < fields.size(); i++) {
					Field field = fields.get(i);
					place(method, i).aaload();
					unbox(method, field.getType());
					method.putstatic(describe(owner), field.getName(), describe(field.getType()));
				}

				method.return_();
			}));
		MethodHandles.Lookup inside = MethodHandles.privateLookupIn(owner, MethodHandles.lookup());
		Constructor<?> hidden = inside.defineHiddenClass(code, false, MethodHandles.Lookup.ClassOption.NESTMATE).lookupClass().getDeclaredConstructor();
		hidden.setAccessible(true);
		return (StaticFields)hidden.newInstance();
	}

	private static CodeBuilder place(final CodeBuilder method, final int index) {
		return method.aload(1).iload(2).loadConstant(index).iadd();
	}

	private static void box(final CodeBuilder method, final Class<?> type) {
		if (type.isPrimitive()) {
			ClassDesc boxed = describe(MethodType.methodType(type).wrap().returnType());
			method.invokestatic(boxed, "valueOf", MethodTypeDesc.of(boxed, describe(type)));
		}
	}

	private static void unbox(final CodeBuilder method, final Class<?> type) {
		if (type.isPrimitive()) {
			ClassDesc boxed = describe(MethodType.methodType(type).wrap().returnType());
			method.checkcast(boxed).invokevirtual(boxed, type.getName() + "Value", MethodTypeDesc.of(describe(type)));
		} else {
			method.checkcast(describe(type));
		}
	}

	private static ClassDesc describe(final Class<?> type) {
		return type.describeConstable().orElseThrow();
	}
}
