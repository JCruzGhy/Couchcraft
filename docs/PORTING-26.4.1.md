# Inside Minecraft 26.4.1, Sodium and Iris

What had to be found out to play several players in one client, and what must be respected when changing it. Confirm every signature against
the decompiled sources: a version can move them.

## Toolchain

- Minecraft comes unobfuscated: the plugin is `net.fabricmc.fabric-loom`, with no mappings, and the dependencies on mods are plain `compileOnly` and
  `runtimeOnly`. The versions are in `gradle.properties`.
- Gradle needs a JDK 25, not a JRE like the one Prism brings.
- `genSources` leaves Minecraft's sources in `~/.gradle/caches/fabric-loom/`. Unzipped in `.gradle/mcsrc/`, which Git ignores, they can be searched.
- To read a mod, decompile its jar with the Vineflower that Loom downloads: `java -jar vineflower-1.12.0.jar -dgs=1 <mod.jar> <outdir>`.

## Minecraft 26.4.1

### What changed from 26.3

Only these reached Couchcraft:

- `Gui#update(DeltaTracker)`: `MinecraftMixin` target and the guest's call in `couchcraft$extractEveryPlayer`.
- `MouseHandler#xpos()/ypos()` removed (fields `xpos`/`ypos` still exist, private): new `access.MouseHandlerAccessor`, used by `MenuControls`.
- `KeyEvent` record gained a `boolean repeat` component.
- `Connection#initiateServerboundPlayConnection(ServerConnectionDetails, ClientLoginPacketListener)`; build the details with
  `ServerConnectionDetails.local(socketAddress)` exactly like `Minecraft#doWorldLoad`.
- **Vanilla fixed the GL blit bug**: `GlCommandEncoder#copyTextureToTexture` now passes end coordinates (`sourceX + width`, ...) to
  `DirectStateAccess#blitFrameBuffers`. `GlCommandEncoderMixin` would have added the offsets twice, so it was deleted.
- **Silent change, no compile error**: `com.mojang.blaze3d.audio.Listener#setTransform` now only stores the transform; the new
  `update()` makes the `alListener` calls, and vanilla's `SoundEngine#updateSource` calls both. `SoundEngineMixin` parked the listener
  with `setTransform` alone, so in split screen OpenAL kept the host's pre-split position while sounds were placed around the origin:
  everything but music (relative) went silent. It now calls `update()` too. The injection targets still matched, so
  when porting, also diff the bodies of methods a Mixin replaces or cancels.

### Backend orientation (why Compositor needs no Vulkan special case)

- GL: `GlDevice` calls `glClipControl(GL_LOWER_LEFT, GL_ZERO_TO_ONE)`, so NDC y=-1 lands in memory row 0.
- Vulkan: `VulkanRenderPass#setViewport` uses a positive height (no flip), so NDC y=-1 also lands in memory row 0.
- So texture memory is laid out the same on both backends (row 0 = bottom of the picture). `VulkanGpuSurface#blitFromTexture` flips Y
  when presenting (`dstOffsets` run `copyHeight -> 0`), and `VulkanCommandEncoder#copyTextureToTexture` is a plain `vkCmdCopyImage` in memory
  coordinates, like GL's blit. Compositor's bottom-left math is therefore correct on both; confirmed with captures on both backends.

### Vanilla state that is shared between players by default (found by the gameplay suite)

- **Post chains.** `ShaderManager.PostChainCache` keeps one `PostChain` per id for the whole client. `LevelRenderer` (entity outline,
  when a glowing entity is visible), `GameRenderer#processBlurEffect` (menu blur) and `GameRenderer#preparePostEffects` (spectator
  effects) all fetch from it, so every player ran the same `PostPass` objects. Each pass writes its `SamplerInfo` uniform into a
  `MappableRingBuffer` (3 buffers, one fence each) and calls `rotate()` after every run, which creates a fence for the submit being
  recorded. On the fourth run in one frame, `currentBuffer()` waits on a fence from the current submit, and both
  `VulkanCommandEncoder#awaitSubmitCompletion` and `GlCommandEncoder#awaitSubmit` throw "Cannot wait on a fence for the current
  submit". So four players looking at a glowing mob crashed, as would four pause menus with blur. Persistent post targets
  (`PostChain#persistentTargets`) and `closePersistentTargets()` were shared too. Fix: `PostChainCacheMixin` (targets
  `ShaderManager$PostChainCache`) loads a guest's chains from the same configs into `PlayerContext#postChains`; they are closed with the
  cache on a resource reload (`ShaderManager#apply` closes the old cache) and when the guest leaves.
- The other ring buffers are per instance and rotate once per frame per instance: `Lightmap` and `FogRenderer` (per `GameRenderer`),
  `CloudRenderer` and `SkyRenderer` (per `LevelRenderer`). `RenderSystem`'s `DynamicGpuData` is global but grows, and rotates once per
  frame in `endFrame`.
