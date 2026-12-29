# Testing

- `build` must pass before every commit. It runs `test` and `compatTest`.
- A bug that can be reproduced without the game gets a test that fails before the fix.
- What can only be seen in the game gets a check in the scripts of `src/dev`. Changes to joining, controllers, menus or drawing are
  played with the session script, and with the parts of `gameplay` they affect. The `controllers` script takes half a minute: play it often.
- Look at the captures as well as the checks. Some mistakes only show in the picture.
- Change versions in `gradle.properties` one at a time, and run `compatTest` after each.
- Test names say what is expected: `aLateStepPushesTheOthersBack`.

## Scripts

- They only play in `run/automated/`, in worlds created for them. Never point one at a world or profiles someone uses.
- Wait for a condition (`Harness.holdUntil`, `holdUntilStable`) instead of a fixed time when the game can take longer.
- Capture names say what they show, like `g06-p2-places-stone`.
- `dimensions` needs a new world each time: the dragon dies once.
