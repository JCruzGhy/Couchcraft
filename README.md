<p align="center">
  <img src="docs/assets/readme/couchcraft-mark.png" alt="Couchcraft logo: four player-coloured panes in a dark frame" width="96" height="96" />
</p>

<h1 align="center">Couchcraft</h1>

<p align="center"><strong>Real split-screen co-op for Minecraft Java. One game, one window, up to four players.</strong></p>

<p align="center">Minecraft Java 26.4.1 · Fabric Loader 0.20.1+ · Vulkan and OpenGL · <a href="LICENSE">MIT</a></p>

<p align="center">
  <a href="#setup">Setup</a> ·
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

<p align="center"><em>Four players sharing one Minecraft world.</em></p>

Open a singleplayer world and press **START** on a free controller. Each guest chooses a profile and gets
their own camera, menus, inventory and progress. Everyone plays in the same Minecraft client.

You can open the world to LAN. Local guests cannot join an online server with the host's account.

## Setup

1. Set up a Minecraft Java 26.4.1 instance with Fabric Loader 0.20.1 or later.
2. [Build Couchcraft](#build-from-source) and put the mod JAR from `build/libs/` in that instance's `mods` folder.
3. Start the Fabric instance and connect a controller. Minecraft includes SDL3. Fabric API is optional.

This version is in beta. [What is left to do](docs/ESTADO.md) is written in Spanish.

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
| Pause · Player list | START · Hold BACK |
| Perspective · Swap hands · Chat · Craft | D-pad ↑ · D-pad ↓ · D-pad → · D-pad ← |
| Keys of other mods | BACK |
| **In menus** | Stick or D-pad to the next button or slot, LB/RB change tabs, A click, B back, L3 free cursor |
| **Inventories and chests** | With an empty cursor, Y quick-moves a stack and X takes half. Carrying something, Y puts down one |
| **Creative catalogue** | Y copies a stack into the first empty hotbar slot |
| **REI recipes** | Move freely with the left stick, LB/RB change categories, B returns to the inventory |
| **Leave the game** | Hold BACK + START |

**Player 1** can play on keyboard and mouse, a controller, or both at once. Press **BACK** on any free
controller to make it P1's, at any time, also to switch P1 from one controller to another. Keyboard and mouse
never switch off for P1. Only P1 can use them.

| Shortcut | Does |
| --- | --- |
| <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>C</kbd> | Open the controller settings (also from the title screen) |
| <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>J</kbd> | Add a player: their profile, and one of the free controllers |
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

### The keys of other mods

Mods add keys to the keyboard, like the one that opens a backpack. Press **BACK** and choose what to do from a menu: the usual things come first, and
then those of each mod. **A** does it and **LB** / **RB** change the mod. It only counts for whoever pressed it, guests included.

Ships and trains of other mods are steered with the stick you walk with. A key that a mod shares with one of Minecraft's is pressed with the button for
that one, as on a keyboard.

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
- Each profile has its own **skin**: one of the 18 that come with the game, or any `.png` in `config/couchcraft-skins`. The Minecraft account can
  have one too, keeping its cape, and go back to its own. Only the views on this computer show it; players on your LAN see Minecraft's default, or the account's own.

Profiles live in `config/couchcraft-profiles.json`. If that file ever has something invalid, the profiles that can be
read are kept and the original is copied to `couchcraft-profiles.broken.json`. If an existing file cannot be read,
Couchcraft tries `couchcraft-profiles.backup.json`, then `couchcraft-profiles.previous.json`. The latter keeps the
profile list before the last create, rename or delete. A failed save shows an in-game warning and leaves the previous
values in place.

### A world that belongs to several people

The Minecraft account is a profile too, and by default it is who opens the worlds. If several people share the computer, a setting makes
Couchcraft ask *Who is going to play?* before a world loads, with a card for each profile: anyone can open it, alone or not, and go
on with their own things. It can also open them always as the same profile, for someone who plays on an account that isn't theirs.

- A **shared world** always asks, whatever the setting says. The button is in the menus to create a world and to edit it, and in the settings while it is open.
  The mark is in the world's folder, and goes with it.
- The account stays the owner of the world, so it can still be opened without Couchcraft.
- When P1 saves and quits with somebody else playing, they can leave alone: the other player takes P1's place after a few seconds of
  loading, with everything they had and whatever they were riding.
- P1 can also save and close Minecraft in one go, from the same menu.

### House rules

- **Pause is a vote.** The world only freezes when everyone is in a pause menu. One player checking the menu
  doesn't stop the others.
- **Every sound once.** Each player's copy of the world hears the same sounds, so Couchcraft drops the duplicates and
  plays each sound from the nearest player's point of view.
- **Leaving is personal.** When a guest picks *Save and Quit*, gets kicked, or holds BACK + START, only that guest
  leaves. When P1 quits, they choose whether to leave alone or to close the world for everyone.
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
- **Xaero's Minimap.** Every player gets their own minimap, with the others on it as arrows of their color.
- **Xaero's World Map.** It maps for player 1, and everybody can open that map at once, each looking where they like. The others are on it too.
- **JourneyMap.** Maps for player 1 and shows its minimap in player 1's view only.
- **Distant Horizons.** Every player gets their own horizon, near the others or far from them, also in another dimension.
- **Dynamic Crosshair.** Each player's crosshair follows what that player is looking at.
- **Create Beta, Exposure, Sails and Airships, Hands-On Delight and Particular.** Each player drives, photographs, sails and cooks on their own.
- **Revive Your Teammates, Ping Wheel and Better Advancements.** Each player falls, gets the other up, points at things and reads their goals on their own. On a controller, whoever is down presses on their wound with **X** and gives up by holding **D-pad ↓**.
- **Areas, Wandering Traveler and Horseman.** Whoever gets to a place is told, and nobody else. Going from one inventory to another leaves player 1's mouse alone.
- **Snow! Real Magic!** The trees keep their snow when somebody else changes dimension.
- **Entity Model Features.** The arm that a player sees and the body that the others see are animated apart.
- **Serene Seasons.** The same season for everyone, wherever they are.
- **AmbientSounds and Presence Footsteps.** There is one pair of speakers: the air is that of where player 1 is, and each step sounds once.
- **Sound Physics Remastered.** Its reverb and occlusion pause while the screen is split, and come back when you
  play alone.

Many other mods work without any code for them. [docs/MODS.md](docs/MODS.md) says, in Spanish, which ones were tried with two players and
what was seen of each. Their versions are in [`config/mods/`](config/mods).

Performance depends on the number of views and the shader pack. Lower the render distance if the frame rate drops.
See the [performance measurements](docs/PORTING-26.4.1.md#where-the-time-goes-2026-12-29) for the test setup.

## Controller settings

Open them from the pause menu (**Couch Co-op…**) or with <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>C</kbd>.

<p align="center">
  <img src="docs/assets/readme/settings.jpg" alt="The Couch Co-op settings screen open in Player 1's half of the screen, listing each player with their controller and a Vibrate button." width="100%" />
</p>

- **Profiles.** Every saved profile, who's playing on it right now, *Rename* (and delete), and *New profile*.
- **Players.** Every player with their colour, which goes with their profile and can be changed, and what they play with. **Controller** opens a list to pick one for any player; if
  another player holds it, the two swap, and one that would leave somebody with nothing to play with can't be picked. P1's *Keyboard only* means no controller. **Screen** chooses which part of
  the window a player gets (Top left, Bottom, ...); whoever had it moves to the old spot. Add or remove players here; adding one takes a free controller.
- **Controllers.** Every connected controller, numbered, with its owner and, if it tells, its battery. A light next to it
  turns green while you press anything on it. **Vibrate** buzzes the controller and blinks its light bar or player LED, so you can tell
  which one is which.
- **Controls.** Every player has their own: turn and up/down speed, invert look, swapped sticks, stick deadzone, menu
  cursor speed, vibration, aim assist, crafting from a list, whether the screen says what the buttons do, and which button does what.
  Every profile can also have its own auto-jump and field of view. Choosing
  a button that is taken swaps the two actions, and START always pauses. They are saved in the profile, which uses the Minecraft account's until they change something.
- **Settings for everyone.** Choose who opens the worlds, the layouts for two and three players, enable travel between players, show the
  join hint and decide whether controllers work in the background. **Copy report** copies the versions, the graphics card, the controllers and the mods, to paste where you explain a problem. It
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
| `askWhoPlays` | `false` | Ask who P1 is each time a world opens |
| `whoPlays` | | The ID of the profile that opens the worlds when nobody asks. Without it, the Minecraft account |
| `guestNames` | `Player2..4` | Only used once, to create the first profiles. Manage profiles in the settings screen. |
| `guestsInheritCheats` | `true` | Guests may use commands when the world allows them |
| `showJoinHint` | `true` | "START to join" hint while a controller is free |
| `padsInBackground` | `true` | Controllers work while another window has the focus |
| `controls` | | The Minecraft account's controls, with the keys below. A profile that has its own keeps them in `couchcraft-profiles.json` |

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
| `fov` | `29` | Field of view, from 30 to 110. Below 30, what Minecraft's options say, or less in a view much wider than high, which would stretch the sides |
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

From the project root, use JDK 25 and the Gradle wrapper.

```powershell
.\gradlew.bat build
```

On macOS or Linux, run `./gradlew build`. The mod is written to `build/libs/`. Use the JAR without the
`-sources` suffix. The build also runs both test tasks.

```sh
./gradlew test        # the logic that doesn't need a running game, and every mixin against Minecraft's real classes
./gradlew compatTest  # every mixin again with Sodium, Iris and the other supported mods installed
```

After updating Minecraft or a mod in `gradle.properties`, these say which mixin broke and what it no longer finds.

To run a development client:

```sh
./gradlew runClient                  # dev client with the mod
./gradlew runClient -PcouchGuests=1  # adds one guest once you're in a world
./gradlew runClient -PcouchDev=Test  # a test session that plays by itself, with virtual controllers
```

The scripts play in `run/automated/`, with worlds, profiles and options of their own, never in yours. They leave their captures in
`run/automated/couchcraft-dev/`, and the command fails if a check did. There are more scripts, for menus, mods, shaders or whole
combinations of them: the [development guide](CLAUDE.md) lists them all.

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
- The menu of mod keys presses a key for a moment. One that has to be held, like push-to-talk, needs the keyboard.
- In small windows, half-screen views use a smaller GUI scale so the largest menus still fit.

## Troubleshooting

In **Couch Co-op…**, choose **Copy report** to collect the game version, graphics backend, controllers and mods.
Include the number of players and the steps that led to the problem.

## License

[MIT](LICENSE). Couchcraft isn't affiliated with Mojang Studios or Microsoft. Minecraft is a trademark of Mojang
Synergies AB.