- **Terrain sampler.** `LevelRenderer#chunkLayerSampler` is per renderer and recreated when
  `levelRenderState.shouldResetChunkLayerSampler` is set by `LevelExtractor#resetSampler()`. The options callbacks for texture filtering
  and anisotropy (and Sodium's pixel filtering mode) call it on the live extractor only. Sodium samples terrain through it
  (`sodium$getTerrainSampler`). Fix: `LevelExtractorMixin` broadcasts it like `allChanged()`.
- **Client options.** `Options#save()` ends with `broadcastOptions()`, which sends `ClientInformation` (render distance, language, chat
  visibility, skin parts, main hand, particles) on `minecraft.player`'s connection only. The server caps each player's chunk radius
  at the distance that player asked for (`ChunkMap#getPlayerViewDistance` = `clamp(requestedViewDistance, 2, serverViewDistance)`).
  So in split screen a render distance change reached only the player whose scope saved the options. Fix: `OptionsMixin` sends them
  for every player.
- **Ticking sounds.** `Minecraft#updateLevelInEngines` stops every sound when the level changes, which `MinecraftMixin` prevents, so
  that the others go on hearing theirs. But a `TickableSoundInstance` (a minecart, the loop under water, a biome) only ends when
  its entity is removed, and nothing removes the entities of a level that is dropped. `SoundEngine#tickingSounds` kept each of them, with
  their whole `ClientLevel` (47 MB at render distance 12) and its engines, and a guest who left under water left the water sounding. And
  when P1 travelled, the guests lost theirs. Fix: while the screen is split nobody stops everything. `SoundRouter#endLeftBehind` ends each
  sound when nobody is left in the worlds it is in. If its world is gone but a copy of it is in another one, that copy takes over.
- Already per player and fine: the camera (`gameRenderer.mainCamera()`), the `Gui` (so the screen, chat, toasts, boss bars, titles),
  `LevelLoadTracker` (one per guest connection; the respawn `LevelLoadingScreen` opens in the guest's `Gui`).

### Vanilla facts the dev suites depend on

- The guest LAN players get the server's movement checks, the host doesn't (`isSingleplayerOwner`). A frame stall right as a
  guest falls can log "Player moved too quickly" (seen twice, after a guest joined and while falling into the End portal). Harmless,
  same as a LAN player.
- `LevelLoadTracker`: after a respawn or dimension change the player waits up to 30 s (`CLIENT_WAIT_TIMEOUT_MS`) for their own section
  to compile; `ClientPacketListener#hasClientLoaded()` turns true when it has. A spectator is ready at once. The respawn
  `LevelLoadingScreen` opens in that player's `Gui`.
- Spectator to creative keeps `abilities.flying`, so a player put back in creative after spectating hangs in the air instead of falling.
- The End's obsidian pillars sit on a circle of radius 42 around (0, 0), one on the +X axis: (40, 80, 0) is inside a pillar (black
  view, no hand). The suites use (15.5, 80, 25.5).
- `/tp ... facing <pos>` turns the player's feet to the point unless the command runs `anchored eyes`.
- `/summon` loads the NBT before moving the entity, so an item frame or painting with `block_pos` but no `Pos` is compared against
  (0, 0, 0) and logs "Block-attached entity at invalid position".
- In creative an empty map stays in hand when used; the filled map goes to another slot.
- Holding use longer than `rightClickDelay` (4 ticks) repeats it. At a low frame rate a short scripted trigger press can place two blocks.
- 26.4 SNBT: block states are plain strings (`block_state:"minecraft:diamond_block"`); game rules are snake_case (`advance_time`,
  `spawn_mobs`, ...).
- `GameRenderer.END_OF_FRAME_POST_EFFECT` (`minecraft:end_of_frame`) doesn't exist in vanilla resources: "Requested post effect does not
  exist" once per `GameRenderer` and per reload is noise.
- `FramerateLimitTracker` drops to 30 fps after 60 s and 10 fps after 10 min without input. Couchcraft counts pad input, but idle
  virtual pads don't make any, so the matrix sets `inactivityFpsLimit:"minimized"`.
- SDL virtual gamepads take the full axis range for triggers: minimum is released and 0 reads as half pulled (`VirtualPad#trigger`).
  Real pads report 0..32767.

## How Couchcraft works (what the compat work must respect)

- `PlayerContext` holds everything vanilla keeps as "the" player on the `Minecraft` singleton. Guests get their own `GameRenderer`,
  `LevelRenderer`, `LevelExtractor`, `ParticleEngine`, `Gui`, `MouseHandler`; `loadInto`/`saveFrom` swap them onto the singleton
  (`MinecraftAccessor` setters) for each player's tick/extract/render.
- `VirtualWindow` + `WindowMixin` make `Window` report the active player's viewport size, so render targets, camera aspect and GUI scale
  are per player without touching the real window.
- `Compositor` copies each player's `mainRenderTarget` color texture into one window-sized `TextureTarget` with
  `CommandEncoder.copyTextureToTexture`, assuming a bottom-left origin on every backend. Vanilla then presents it.
- `LevelExtractorMixin` broadcasts "rebuild all chunks" and "rebuild the terrain sampler" to every player's extractor.
- `PostChainCacheMixin` gives each guest their own post chains (entity outline, blur, spectator effects), and `OptionsMixin` sends
  changed options on every player's connection.
- Each guest is a real player on the integrated server via a local connection (`net/`, the login/handshake mixins).
- Mod compat lives in `compat/<mod id>/` with its own `couchcraft.compat.<mod id>.mixins.json`; `CompatMixinPlugin` applies a config
  only when that mod is installed. Mixins into Iris and Distant Horizons compile against the mod
  (`compileOnly`), and the rest use string targets. The configs are `required`: a future version that doesn't fit stops the game at launch instead of drawing wrong.

## Who owns a world, and changing it while it is open

- `level.dat` says who opened the world last (`singleplayer_uuid`). `PlayerList#loadPlayerData` gives **that** player's things to whoever opens it
  next, because vanilla takes them for the same person with another account. With several people opening the same world, each would get what
  the one before had. `SavedOwner` lets only the Minecraft account inherit, wherever it plays, and never writes another owner
  down. So the world can still be opened without Couchcraft, and a profile only ever loads what is under its own ID.
- If the account inherits things from another owner and is saved, `PrimaryLevelData#singlePlayerUUID`, which is final, has to change in memory
  too. Vanilla never needs to: its owner comes in only once for each time a world is open. Here the account can come in as a guest, leave and come back.
- The server recognises its owner **by name** (`IntegratedServer#isSingleplayerOwner`), from the profile it is given in its constructor. The
  name and the ID that P1 says when coming in (`Minecraft#doWorldLoad`) have to be the same.
- When the owner's connection closes, `ServerCommonPacketListenerImpl#onDisconnect` stops the server. `HostRelay` takes the owner away first
  (`setSingleplayerProfile(null)`), and only gives the server the new one when both players are out: with them still in, the guest
  who takes over would stop it by leaving, or `IntegratedPlayerList#canPlayerLogin` would not let them back in.
- P1 leaves with `Minecraft#clearClientLevel`, which is what vanilla uses to go back to the configuration phase: unlike `disconnect`, it leaves
  the server alone. Closing the old connection must not reach `onDisconnect` on the client, which would end the game, so it is
  marked as one that is nobody's (`Guests#abandon`).
- `ClientPacketListener#close` is where mods free what they keep for each connection, like the textures of a minimap, so it is called for
  whoever leaves, guests included. Distant Horizons takes it for the end of the world and stops its threads, and the next chunk to arrive
  ended the game: `compat/distanthorizons` skips that while the world stays open for others.
- Chat is only signed if the profile is the account's (`ClientPacketListener#setKeyPair`), so another profile hosting on LAN sends no keys.

## Sodium 0.9.4 internals that matter

- **World renderer is per `LevelRenderer`.** `mixin.core.render.world.LevelRendererMixin` creates a `SodiumWorldRenderer` in
  `LevelRenderer.<init>` and stores it in a `@Unique` field (`LevelRendererExtension#sodium$getWorldRenderer`). Every guest's
  `LevelRenderer` therefore gets its own Sodium renderer: own `RenderSectionManager` (section tree, occlusion culler, render lists,
  translucency sorting), own `UniformBufferManager`, own `ChunkBuilder`. Nothing per-camera is static.
- **Lookups go through the singleton.** `SodiumWorldRenderer.instance()` reads `Minecraft.getInstance().levelRenderer`, and Sodium's
  `LevelExtractorMixin` re-resolves its renderer from the singleton on every call (`checkRenderer()` in `extract`, `setLevel`,
  `setBlocksDirty`, `setSectionDirty`, `setBlockDirty`, `setSectionDirtyWithNeighbors`, `sectionStatistics`, `countRenderedSections`),
  ignoring the extractor's own `levelRenderer` field. So a `LevelExtractor` method called while another player is live would hit the
  wrong Sodium renderer. Couchcraft already scopes every path that reaches them (packets via `PacketProcessorMixin`, `ClientLevel#update`
  per player, `setLevel` inside `Couch.enter`), so no fix was needed; keep it that way when adding code that touches another player's level.
- **Culling** runs in `LevelExtractor#extract` (inject before `SectionOcclusionGraph#consumeFrustumUpdate`), using the frustum, fog
  (`FogStorage` on that `GameRenderer`'s `FogRenderer`) and projection (`GameRendererStorage`, captured per `GameRenderer` in
  `renderLevel`). All per player because each guest has its own `GameRenderer`/`LevelExtractor`.
- **Chunk data** comes from `ChunkTrackerHolder.get(level)`, per `ClientLevel`. Guests have their own `ClientLevel` (own connection),
  so the event queue isn't shared.
- **Teardown**: `LevelExtractor#setLevel(null)` -> `SodiumWorldRenderer#setLevel(null)` destroys the section manager and stops its builder
  threads. Couchcraft calls that in `Guests#remove` before `PlayerContext#destroy`, so nothing leaks when a guest leaves.
- `LevelRenderer#endFrame` -> `SodiumWorldRenderer#endFrame` (uniform ring buffer). Couchcraft's `couchcraft$endFrameEveryPlayer`
  already calls it for each guest.
- Sodium's video settings call `client.levelExtractor.allChanged()`, which Couchcraft's `LevelExtractorMixin` broadcasts to every player.
- **Cost**: each `ChunkBuilder` starts `clamp(max(cores/3, cores-6), 1, 10)` low-priority threads (or the "Chunk Builder Threads" option),
  so 4 players run up to 4x that many. Vanilla shares one background executor.
- Statics that exist are shared caches/config (`SodiumTerrainPipelines.programs`, options, `FrameTimeStatistics`, `Entity.setViewScale`
  from options): same value for every player.

Result: Sodium needs no compat code. Verified with `-PwithIris` (shaders off) on Vulkan and OpenGL: each viewport renders its own terrain,
and the static quadrants are pixel-identical between captures 0.4 s apart (no flicker).

## Iris 1.12.5 internals that matter

Compat code: `dev.couchcraft.compat` (`Compat` dispatches per-context hooks; `CompatMixinPlugin` skips a compat Mixin when the mod in its
package name, `compat.<modid>.mixin`, isn't loaded) and `compat.iris`, Mixin config `couchcraft.compat.iris.mixins.json`.

- **One static pipeline manager.** `Iris.pipelineManager` (private static) holds `pipelinesPerDimension`; `preparePipeline(dim)` builds
  lazily (from `MixinLevelRenderer` at the head of `LevelRenderer.render`, on dimension change, after a reload). A pipeline owns render
  targets resized to the live main render target in `beginLevelRendering`, the shadow map and `ShadowRenderer`, custom textures,
  previous-frame trackers (`MatrixUniforms.Previous`, `CameraPositionTracker`) and on Vulkan a `VulkanPackResources` with its own sampler
  heap. Shared, every player resized and overwrote the others' targets each frame (garbage and black regions in the captures).
  Fix: `IrisCompat` gives each `PlayerContext` its own `PipelineManager`, swapped onto the static in `loadInto`/`saveFrom`
  (`IrisAccessor`: static accessor + invoker for `Iris.createPipeline`, the factory Iris itself uses).
- **`Iris.lastDimension`** (public static) decides when the live manager's pipelines are thrown away:
  `MixinMinecraft_PipelineManagement.iris$resetPipeline` at the head of `updateLevelInEngines` destroys them all if the current dimension
  differs; `setLevel`/`clearClientLevel` update it. Shared, one player entering the Nether destroyed everyone's pipelines (the guest hung
  on "Loading terrain", the host went black). Swapped per player together with the manager.
- **Building a `PipelineManager` has a global side effect.** Its field initializer creates a `VanillaRenderingPipeline`, whose constructor
  writes vanilla values into `WorldRenderingSettings.INSTANCE` (chunk vertex format `COMPACT`, empty block IDs, AO 1.0). Iris's
  `MixinRenderSectionManager` reads that vertex format when Sodium builds a `RenderSectionManager`, so the next guest's Sodium renderer got
  the compact format; `SodiumTerrainPipelines.programs` is keyed by vertex type, so Sodium made a new `RenderPipeline`, Iris registered it
  (`IrisPipelines.registerPipeline` bumps a version), and the live pipeline patched its shadow terrain program against a format with no
  Iris attributes. Iris's fallback for a missing `iris_Normal` emits `const uint iris_Normal = uint(0, 0, 1);`, which doesn't compile:
  crash in `shadow_sodium_terrain_solid.vsh`. `VanillaRenderingPipelineMixin` sends those writes to a throwaway while Couchcraft builds a
  manager. Found by setting `enableDebugOptions=true` in `config/iris.properties`, which dumps every patched shader to `patched_shaders/`.
- **`WorldRenderingSettings` stays global**: chunk meshing reads it on builder threads, so it can't be swapped per player. Every player
  runs the same pack, so the values agree. Known limit: a pack whose per-dimension programs set different `ambientOcclusionLevel`,
  `separateAo` or `voxelizeLightBlocks` meshes everyone's chunks with the settings of the most recently built pipeline.
- **Rebuild flag.** `WorldRenderingSettings` setters flag `reloadRequired` (only the two pipeline types call them); `preparePipeline`
  rebuilds all chunks after building a pipeline if the flag is set and is the only place that clears it. A pipeline's first
  `beginLevelRendering` sets the block IDs and calls `levelExtractor.allChanged()` unconditionally. Through Couchcraft's broadcast, every
  guest's first shader frame rebuilt every player's chunks twice. `PipelineManagerMixin` and `IrisRenderingPipelineMixin` start a guest
  from a clear flag and only rebuild when the guest's pipeline really changed something.
- **Frame uniforms**: `SystemTimeUniforms.COUNTER`/`TIMER` are static, advanced at the head of `GameRenderer.render` (Iris
  `MixinGameRenderer.iris$startFrame`, so once per player) and reset by `preparePipeline` whenever a pipeline is built.
  `SystemTimeUniformsMixin` ignores both while a guest is live, so `frameCounter`/`frameTime` advance once per real frame.
- **Reloads**: `Iris.reload()` and the shader toggle go through private static `Iris.destroyEverything()`, which only sees the live
  manager. `IrisMixin` destroys the other players' pipelines too; each player rebuilds on their next frame.
- Global but harmless with sequential per-player rendering: `CapturedRenderingState.INSTANCE` (rewritten at the start of every
  `LevelRenderer.render`), `ShadowRenderer` statics (`MODELVIEW`, `PROJECTION`, `FRUSTUM`, `ACTIVE`, ...; set by each player's own shadow
  pass before their later passes read them), `HandRenderer.INSTANCE`, `PBRTextureManager.INSTANCE`, `TextureTracker`. Iris's Sodium shadow
  render lists hang off each `RenderSectionManager`, so they're per player.
- **Caches of one player.** Changing dimension throws the pipeline away and builds the one for the new dimension, on the render thread. The
  slow part is translating the pack's GLSL, which `TransformPatcher`, `VulkanShaderPatcher` and `WorldShaderTransformer` keep in caches of 256
  and 400. Complementary in three dimensions doesn't fit, so everything was translated again each time somebody travelled, and everybody's
  picture stopped for over a second. `ShaderCachesMixin` makes them four times as big: with two players travelling at once on Vulkan, the
  longest frame goes from 2.1 s to 0.18 s, and on OpenGL from 0.64 s to 0.14 s. The first time in each dimension still takes some seconds, because there is nothing to reuse yet.
- **Compile cost per player**: on Vulkan the `VulkanShaderCache` belongs to the render backend and caches SPIR-V by source hash, and
  compiles run on a thread pool, so a second player's pipeline is cheap. On OpenGL each player's pipeline compiles its programs on the
  render thread: a few seconds of freeze (up to ~12 s observed with Complementary on AMD) when a player joins or changes dimension.
- Harmless log noise from Complementary r5.10.1: "block ID map entry for block.10104: stone_slab has no property variant".
- A pack that fails to build for one dimension: the player there gets vanilla rendering and Iris's error message, everyone else keeps the pack.
  Their chunks stay meshed in the pack's vertex format, which is global in Iris. It is Sodium's format with attributes appended, so
  `SodiumTerrainPipelinesMixin` only has to declare the real vertex size. With a pack that uses separate AO, their terrain has no AO.

Verified with Complementary Reimagined r5.10.1 on Vulkan and OpenGL: each viewport has its own shading, shadows, sky and fog, the Nether
guest gets the Nether pipeline while the others keep the Overworld, and a guest joining causes no chunk rebuild for the others.

### A texture taken for one that is gone (2026-12-31)

With Vulkan, Iris 1.12.5 keeps the textures of a pack in descriptor sets of its own (`VulkanSamplerHeap`), three of them, by turns of submission. `Frame.write` skips a descriptor equal to the last one written in its place, and
views are compared by handle. Minecraft destroys views inside `VulkanCommandEncoder.submit`, two submissions after they are closed, and the driver gives their handles to new ones. A new view with the handle of an old one is
skipped, and the graphics card goes on reading the old image. `VulkanRenderPassCache`, next to it, does drop its framebuffers when a view is destroyed.

`VulkanSamplerHeapFrameMixin` forgets everything at the start of each submission. By then nothing uses that set, and every program asks for all its textures again when it is bound, so only what was going to be skipped is written.

What it could explain: entering a world with the whole combination ended 6 times in 58 in `VK_ERROR_DEVICE_LOST` or "6s timeout reached when waiting for VK semaphore", in the first frames, when the pipeline and its targets are destroyed
and made again. Two of the timeouts stopped at the same mark, the end of the terrain, with the graphics card idle.

**The first one with a stack** came the same day at 17:07, also on entering a world with every mod: an access violation inside `nvoglv64.dll`, in `vkCmdPipelineBarrier2KHR`. It was called by `VulkanSynchronization.sync`, from
`MixinVulkanCommandEncoder#iris$syncImageCopy` and `RenderTargets.copyPreTranslucentDepth`. That call only takes a memory barrier, so what was broken is the command buffer it was being written into, by something recorded before it in that frame. Iris's
`VulkanSamplerHeap.close` was looked at too, and it does wait for the graphics card. The report is `run/completo-measures/freezes/hs_err_pid23872.log`.

**It is not the cause, or not the only one.** On 2026-12-31 at 16:56 a game with this change lost the graphics card on entering a world, one second after Iris made its atlases, as always. It was one of some 37 with every mod since the
computer was restarted. Another game had been killed while it loaded, a minute and a half before. The driver logged `nvlddmkm` 153, as it did the other times. Before that, counted while entering a world: 33,700 views made in ten seconds, 3,800 of them with the handle of one that was gone, 72,000 writes skipped, and none of those by mistake. That game
went well, and so did the other six that were watched. The validation layers, with synchronization too, only complain of Minecraft's own checkpoint marks. They would not show this one: they give each view a handle of its own.

## Other mods that assume one player

Xaero's mods and JourneyMap are All Rights Reserved: only their signatures, and which methods and fields each method uses, were read, with `javap`, to place the Mixins.

- **XaeroLib ends its GPU frame per extract.** `MixinGameRendererFabric` injects at the tail of `GameRenderer#extract` and calls
  `ClientEvents#onPostRenderTick`, which rotates the `DynamicGpuDataStorageMapped` behind each `CustomUniform`, clears its immediate
  buffers and ends its `StagedVertexBuffer` frames. Couchcraft extracts once per player, so three players rotated the uniforms'
  three-slot ring all the way round within one submit, and the minimap's next uniform write waited on a current-submit fence (the same
  crash as the shared post chains). Fix: `compat/xaerolib` cancels `onPostRenderTick` for guests; the primary extracts first, so the
  frame ends once, before any player renders.
