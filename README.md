<p align="center">
  <img src="docs/assets/readme/couchcraft-mark.png" alt="Couchcraft logo: four player-coloured panes in a dark frame" width="96" height="96" />
</p>

<h1 align="center">Couchcraft</h1>

<p align="center"><strong>Real split-screen co-op for Minecraft Java. One game, one window, up to four players.</strong></p>

<p align="center">
  <a href="https://github.com/zortos293/Couchcraft/releases/latest">
    <img src="https://img.shields.io/badge/Download-Mod_jar-FFC400?style=for-the-badge&logo=github&logoColor=white&labelColor=111111" alt="Download the mod" />
  </a>
  <img src="https://img.shields.io/badge/Minecraft-26.4.1-16A05A?style=for-the-badge&labelColor=111111" alt="Minecraft 26.4.1" />
  <a href="https://fabricmc.net/use/"><img src="https://img.shields.io/badge/Fabric_Loader-0.20.1+-DBD0B4?style=for-the-badge&labelColor=111111" alt="Fabric Loader 0.20.1 or newer" /></a>
  <a href="https://x.com/Zortosdev"><img src="https://img.shields.io/badge/Follow-@Zortosdev-FFFFFF?style=for-the-badge&logo=x&logoColor=white&labelColor=111111" alt="Follow @Zortosdev on X" /></a>
</p>

<p align="center">
  <a href="https://github.com/zortos293/Couchcraft/releases"><img src="https://img.shields.io/github/downloads/zortos293/Couchcraft/total?style=for-the-badge&label=Downloads&color=FFC400&labelColor=111111" alt="Total downloads" /></a>
  <a href="https://github.com/zortos293/Couchcraft/stargazers"><img src="https://img.shields.io/github/stars/zortos293/Couchcraft?style=for-the-badge&label=Stars&color=2F5BFF&labelColor=111111" alt="GitHub stars" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-E5372B?style=for-the-badge&labelColor=111111" alt="MIT license" /></a>
</p>

<p align="center">
  <a href="#get-couchcraft">Download</a> ·
  <a href="#play">Play</a> ·
  <a href="#inside-the-mod">Features</a> ·
  <a href="#works-with">Works with</a> ·
  <a href="#controller-settings">Controllers</a> ·
  <a href="#how-it-works">How it works</a> ·
  <a href="#build-from-source">Build</a>
</p>

<p align="center">
  <img src="docs/assets/readme/four-players.jpg" alt="Four Minecraft players in one window, split into quarters, each with their own view, hotbar and colour-coded border." width="100%" />
</p>

<p align="center"><em>Four players, one Minecraft window. A real in-game capture, not a mockup.</em></p>

I got tired of co-op mods that start a second copy of the game, tile two windows, and fall over the moment
something goes wrong. So I built split screen into the game itself. Couchcraft runs every player inside **one
Minecraft client**: one process, one window, one world. Plug in a controller, press START, and the screen splits,
like the console editions used to.

> [!NOTE]
> There is no second launcher, no second client and no second window. Each extra player is a real player on your
> world's built-in server, with their own camera, HUD, menus, inventory and progress, all inside the same game.

> [!IMPORTANT]
> Couchcraft is a client mod for **Minecraft Java 26.4.1** on **Fabric Loader**. You don't need Fabric API. Extra
> players can join any singleplayer world, including one you've opened to LAN. They can't join online servers,
> because every player there needs their own Minecraft account.

> [!WARNING]
> This is an alpha. It has been tested with up to four players on Vulkan and OpenGL, with and without Sodium and Iris.
> Every extra player renders the world again, so lower your render distance if the frame rate drops.

