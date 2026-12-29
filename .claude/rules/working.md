# How we work

- Talk to the user in Spanish, briefly and in plain words. Code, Javadoc, commits, PRs and the README are in English.
  Everything in `docs/` is in Spanish except `docs/PORTING-26.4.1.md`.
- Readability is the absolute priority, then simplicity. Follow good practices, but don't add layers or options nobody asked for.
- The mod is played on Windows. Don't take something for working there because it works on macOS or in a test.
- Say what was checked, how, and what was not. Never report a test, a platform or a controller that wasn't tried.
- If an idea turns out to be too complicated, write it down in `docs/ESTADO.md` instead of forcing it.

## Git

- Work on a branch (`feat/...`, `fix/...`), never straight on `main`. It gets there through a PR.
- The user opens and merges the PRs. Write the title and description when asked, but never create or merge one.
- Commit after each working step, one topic per commit. Each commit builds and passes the tests on its own.
- Never push, tag or release unless the user asks.
- The author comes from this repo's git config. Don't change it.
- Subject: `Area: what changes for whoever plays or develops`, with no final period. Body: what was wrong and why it is done this way.

  ```text
  Keyboard: P1's keys no longer move a guest who closes a menu
  ```

- PRs go to this fork (`origin`), not to the original `zortos293/Couchcraft`, and are merged with a merge commit to keep the history.

## Documents to keep up to date, in the same piece of work

| When this changes | Update |
| --- | --- |
| Something is found, or left for later | `docs/ESTADO.md` |
| Something is solved | Out of `docs/ESTADO.md`, and into the version it belongs to in `docs/CAMBIOS.md` |
| A button or a shortcut | `docs/CONTROLES.md` and the README |
| A setting | `docs/AJUSTES.md` (short and simple) and the README |
| How Minecraft, Sodium or Iris behave | `docs/PORTING-26.4.1.md` |
| A mod is tried, or stops working | `docs/MODS.md` and the lists of `config/mods/` |
| Commands or structure | `CLAUDE.md` and these rules |
