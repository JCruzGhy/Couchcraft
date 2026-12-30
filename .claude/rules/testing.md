# Testing

- `build` must pass before every commit. It runs `test`, `compatTest` and the rules of `code.md` that Checkstyle can check.
- A bug that can be reproduced without the game gets a test that fails before the fix.
- What can only be seen in the game gets a check in the scripts of `src/dev`. Changes to joining, controllers, menus or drawing are
  played with the session script, and with the parts of `gameplay` they affect. The `controllers`, `menus`, `return`,
  `profiles`, `crafting` and `together` scripts take a minute or two each: play them often.
- The mod is made for two players first, but four have to work. Day to day, play the scripts for two. Before a version is released, the whole
  matrix: `-PcouchPlayers=4`.
- Look at the captures as well as the checks. Some mistakes only show in the picture.
- Change versions in `gradle.properties` one at a time, and run `compatTest` after each.
- Test names say what is expected: `aLateStepPushesTheOthersBack`.

## Scripts

- They play as people do, with a controller: `press`, `goTo` and `type` in `Steps` get everywhere with the D-pad or the stick. Don't open a screen, move
  the cursor or click from the code, unless there is no way to do it with a controller. What they can't reach is a bug.
- They only play in `run/automated/`, in worlds created for them. Never point one at a world or profiles someone uses.
- They only listen to virtual controllers, so real ones can stay connected. To play with those, `./gradlew.bat runClient` without a script.
- Wait for a condition (`Harness.holdUntil`, `holdUntilStable`) instead of a fixed time when the game can take longer.
- Capture names say what they show, like `g06-p2-places-stone`.
- `dimensions`, `profiles` and `performance` need a new world each time: the dragon dies once, nobody can have things yet, and the terrain has
  to be new.
- A mod is tried with `-PcouchSuite=mods`, and its captures are looked at. If it goes in the lists of `config/mods/`, `docs/MODS.md` says how it went.
