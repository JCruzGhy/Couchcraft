# Structure

| Source set | What it is | In the jar |
| --- | --- | --- |
| `src/main` | The mod | Yes |
| `src/dev` | A second mod that plays scripted sessions | No |
| `src/test` | Unit tests, and every mixin on the real classes | No |
| `src/tools` | What the build runs (`matrix`, `arisePack`, `deployToPrism`) | No |

`src/main` never refers to the others. `src/dev` hooks in with its own mixins.

## Packages of the mod (`dev.couchcraft`)

- `context`: the players. `Couch` (whose state is live), `Guests` (joining and leaving), `HostSeat` (who has P1's place),
  `HostRelay` (P1 leaves and a guest takes it), `PadOwners` (who plays with each controller),
  `ScreenLayout` (who has each part of the window), `PlayerContext` (everything one player owns)
- `input`: controllers. `Gamepad` reads one, `WorldControls` and `MenuControls` turn it into actions
- `gui`: screens, notices and `Translations`. `render`: joining the views, and the overlay. `sound`: one pair of speakers for everyone
- `crafting`: what a player can make, for the crafting list
- `profile` and `config`: what is saved on disk. `net`: how guests connect to the integrated server
- `mixin`: hooks into Minecraft, `mixin/access` for accessors. `compat/<mod id>`: one package for each supported mod

## Rules of the architecture

- P1 is a place, not a person: any profile can have it, and the Minecraft account is one of them.
- At rest, the live state is P1's and there is no virtual window, which is exactly vanilla. Anything done as another player goes
  inside `try (Couch.Scope ignored = Couch.enter(player))`, or `Couch.forEachPlayer`, `forEachGuest` or `asPrimary`.
- Joining and leaving wait for the next frame through the queue in `Guests`. Never remove a player in the middle of a scope.
- With one player, every hook lets vanilla through unchanged.
- Things that exist once (keyboard, mouse, music, tutorial) belong to P1. Guests must not change them.
- A guest is recognised by UUID, not by name. A profile's UUID never changes: it is the way back to its saves.
- A menu can be out of date when it is confirmed. Check again at that moment, not only when it opens.
- The server's data is only read on the server's thread.
- Saving can fail. Change things in memory after they are saved, and tell the player if they weren't.
- Each class has one responsibility. When one grows a second, split it.