## Get Couchcraft

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.4.1.
2. Download `couchcraft-<version>.jar` from [Releases](https://github.com/zortos293/Couchcraft/releases/latest).
3. Put it in your `.minecraft/mods` folder and start the game with the Fabric profile.

Any controller that SDL3 recognises works: Xbox, DualSense / DualShock, Switch Pro, 8BitDo and most others.
Minecraft already ships SDL3, so there's nothing extra to install.

## Play

The menus follow Minecraft's language, in English or Spanish.
*En español: [controles](docs/CONTROLES.md) · [ajustes](docs/AJUSTES.md).*

1. Open a singleplayer world. **Continue**, on the title screen, opens the last one, and a controller can press **START** before the
   world is ready to come in as soon as it is.
2. Plug in a controller and press **START**. The screen splits and asks *Who's playing?*
3. Pick your profile and press **A**. The profile you used last time on that controller is already selected, so
   it's usually just START, A. Player 2 spawns next to you with everything they had last time.
4. Do the same for players 3 and 4. Two players stack top and bottom (switchable to side by side); three get a
   wide top view and two below; four get a quad. Anyone can take another player's spot: pick a **Screen** for them
   in the Couch Co-op settings and the two swap, without moving anyone else.
5. To leave, hold **BACK + START**. Everyone else keeps playing.
6. If a controller disconnects, the game pauses until it's back. Connect it again and it goes back to its player, or
   press **START** on a different one to carry on with it. Anyone can also choose not to wait.

| Action | Controller |
| --- | --- |
| Move / look | Left stick (analog) / right stick |
| Jump · Drop · Pick block · Inventory | A · B · X · Y |
| Attack / Use | RT / LT |
| Hotbar | LB / RB |
| Sprint · Sneak (toggle) | L3 · R3 |
| Pause · Player list | START · BACK |
| Perspective · Swap hands · Chat · Craft | D-pad ↑ · D-pad ↓ · D-pad → · D-pad ← |
| **In menus** | Stick or D-pad to the next button or slot, A click, X shift-click, Y right-click, B back, L3 free cursor |
| **Leave the game** | Hold BACK + START |

**Player 1** can play on keyboard and mouse, a controller, or both at once. Press **BACK** on any free
controller to make it P1's, at any time, also to switch P1 from one controller to another. Keyboard and mouse
never switch off for P1. Only P1 can use them.

| Shortcut | Does |
| --- | --- |
| <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>C</kbd> | Open the controller settings (also from the title screen) |
| <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>J</kbd> | Add a player without a controller; they can pick one up with START later |
| <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>K</kbd> | Remove the last player |
| <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>L</kbd> | Switch the two-player layout: stacked ↔ side by side |

## Inside the mod

These are captures from the game running the mod.

### Everyone gets their own menus

![Player 2 browsing the creative inventory with a controller cursor in the bottom half of the screen, while Player 1 keeps playing in the top half.](docs/assets/readme/guest-inventory.jpg)

Each player has their own inventory, chests, pause menu and death screen, drawn in their part of the screen.
Controller players get a cursor in their own colour that goes from slot to slot and stays on the buttons, and an on-screen
keyboard for the chat, signs, anvils, books, searches and any other text box. In the chat, its **Complete** key writes the command or the
name that the game suggests, and then the next one. A corner of the screen says what the buttons do right now,
and a picture of the controller comes up the first time someone plays with a profile.

### Crafting without slots

On a controller, a crafting table opens a list of what you know how to make: what you have enough for first, and what is missing in red for
the rest. **A** makes one, **X** as many as possible, **LB** / **RB** change the category. **D-pad ←** opens it anywhere for what doesn't
need a table. Vanilla's slots are one button away, and the mouse still opens them.

### Different worlds, same couch

![Two players side by side: one in an Overworld forest by a river, the other in the Nether next to lava.](docs/assets/readme/nether-split.jpg)

Players don't have to stay together. One of you can be in the Nether while the others build in the Overworld, and *Go to…* in the
pause menu takes you to each other.

### Profiles: your save comes back with you

Every player is a real player on your world, so their inventory, armour, XP, advancements, statistics and spawn
point are saved with the world, the same way as in multiplayer. Guests keep that save in a **profile**:

- When you join, pick your profile. Couchcraft remembers which controller each profile last played on and
  suggests it (★), so next time it's just START, A.
- Make a new profile from the picker, or rename one. On a controller, type with the on-screen keyboard; on a
  keyboard, just type.
- **Renaming keeps your save.** A profile has a fixed ID that never changes, and that ID is what your worlds save you
  under. Rename *Player2* to *Steve* and Steve still has Player2's diamonds.
- Each profile has its own save in every world you play, so the same profile can be in three different worlds.
- Each profile has its own **skin**: one of the 18 that come with the game, or any `.png` in `config/couchcraft-skins`. Only the views on
  this computer show it; players on your LAN see Minecraft's default.

Profiles live in `config/couchcraft-profiles.json`. If that file ever has something invalid, the profiles that can be
read are kept and the original is copied to `couchcraft-profiles.broken.json`. If an existing file cannot be read,
Couchcraft tries `couchcraft-profiles.backup.json`, then `couchcraft-profiles.previous.json`. The latter keeps the
profile list before the last create, rename or delete. A failed save shows an in-game warning and leaves the previous
values in place. The host plays as their own Minecraft account.

### House rules

- **Pause is a vote.** The world only freezes when everyone is in a pause menu. One player checking the menu
  doesn't stop the others.
- **Every sound once.** Each player's copy of the world hears the same sounds, so Couchcraft drops the duplicates and
  plays each sound from the nearest player's point of view.
- **Leaving is personal.** When a guest picks *Save and Quit*, gets kicked, or holds BACK + START, only that guest
  leaves. When the host quits, everyone's progress is saved.
- **The ending is for everyone.** When one player leaves the End after the dragon, every couch player who is there gets the
  credits too. Each one can hold A to go faster or close them with B, and stays where they were.
- **Guests share the cheats.** If the world has cheats on, guests can use commands too.
- **Controllers count as input.** Minecraft drops to 30 FPS, then 10, when it thinks nobody is playing. Controller
  input now counts as playing, so a couch on controllers never gets throttled.

## Works with

- **Vulkan and OpenGL.** Pick either renderer in Minecraft's video settings. Couchcraft does the same thing on both.
- **Sodium.** Each player gets their own Sodium world renderer, so its chunk meshing and culling work per view.
- **Iris and shader packs.** Each player gets their own shader pipeline, so a player in the Nether and one in the
  Overworld both see the pack as intended. Tested with Complementary Reimagined and Unbound, BSL, Bliss, Photon, Solas,
  Sildur's Vibrant, MakeUp UltraFast, Miniature, PSX-Core, superDuperVanilla and Vanilla-Remake.
- **Xaero's Minimap.** Every player gets their own minimap.
- **JourneyMap.** Maps for player 1 and shows its minimap in player 1's view only.
- **Dynamic Crosshair.** Each player's crosshair follows what that player is looking at.
- **Sound Physics Remastered.** Its reverb and occlusion pause while the screen is split, and come back when you
  play alone.

These also went through the same four-player test runs without trouble: Lithium, ImmediatelyFast, Entity Culling,
C2ME, FerriteCore, Jade, JEI, AppleSkin, EMF and ETF, 3D Skin Layers, LambDynamicLights, Dynamic FPS, Sodium Extra
and a few more.

How fast is it? On an RX 9060 XT at 1600×900, four players in a busy scene run at about 140 FPS on plain Vulkan and
about 45 FPS with Complementary Reimagined. Four players cost three to four and a half times one player.

## Controller settings

Open them from the pause menu (**Couch Co-op…**) or with <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>C</kbd>.

<p align="center">
  <img src="docs/assets/readme/settings.jpg" alt="The Couch Co-op settings screen open in Player 1's half of the screen, listing each player with their controller and a Vibrate button." width="100%" />
</p>

- **Profiles.** Every saved profile, who's playing on it right now, *Rename* (and delete), and *New profile*.
- **Players.** Every player with their colour and what they play with. Pick a controller for any player; if
  another player holds it, the two swap. P1's *Keyboard only* means no controller. **Screen** chooses which part of
  the window a player gets (Top left, Bottom, ...); whoever had it moves to the old spot. Add or remove players here.
- **Controllers.** Every connected controller, numbered, with its owner and, if it tells, its battery. A light next to it
  turns green while you press anything on it. **Vibrate** buzzes the controller and blinks its light bar or player LED, so you can tell
  which one is which.
- **Controls.** Every player has their own: turn and up/down speed, invert look, swapped sticks, stick deadzone, menu
  cursor speed, vibration, aim assist, crafting from a list, whether the screen says what the buttons do, and which button does what.
  Guests can also have their own auto-jump and field of view. Choosing
  a button that is taken swaps the two actions, and START always pauses. A guest's are saved in their profile, which uses P1's until they change something.
- **Settings for everyone.** The join hint, the two-player layout and whether controllers work while you are in another
  window. **Copy report** copies the versions, the graphics card, the controllers and the mods, to paste where you explain a problem. It
  doesn't say who plays.

Controllers also light up in their player's colour (light bar or player LED), and rumble when that player takes damage.

<details>
<summary><strong>Config file</strong></summary>

`config/couchcraft.json` is created on first launch. The settings screen edits the same values, and numbers outside its
sliders' range are limited to it. A file that can't be read is left alone, with a copy in `couchcraft.broken.json`.

| Key | Default | Meaning |
| --- | --- | --- |
| `twoPlayerLayout` | `STACKED` | `STACKED` (P1 on top) or `SIDE_BY_SIDE` |
| `threePlayerLayout` | `WIDE_TOP` | Where the wide view goes: `WIDE_TOP`, `WIDE_BOTTOM`, `WIDE_LEFT` or `WIDE_RIGHT` |
| `canGoToPlayers` | `true` | *Go to…* in the pause menu |
| `guestNames` | `Player2..4` | Only used once, to create the first profiles. Manage profiles in the settings screen. |
| `guestsInheritCheats` | `true` | Guests may use commands when the world allows them |
| `showJoinHint` | `true` | "START to join" hint while a controller is free |
| `padsInBackground` | `true` | Controllers work while another window has the focus |
| `controls` | | P1's controls, with the keys below. A profile that has its own keeps them in `couchcraft-profiles.json` |

| Key in `controls` | Default | Meaning |
| --- | --- | --- |
| `lookSpeedYaw` / `lookSpeedPitch` | `280` / `190` | Full-tilt turn speed, degrees per second |
| `invertLookY` | `false` | Invert vertical look |
| `swapSticks` | `false` | Look with the left stick and walk with the right one |
| `stickDeadzone` | `0.16` | Stick deadzone |
| `cursorSpeed` | `300` | Speed of the free cursor of the menus (L3), GUI pixels per second |
| `rumble` | `true` | Vibration: damage, mining, bows and explosions |
| `craftFromList` | `true` | Crafting tables open a list instead of their slots |
| `autoJump` | | `true` or `false`. Without it, what Minecraft's options say |
| `fov` | `29` | Field of view, from 30 to 110. Below 30, what Minecraft's options say |
| `aimAssist` | `false` | The camera slows down while it passes over a creature |
| `buttonHints` | `true` | Say on screen what the buttons do right now |
| `buttons` | | The button of each action, called as on an Xbox controller |

</details>

## How it works

Minecraft's client is built around one player: one `player`, one `level`, one `GameRenderer`, one `Gui`.
Couchcraft gives every player a `PlayerContext` that holds their copy of all of those, and swaps it in for the short
moment that player is being ticked, drawn or sent a packet.

- **Network.** Each guest logs into your world's built-in server over its own in-memory connection, the same way
  the host does. The server sees ordinary players, which is why saving, permissions and advancements just work.
- **Ticks.** The game ticks once per player. Music, the sound engine and textures tick once.
- **Rendering.** Minecraft 26.4 renders in update → extract → render phases. Each runs once per player inside a
  *virtual window*: the game is told the window is that player's viewport, so the camera, GUI scale, menus and
  render targets size themselves. The finished frames are copied into one window-sized image with plain GPU copies.
- **Input.** Keyboard and mouse belong to P1, with the mouse remapped into P1's part of the screen. Controllers are
  read through SDL3's gamepad API, which Minecraft already ships, and drive each player's own key bindings, analog
  movement, camera and menu cursor.
- **Sodium and Iris.** Because each player already has their own world renderer, Sodium builds one per player, and
  Iris gets one shader pipeline per player, created and destroyed with that player's view.
- **Shared state.** A few things vanilla keeps once per game are made per player: post effects (entity outlines,
  blur), the terrain sampler, and the options each player's connection reports to the server (render distance).
  Mods that assume one player get small compat patches, which only load when that mod is installed.

## Build from source

You need JDK 25.

```sh
git clone https://github.com/zortos293/Couchcraft.git
cd Couchcraft
./gradlew build
```

The jar ends up in `build/libs/`. On Windows, use `gradlew.bat`.

`build` also runs the tests:

```sh
./gradlew test        # the logic that doesn't need a running game, and every mixin against Minecraft's real classes
./gradlew compatTest  # every mixin again with Sodium, Iris and the other supported mods installed
```

After updating Minecraft or a mod in `gradle.properties`, these say which mixin broke and what it no longer finds.

To run a development client:

```sh
./gradlew runClient                  # dev client with the mod
./gradlew runClient -PcouchGuests=1  # adds one guest once you're in a world
./gradlew runClient -PcouchDev=Test  # automated test session (see below)
```

Automated runs have their own game directory, `run/automated/`, with separate worlds, profiles, options and mods.
Use a fresh world name for each type of script. The session can only reopen a marked session world. The gameplay and
shader suites share marked arena worlds. Use `-PcouchWorld` and `-PcouchGuests` only for manual runs.

`-PcouchDev=<world>` creates or reopens that test world, plugs in virtual SDL controllers and plays a scripted session:
joining, walking, looking, menus, two-, three- and four-player layouts, losing a controller, death, the Nether, resizing and leaving. It writes captures to
`run/automated/couchcraft-dev/`, then closes the game; the command fails if a check did.

Every script plays with controllers: it reaches buttons and slots with the D-pad or the stick, so what a controller can't reach fails.
Add `-PcouchSuite=controllers` for a short one about choosing a profile, writing in the chat and on a sign, and everyone's
controls, `-PcouchSuite=menus` for inventories, the recipe book, anvils, books and searches, `-PcouchSuite=return` for quitting,
continuing from the title screen and P1 on controllers, `-PcouchSuite=crafting` for the crafting list, and `-PcouchSuite=together` for
skins, vibration, layouts and going to each other.

Add `-PcouchSuite=gameplay` for a four-player script in a fixed-seed world. It covers an arena of block entities, fluids,
portals and mobs, status effects and screen overlays, spectating mobs, block interactions on a controller, the Nether and
the End (dragon fight and credits), graphics settings changes and a stress pass. To play only some parts, name them:
`-PcouchParts=screens,views,blocks,dimensions,options,stress,leaving`. The dragon dies once per world, so `dimensions`
needs a new one each time.

`-PcouchSuite=shaders` cycles through every shader pack in `run/automated/shaderpacks/`. `-PwithSodium` puts Sodium on the dev
client, and `-PwithIris` puts Sodium and Iris on it.

Both suites build over the world they run in, so they only open worlds that were created for them. The scripts log their
checks as `CHECK PASS`/`CHECK FAIL`, frame-time samples as `PERF`, and end with a summary of what failed. Leaving the
test world ends the script.

The code is in four source sets: `src/main` is the mod, `src/dev` plays the scripts, `src/test` has the tests and `src/tools` what the
build runs. Only the first one ends up in the jar.

To translate Couchcraft, copy `src/main/resources/assets/couchcraft/lang/en_us.json` and add the new file to `Translations`. A test says
what is missing.

## Known limits

- Extra players can join singleplayer and LAN-host worlds, not online servers.
- Don't use it together with Controlify, which reads the same controllers: a button could act twice.
- Every extra player renders the world again, so four players cost three to four and a half times the work of one.
  With Iris, each player has a full shader pipeline (render targets, shadow map), so GPU memory grows with players.
- On OpenGL with Iris, a player joining or changing dimension freezes the game for a few seconds while their pipeline
  compiles. Vulkan compiles in the background.
- Couchcraft runs the game's tick and render steps once per player. A mod that keeps "the" player's state on its
  own can misbehave in split screen; the ones listed under [Works with](#works-with) have been handled.
- If a shader pack uses different block lighting settings per dimension, everyone's terrain uses the settings of the
  pipeline that was built last.
- In small windows, half-screen views use a smaller GUI scale so the largest menus still fit.

## Contributing

Issues and pull requests are welcome. If something breaks, open an issue with your `latest.log`, your controller
model, how many players were in the game, and your renderer (Vulkan or OpenGL) and other mods.

## License

[MIT](LICENSE). Couchcraft isn't affiliated with Mojang Studios or Microsoft. Minecraft is a trademark of Mojang
Synergies AB.
