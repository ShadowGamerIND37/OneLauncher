# SMP Essentials (client mod)

Unpacked from the uploaded `SMPEssentials.zip`, which contained only sources and
resources (`fabric.mod.json`, `smpessentials.mixins.json`, `assets/`, `licenses/`,
`pl/smpessentials/**`) and **no build script**. The build files here were added:

- `build.gradle` / `settings.gradle` / `gradle.properties` - Fabric Loom build.
  Sources are written against **intermediary** names (`class_*`, `method_*`), so the
  project uses `net.fabricmc:intermediary` mappings rather than Yarn.
- `pom.xml` - `mvn package` wrapper. Fabric mods cannot be built by Maven alone:
  Loom is what downloads/merges/remaps Minecraft, and `net.fabricmc:intermediary`
  on the Fabric maven is only the mapping file (its `1.21.11:v2` version string is
  also illegal in Maven). The POM therefore runs `gradle build` and collects the
  resulting mod jar into `target/`.

## Build

```bash
gradle build            # -> build/libs/smpessentials-1.0+1.21.11.jar
mvn package             # same jar -> target/smpessentials-1.0-1.21.11.jar
```

## Fixes applied to the decompiled sources

- `@At` was used as an array (`at = {@At(..)}`) on `@ModifyArg`, `@ModifyVariable`,
  `@ModifyConstant`, `@Redirect`, `@WrapOperation`, `@ModifyReturnValue` - only
  `@Inject`/`@ModifyExpressionValue` declare `At[]`, so these were annotation type
  errors. (30 sites)
- `@At(type = "INVOKE")` is not a member of `At` in this toolchain; use the default
  `value` element (matches `mods/tgclient-hud`).
- Mixin handlers casting `this`/`instanceof`/`==` on a type they do not extend
  (`(class_1657) this`, `this instanceof class_11403`, ...) - javac rejects it, so the
  receiver is cast through `Object` first.
- `KeyMappingMixin` invoked its own `@Shadow protected abstract method_1425()`; the
  access widener now widens `KeyMapping#method_1425` and the call goes through the
  target instance.
- `AppleSkinSync` called Fabric API's package-private codec registration helper; the
  access widener only applies to the Minecraft jar, so it is registered reflectively.
- Decompiler residue: raw `Iterable`/`Stream` foreaches, `Optional.orElse((Object)null)`
  casts, untyped lambda parameter in `ShulkerPreview`, raw enchantment `entry.getKey()`,
  `Objects.requireNonNull` before a method reference, a duplicated `method =` attribute
  and two duplicate `buttonHover` locals in `ModulesScreen`.