- **Xaero's Minimap closes the other connection's session.** Sessions are per `ClientPacketListener` (`HudSession#getForPlayer` reads
  `LocalPlayer.connection`), but `XaeroMinimapCore#onPlayNetHandler`, run at each login, closes the static `currentSession` first
  ("Previous hud session still active. Probably using MenuMobs. Forcing it to end..."). A guest joining closed the primary's session,
  chunk textures included, and the primary's minimap then wrote into a closed texture. Fix: `compat/xaerominimap` skips that first
  `cleanupCurrentSession()` with more than one player, also when P1's place changes hands, so every player keeps their own minimap session; each still closes with its own
  connection. Each viewport then shows its own minimap, position and dimension. (The log line still appears; it comes before the
  skipped call.)
- **JourneyMap maps for one player.** Its client tick (`StateTickHandler#onClientTick`, on Fabric's END_CLIENT_TICK, which Couchcraft
  fires per player) runs `MappingMonitorTask`, which stops and restarts mapping whenever the player's dimension differs from the last
  one it saw. With players in three dimensions that ran several times per frame, each time closing its chunk cache files (with an
  fsync) and reloading its config files: 2-3 s frames, found with `jstack` during the run. Its minimap is one instance too, so guests
  saw the host's coordinates and the last ticked player's biome. Fix: `compat/journeymap` skips the tick and the minimap
  (`HudOverlayHandler#onRenderOverlay`) for guests, so JourneyMap maps and shows player 1 only; the three-dimension phase went from
  0.6 to 84 fps. Open: its map tasks run on its own executor, and the bytecode shows them reading `Minecraft.level`
  (`BaseMapTask#performTask`, null checks) and `Minecraft.player` (`MapPlayerTask#isTaskObsolete`) there, which can be a guest at
  that instant. Not seen to put a guest's chunks into the host's map, but not ruled out either.
