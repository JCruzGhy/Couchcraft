# Couchcraft (fork of zortos293/Couchcraft)

Single-client split screen for Minecraft Java 26.4.1 on Fabric, with Vulkan or OpenGL, and with or without Sodium and Iris.

Read before changing code:

- `.claude/rules/` : how we work, structure, code and testing. Claude Code loads them by itself
- `docs/PORTING-26.4.1.md` : how Minecraft, Sodium, Iris and other mods work inside, and what that means for several players
- `docs/ESTADO.md` : what is left to do, what hasn't been tested and what was discarded
- `docs/CAMBIOS.md` : what was solved in each version, and how it was checked
- `docs/MODS.md` : the mods and packs that are played with, to install them again, and every other that was tried
- `docs/RADIANTE.md` : Radiante with two players, set aside: what was measured and what is left here

## Commands (Windows, run from the repo root)

- `./gradlew.bat build` : compile, both test tasks and the jar in `build/libs/`
- `./gradlew.bat test` : unit tests, and every core mixin applied to the real Minecraft classes
- `./gradlew.bat compatTest` : every mixin again with the supported mods installed (`compatMods` in `build.gradle`). Run it after changing
  any version in `gradle.properties`: a failure names the mixin and what it no longer finds
- `./gradlew.bat genSources` : decompiled Minecraft sources for reading signatures and Mixin targets
- `./gradlew.bat runClient -PcouchDev=Test` : scripted 1-4 player session with virtual SDL pads, captures PNGs to `run/automated/couchcraft-dev/`,
  closes the game and fails if a check did
- add `-PwithIris` to put Sodium 0.9.4 + Iris 1.12.5 on the dev client's classpath (versions in `gradle.properties`)
- add `-PwithSodium` for Sodium alone, and `-PcouchSuite=gameplay` (fixed-seed 4p arena, End/Nether, pad interactions, settings, stress),
  `-PcouchSuite=controllers` (profiles, chat, signs and controls, in a minute), `-PcouchSuite=menus` (inventories, recipe book, anvil,
  books and searches, in a minute), `-PcouchSuite=return` (quitting, Continue, P1 on controllers, settings, in a minute),
  `-PcouchSuite=profiles` (who opens a world, what each one finds, and leaving without closing it; always in a new world),
  `-PcouchSuite=crafting` (the crafting list), `-PcouchSuite=together` (skins, vibration, layouts, going to each other) or `-PcouchSuite=shaders` (every pack in
  `run/automated/shaderpacks/`) instead of the default session script; `-PcouchParts=blocks,options` plays only those parts of the
  gameplay one
- `-PcouchSuite=mods -PcouchParts=catalogue -PwithMods=handy` checks both creative inventories and the guest's REI recipes.
- `-PcouchSuite=mods -PwithMods=content` : two players with the mods of `config/mods/content.txt` (also `graphics` and `extras`; several with commas).
  Everything they add is found by the script itself. Parts: `menus`, `belongings`, `doing` (photographs, paintings, cooking, sailing, sounds, seasons, snow, pointing, goals,
  reviving, horses, pets, camp fires and places with a name), `creatures`, `worlds`, `maps` (both with Xaero's maps), `arms` (what P2 sees of their own while swimming, with P1 far away), `turning` (the sides of the view), `counting` (how many structures there are, in `COUNT` lines, which are in each other's way, in `CROSS`, and how far the next one is, in `NEAREST`; `-PcouchSide=6000` for a square of 6 km), `dungeons` (both visit the structures of When Dungeons Arise that `-PcouchVisit=keep_kayra,foundry` says, with `PERF` lines, and how long the game stops to make their maps, in `MAP`), `biomes` (how much of each dimension belongs to each mod, in `SHARE` lines), `horizon` and `keys`. The other lists are in
  `docs/COMBINACION.md`. Mods in `run/automated/mods/` are loaded too, so any other can be tried without changing the project, and data packs in `run/automated/datapacks/`
  go into the world
- `-PcouchSuite=radiante` : what ray tracing costs and how still it looks, with one player and with two, in `PERF` and `NOISE` lines. Needs Radiante and Fabric
  API in `run/automated/mods/`. Parts: `flux`, `pt` (with DLSS, if its files are in `run/automated/radiante/dlss/`), `flux_dlss`, `alone`, `alone_dlss`, `rain`, `switching`
  (settings changed with both playing), `room` (a dark room, still and after turning) `trees`, `trees_dlss` (leaves),
  `creatures` (what they wear, their light and shadows, together, apart and in another dimension) and `overlay` (the depth other
  mods draw against, to compare two versions bit by bit). `NOISE` comes with a map of where the picture trembles, `noise-*.png`. Leave the graphics card alone while it plays, or the numbers are worth nothing
- `-PcouchSuite=keyboard` presses the computer's own keys and moves its mouse, only on Windows: leave both alone for the minute it takes
- `-PcouchSuite=lan` waits for another game on the same computer, to start at the same time with `./gradlew.bat runClient -PcouchFriend`
- `-PcouchSuite=performance` measures two players among creatures and flying over new terrain, always the same, in a new world: compare the `PERF`
  lines of the log. With nothing else running, and with `-PcouchSize=3840x2160` for the size of a TV. Parts: `creatures`, `flying` and `village`
- `-PcouchSuite=endurance` has three guests join, change dimension and leave eight times, and checks that the memory settles
- `./gradlew.bat matrix` : the scripts with each graphics backend and set of mods that has to work, two games at a time. The long ones for
  four players (`session`, `gameplay` and `endurance`) are only played with `-PcouchPlayers=4`.
  Results, logs and captures go to `run/matrix/<date>/`. Only some rounds: `-Ponly=opengl,menus`, by parts of their names (`PlayMatrix`)
- `./gradlew.bat arisePack` : make the mod of When Dungeons Arise out of `run/packs/When Dungeons Arise 26.3.zip`, next to it. **Its buildings are All Rights Reserved:
  neither that file nor anything made from it may ever be in the repository or in a release**
- `./gradlew.bat deployToPrism` : copy the jar into `%APPDATA%/PrismLauncher/instances/26.4.1 A/minecraft/mods` (replaces older couchcraft
  jars, by mod ID and version). Another folder: `-PprismModsDir="..."`
- Scripted runs (`-PcouchDev`) use `run/automated/` instead of `run/` for all the paths below, including saves and configuration.
  They play in a window of 2560x1440, or of `-PcouchSize`.
- Backend for dev runs: `preferredGraphicsBackend:"vulkan"` or `"opengl"` in `run/options.txt`
- Iris in dev runs: shader packs go in `run/shaderpacks/`, selection in `run/config/iris.properties` (`enableShaders`, `shaderPack`)
