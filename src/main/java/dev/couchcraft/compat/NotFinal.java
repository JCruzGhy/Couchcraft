package dev.couchcraft.compat;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** On a mixin: the static fields of its targets stop being final, so that {@link PlayerStatics} can swap them. {@link CompatMixinPlugin} does it. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.CLASS)
public @interface NotFinal {
}