- **Fabric API knows one connection on its way in.** `ClientNetworkingImpl.currentConfigurationAddon` is static, and whoever finishes sets it to
  null. With two guests logging in at once, the other gets a `NullPointerException` in "c:register" and is thrown out. It takes a
  coincidence of milliseconds. Fix: `Guests#nextIn` lets the next one in when the one before is in the world. Whoever waits has their profile taken already.
- **Dynamic Crosshair shares one crosshair.** (9.16, LGPL-3.0.) `CrosshairHandler#tick`, on END_CLIENT_TICK, decides whether to
  show the crosshair and which one, and keeps that in statics (`shouldShowCrosshair`, `activeCrosshair`, `forceShowCrosshair`,
  `crosshairVisibleFor`, `state`) that its `Hud#extractCrosshair` Mixin reads. `checkShowCrosshair` also drops its cached `State`
  and hides the crosshair whenever that state belongs to another player than `Minecraft.player`. Ticked once per player, every
  viewport drew the last ticked player's result. Fix: `compat/dynamiccrosshair` (a `ContextCompat`, no Mixin) swaps a per-player
  copy of those statics through VarHandles; `defaultCrosshair` (the configured style) stays shared. Checked by the gameplay suite's
  `dynamic-crosshair-P*` checks and capture `g01e-4p-crosshairs`.
