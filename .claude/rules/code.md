---
paths:
  - "src/**"
---

# Code

What can be checked of the first part is in `config/checkstyle/checkstyle.xml`, and breaks the build.

- Tabs, `final` parameters, `this.` for instance members, a blank line after a block. Files end with one newline.
- Imports in alphabetical order, static ones first. No unused ones, and no full class names in the middle of the code.
- Comments and Javadoc say why, or what isn't obvious. They don't repeat the code.
- Names say what something is for. No duplicated logic, no dead code, no members kept just in case.
- `@Nullable` (jspecify) on whatever can be null.
- Log messages start with `[Couchcraft]`, or `[Couchcraft/dev]` in `src/dev`.

## Texts

- They go in `assets/couchcraft/lang/`, in every language, and are used with `Component.translatable`. Never in the code.
- Keys are `couchcraft.<group>.<name>`, next to the others of their group. A test fails if one is missing or unused.
- Fabric API is not required, so `Translations` loads them.

## Mixins

- Confirm every Minecraft, Sodium and Iris signature in source before writing one. Don't guess targets.
- Prefix members with `couchcraft$`. Prefer MixinExtras (`@WrapOperation`, `@ModifyExpressionValue`) to `@Redirect` and `@Overwrite`.
- Keep them thin: the logic goes in a normal class, which can be read and tested.
- Add the class to its mixin config.

## Other mods

- Couchcraft must work with none of them installed, Sodium and Iris included.
- Compat code only runs behind `FabricLoader.getInstance().isModLoaded(...)`. Its mixins have their own config,
  `couchcraft.compat.<mod id>.mixins.json`, with `CompatMixinPlugin`, which skips them when the mod is absent.
- What a mod keeps once for "the" player, in statics, goes in `SharedState` and needs no mixin, unless it is a constant: `@NotFinal`.
- Licenses: Sodium is Polyform Shield, so read it but never copy its code. Iris is LGPL-3.0. Couchcraft is MIT.