- **Distant Horizons has one player in mind.** (3.5.0, LGPL-3.0, decompiled to read it.) Fixed in `compat/distanthorizons`, where the code
  compiles against the mod:
  - Each dimension (`DhClientServerLevel`) keeps the far terrain in one tree (`ClientLevelModule` → `LodQuadTree`), and a timer on another
    thread moves it every 100 ms to wherever `Minecraft`'s player is at that instant. With two players far apart it went back and forth, so
    neither had a horizon and coarse blocks covered the near terrain. Now each guest has a `ClientLevelModule` in each dimension they are in
    (`PlayerHorizons`), moved by the same timer around their own camera, which doesn't depend on who is live.
  - `ClientApi.RENDER_STATE.clientLevelWrapper` says whose light map it is taking, but it is only updated afterwards, in `renderLevel`. With
    players in different dimensions they got each other's light: the Overworld went dark while someone was in the End. It is kept
    for each player (`DistantHorizonsCompat`). It can't just be forgotten: turning shaders on makes everyone live in the middle of a frame, and
    the mod stops the game if there is none.
  - It measures the speed of the camera from one view to the next, and generates nothing over 20 blocks per second. Between two players
    that speed is their distance.
  - Its threads also ask for the color of a biome in the live player's world, which a guest who is coming in hasn't got. A block that fails once
    is left without color until the game closes, so in one game of every three all the grass far away turned grey.
  - Trees share the threads that load and the queue that generates, and whoever asked first took all the room: with P1 always first, P2 had
    nothing after 40 s. They take turns to go first, and each has its part of the queue. Two players far apart in new places get their
    whole horizons at once, in 50 s. One alone takes 25 (RTX 5080, nothing else running).
  - With every supported mod, in the arena, once settled: 250 FPS with four players without it, 88 with it, and 87 with it and only one tree. The
    trees cost nothing: what costs is drawing the far terrain, also for one player (600 and 206).
- **Xaero's World Map has one map for each world.** It closes the session of the other connection at each login, like its minimap, but it also
  locks the files of the map: the guest's stayed at "Preparing World Map...". Fix: `compat/xaeroworldmap` starts no
  session for guests, and then the mod shows them the one of P1. The minimap draws from it too, so for guests it goes back to mapping by itself
  (`compat/xaerominimap`, `SupportModsMixin`).
- **What else Xaero's maps keep once** (0.8.3). `MapProcessor#actuallySkippingWorldRender` changes the argument of `Minecraft#renderFrame`, which is one for everybody. `GuiMap` draws on
  `immediateRenderFBO` while it is extracted and only puts a blit of it in the GUI, so with two open both showed the last one; it is in `SharedState`, with the zoom. `KeyMappingController#pressed`
  is one for each key: the tick of P1 let go of what P2 had pressed, and `HeldEnlargeMapFunction#onRelease` acted on the session of P1 (`KeysOfEach`).
  `MinimapRenderer#getRenderAngle` is `270 - yaw`, or 90 with north up.
- **Entity Model Features keeps the last pose of each creature by UUID** (`ASMAnimationHandler#lastResultsPerEntity`), and how many frames it has to last (`EMFLODHandler#lodEntityTimers`), for those
  over 20 blocks away. The arm in first person is animated with the UUID of its owner too, so with P1 looking at P2 from afar each could take the pose of the other. Read in the code, not seen in a game. `PoseOfEachView` gives players another UUID there
  for each viewer, and for the arm. Creatures go on sharing theirs, which saves time.
- **It also moves the arm in first person with a body that is not there**, with one player too. `EMFModelPartVanilla#translateAndRotateNormally` puts the transform of the root before that of each part, and FA+Player leans the root
  up to 40 degrees when somebody floats (`var.root_rx`). `EMFModelPartVanillaMixin` leaves it out for the arm.

### What changing player costs (2026-12-31)

With the whole combination, `PlayerStatics` swaps about 150 statics. A `MethodHandle` that is not a constant is called through `Invokers$Holder.invokeExact_MT`, which Java doesn't inline, so it took 0.9 ms of a 22 ms frame among creatures.
`StaticFields` writes a hidden class for each owner, a nestmate of it, with plain `getstatic` and `putstatic`: half. The rest was how many times: `PacketProcessor` handles hundreds of packets in a row for the same guest, and each one
was a swap there and back. `PacketTurns` keeps the guest live until a packet for somebody else, or the end of the queue. The integrated server has a `PacketProcessor` too, on its own thread, which is left alone.

### Three ways a mod gets the wrong player (2026-12-30)

Found while trying 60 mods with two players. The first two are fixed in the core, for any mod.

- **Later.** `Minecraft#schedule` and `RenderSystem#queueFencedTask` run what they were given with P1 live. `ScreenOpener` of Create opens every
  menu through the first, and `Screenshot#takeScreenshot` answers through the second. `BlockableEventLoopMixin` and `RenderSystemMixin` wrap what a
  guest leaves there (`Couch#forWhoeverIsLive`).
- **The keyboard.** Mods steer with `Options#keyUp` and the like, or with `InputConstants#isKeyDown`. `WorldControls` holds the walking keys down
  while the stick is tilted, and `InputConstantsMixin` answers for the controller of whoever is live. Create sets those keys up again in every
  tick while a train is driven: `CouchInput` takes that as a sign that the stick isn't for walking.
- **Another thread.** Whoever is live there is anybody. Exposure uploaded from a worker with `Minecraft#getConnection` (`TaskMixin`), and Serene
  Seasons asks for `Minecraft.level` while the terrain is made, which a guest who is coming in hasn't got (`SeasonalWorld`).

What a mod keeps in statics is in `SharedState`, a list of fields for each mod that `PlayerStatics` swaps. If the field is a constant, an empty mixin
with `@NotFinal` on its class makes it one that can change (`CompatMixinPlugin#postApply`).

- **Architectury** joins the parts of big packets under the ID of who sent them, which on a client is none (`SplitPacketTransformerMixin`).
- **Diegesis**, the library of Hands-On Delight, has eight singletons, and `ClientStations#tick` forgets every pot if the level isn't the one of the
  last tick. The blocks that it hides are asked for from the threads that make the terrain, so those are of everybody at once
  (`HiddenBlocksOfAll`).
- **Create Beta** 6.0.10-4 draws with Vulkan: Flywheel finds no OpenGL, turns itself off and leaves the drawing to Minecraft. `RAILWAYS`, the trains
  and tracks that a client knows, is emptied when anybody leaves, so each player has theirs.
- **Snow! Real Magic!** keeps the snow of the leaves by chunk (`SnowyLeaves.CHUNK_DATA`) and forgets all of it when a chunk of another dimension loads.
  The threads that make the terrain read it, so swapping isn't enough: each player has their map, and those threads look in everybody's
  (`SnowOfAll`). The server sends the snow of a chunk again when it changes, so while it snows the loss doesn't last.
- **Ping Wheel** takes the key in the tick and points in the next frame, from the camera of whoever is drawn first: P2's always went where P1 looked.
  If its key is also the one of picking blocks, it only looks at the clicks of that one, and only with nothing within reach. The menu of `BACK` presses the key of the mod alone, so
  `InputUtilsMixin` asks what was chosen there too.
- **Areas**, **Wandering Traveler** and **Revive Your Teammates** compare the world or the connection with those of the last tick, and forget what they knew if it is
  another one. With two players that is twice in every tick.
- **Areas** also asks whether the screen is one of the two of vanilla for signs. `PadSignScreen` is one of them for that.
- **Horseman** puts the mouse back where it was with SDL. For a guest that was P1's (`SwitchInventoryMixin`).
- **Nature Workshop** 1.0.2 carries four mods inside, and is left out. Biome Palette empties the colors of the blocks when anybody changes world, and other threads read them;
  Terrariums has one weather, one view from inside a tank with its own meshes on the graphics card, and tells the server its settings again whenever the
  connection isn't the last one, which is twice in every tick.
- **AmbientSounds** listens where P1 is. **Presence Footsteps** gives each step to one player (`StepsHeardOnce`): `SoundCopies` can't tell they are
  the same, because the mod plays another sound for whoever isn't "the" player.
- **Xaero's World Map** reads regions on a thread of its own, which waits for the render thread (`BlockStateShortShapeCache`) while it holds what the
  server needs to close. `System.exit` with the world open made all three wait for each other. Leaving the world first goes on running tasks.
- **Fabric API and some mods do more in a development client**, and Gradle's is one. `AsInstalled`, in `src/dev`, answers that it isn't.

### Buildings of older versions close the game (2026-12-31)

Not about players, and vanilla's own. `StructureTemplateManager#get` loads inside `ConcurrentHashMap#computeIfAbsent`. A template saved with an older
`DataVersion` goes through the data fixer, whose `Type.rewrite` waits on a `CompletableFuture`. On a worker, `CompletableFuture#join` helps with other tasks
meanwhile (`ForkJoinPool#helpAsyncBlocker`), and one of them can be `ChunkGenerator#createStructures` of another chunk, which asks for another template in the same map:
`IllegalStateException: Recursive update`, "Exception chunk generation/loading". The server then never stops, so the window stays there.

- Seen once, in one of five new worlds with the whole combination. Almost every structure mod has old templates: Dungeons and Taverns (from 3089), Terralith (2730), Towns and
  Towers (2576), Incendium (2567), Epic Structures (all 3465). 26.4.1 is 5141.
- `StructureTemplateManagerMixin` loads outside the map (`LoadedOnce`). Two threads may load the same one, and the first stays.
- The same exception inside `tryLoad` is caught there and leaves the building out without a word. That goes away too.

## Found while playing on Windows (2026-12-29)

- **XInput has no ports.** SDL reads nearly every Xbox-like controller on Windows through XInput, with no serial number and
  `XInput#<0-3>` as its path. That is the place Windows gave it when it connected, not where it is plugged in: a lone 8BitDo had
  `XInput#1`. SDL also adds that place, plus one, to the name ("XInput Controller #2"). See `DeviceKey`.
- `KeyMapping.setAll()` really runs when any menu closes (`InputQuirks.RESTORE_KEY_STATE_AFTER_MOUSE_GRAB`). Without the condition in
  `MouseHandlerMixin`, a guest who closes a menu does what P1's held keys say. The `keyboard` script proves it both ways.
- `Minecraft#isWindowActive()` isn't enough to know where real keys go. In a game started from the background it was true after
  `SDL_RaiseWindow`, and the keys went to another window. The `keyboard` script asks `GetForegroundWindow`, and clicks on the game first.
- `CommandSuggestions` isn't a widget, so nothing that goes from one child of the screen to the next can get to it. Tab
  (`KeyEvent#isCycleFocus`) writes the suggestions one by one, and in the chat it never moves the focus, because `setAllowHiding(false)`.
- Borderless fullscreen reports a window one point wider than its framebuffer. The mouse is mapped by the ratio of the two,
  so it doesn't matter.

## Where the time goes (2026-12-29)

Measured on the arena of the `gameplay` script, with nothing else running: Windows 11, RTX 5080, Vulkan, 1600x900, no mods, render
distance 12. A flight recording with a sample every millisecond, while four players look at it.

| Players | FPS | p95 |
|---|---|---|
| 1 | 680 | 2.2 ms |
| 4 | 218 | 7.4 ms |

- **The graphics card is at 17 %.** All of the limit is in the render thread, so fewer pixels would change nothing.
- **Couchcraft's own code is 1.9 % of that thread**, 0.09 ms of each frame: `KeyState` 0.7 %, `Profiles#byId` for the skins 0.3 %, the
  hints and the cursor less than 0.6 % with what they draw, and the sounds 0.1 %. None of it is worth making faster.
- The rest is vanilla, once per player: 66 % recording what to draw (`GameRenderer#render`), 20 % preparing it (`extract`) and 6 % the
  ticks.
- Sodium is what helps: in the same scene, with another game running beside it, four players went from 128 to 202 FPS.
- **The mod limits neither the render distance nor the particles**: everyone has those of Minecraft's options. Lowering them was only tried, to
  know what settings for each player would give: with half the distance for all four, 19 % more, and with minimal particles, 10 %. For one
  guest, a quarter of that. It isn't worth it.

With the mods people play with it is the other way round. Two players on the arena at 3840x2160, looking opposite ways, no mobs:

| Mods | 1 player | 2 players | Graphics card, with 2 |
|---|---|---|---|
| Sodium and Iris, shaders off | 2400 | 1700 | 87 % |
| With Complementary Reimagined | 175 | 155 | 98 % |
| With every supported mod, Distant Horizons too | 154 | 104 | 95 % |

So the graphics card is the limit there, and nothing in the mod's own code would raise the average.

### The slowest frames

The `performance` script: two players at 3840x2160 with the content mods, Sodium, Iris and Complementary, render distance 12, on an i7-13700KF and
an RTX 5080. Four runs with G1, Java's usual garbage collector, and two with ZGC. The slowest frames are the average of the slowest 5 %.

| Part | FPS | Graphics card | Slowest, G1 | Slowest, ZGC |
|---|---|---|---|---|
| 120 creatures that move, and the arena | 91 | 54 % | 17.4 ms | 16.5 ms |
| Flying together over new terrain | 182 | 95 % | 8.6 ms | 7.7 ms |
| Flying each on their own way | 187 | 95 % | 8.5 ms | 7.0 ms |

- **Flying, the graphics card is the limit**, also while the terrain is being made. Two players together do prepare the same terrain twice, each in
  their own world and for their own renderer, but on threads that have room to spare: together or apart it goes the same. Sharing it would
  mean sharing the world of one player with another, which is what everything here avoids.
- **Among creatures, one thread is the limit**: the one that draws. The processor looks idle because the other threads have nothing to do.
  Half of that thread goes in the creatures: 28 to 30 % for the picture and 19 to 20 % for their shadows, once per player. The rest of the
  shadows is 13 %, and `extract` 14 to 17 %. Whole players can't be drawn from two threads, because everything goes through the `Minecraft`
  singleton. But most of what the creatures cost, 27 to 31 %, is `FeatureRenderDispatcher#prepareFrame` working out vertices, which hardly
  touches the graphics card. Sharing that out is possible in theory. Sodium (static scratch memory in `EntityRenderer`) and Iris (which
  creature it is, in `CapturedRenderingState`) take for granted that one thread does it.
- **The longest frames are Java stopping everything to free memory**: 78 times in one run, 8 ms each and up to 26 ms. ZGC does it on the
  threads that are idle. It takes 4 % of the FPS among creatures and wants more memory (6.6 GB in use, against 2 to 3).
- **Tried and left out**: ticking each player's world in a different frame, with a clock for each guest. Both ticks are only 5 % of the thread, and
  three runs with it and three without gave the same.
- Of Couchcraft's own code only two things could be seen: copying the keys between players (1.3 %) and looking for the profile of each skin (0.5 %).
  Neither searches in a map or makes streams any more. Measured in turns,
  two runs each: no difference, 88 FPS before and 89 after.

## Radiante 1.4.0 and two players (2026-12-29)

Read from its public source (GPL-3.0: read it, never copy it) and played at 2560x1440 on an RTX 5080. Not supported.

- One native renderer for the process (`prismrt.dll`, a `Singleton`), on Minecraft's own Vulkan device. It keeps one section grid, one camera
  and one image history. `RendererProxy` has no way to ask for a second one.
- The history is what removes the noise. Two views take turns with it, and `dlss_module.cpp` drops it whenever the camera moves more than
  8 blocks in a frame, which is every frame with players apart. Mean change between frames on a still, plain floor, out of 255: 0.07 for one
  player, 0.18 for one in a window as tall as a guest's view, 2.55 for two players 7 blocks apart and 2.03 for two 30 blocks apart.
- `ChunkManager` is static, and its grid wraps around the camera. Guests write to the same slots, so players apart, or in different
  dimensions, get holes and pieces of each other's world. A range of heights for each player, far away sideways, could keep them separate.
- 140 fps alone and 25 with two. Its own profiler (`RADIANTE_DEV_PROFILE=1`) puts about 20 ms of each view in `entities`, on the render thread.
  `CloudGeometry` builds the clouds again whenever the camera's cell changes, which with two views is probably every time.
- Its default is DLSS at 853x480. Drawing every pixel (`dlaa`), one player gets 27 fps.
- All of the above is its first ray tracer, Radiante PT. The second, Radiante Flux, keeps most of its light on the faces of the world instead
  of in the picture (`docs/dev/flux.md`), so two views hardly disturb each other: 0.04 on the same floor, without DLSS. It still compares
  with the last camera (`lastWorldUBO` in `world/phone/`), which may be why white edges flicker for a player while the other one turns.
- Flux without DLSS draws every pixel of 4K at 108 fps for one player. With two it is held back by the same `entities`, not by the GPU.

What is left to do, and in what order: [RADIANTE.md](RADIANTE.md) (in Spanish).

## Menus

`Gui.setScreen` calls `removed()` on the previous screen before initializing its replacement. This also happens when opening
the controller guide. Returning to an initialized `OptionsSubScreen` repositions its existing widgets, so their draft must
stay separate from the saved controls. A replacement screen reads the saved settings in `addOptions()`, after the previous save.

Both `ClientPacketListener.handleRecipeBookAdd` and `handleRecipeBookRemove` rebuild the collections and call
`RecipeUpdateListener.recipesUpdated()`. The open crafting list must refresh the recipes of existing results too.

- `CreativeModeInventoryScreen` stores both `selectedTab` and the 45-slot `CONTAINER` in static fields. The slots keep references to
  their original container. Swap both fields with the player, including when a guest opens a different tab from the host.
- `CreativeModeInventoryScreen.containerTick` checks `CreativeModeTabs.CACHED_PARAMETERS`. The registry lookup is compared by
  identity, so two open inventories invalidate each other every tick even in the same world with the same permissions.
  `CreativeInventoryState` restores the parameters together with each tab's visible and searchable item collections.
  Vanilla still rebuilds on a real change of lookup, permissions or enabled features. Fabric's `currentPage` is separate.
- The slots of an inventory (`SlotWidget`, in a `SlotGroup`), the creative tabs and the recipe book are widgets now, in
  `Screen.children()`. So are the choices of the stonecutter, the loom and the enchanting table. Nothing needs to know the layout of a menu.
- The recipe book is drawn instead of the slots if the view is under 379 GUI pixels wide, like half a 1080p window side by side.
- Any text box says `capturesInput()` while it can be written in. Text goes in through `Screen.charTyped`: searches only notice it there.
- Textures are loaded by `TextureProvider`, and there is no `DynamicTexture`. Without Fabric API the resources of a mod aren't loaded, so
  the picture of the controller is drawn with `fill`.
- Rows of a list are placed when they are drawn: a screen has to be drawn once before asking what is on it.
