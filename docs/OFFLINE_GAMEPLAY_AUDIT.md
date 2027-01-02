# Offline Gameplay Audit — 2027-01-02

This audit is for `offline/ios-private-singleplayer` only. The online branch is intentionally unchanged.

## Confirmed from the current client source

- `VeHUD.clickAttack()` is not a combat implementation. It only approaches/interacts with the currently selected NPC.
- `VeHUD.clickChangeTarget()` selects NPCs from the current map; it does not select monsters.
- The Java source tree has no dedicated monster/enemy runtime class or local monster manager. Monster state and combat are therefore not available as a reusable local subsystem in this client.
- Character skill descriptions and progression exist in `NhanVat`, but the presence of skill data does not implement enemy targeting, hit detection, enemy HP, damage resolution, loot, or XP rewards.
- Current offline map population is only explicitly implemented for map ID 1 (Nhà Gôhan). Maps 2 and 3 have terrain definitions, but no offline monster population or verified local quest loop.
- Map transition screens still contain calls to `GameSocket.guiSetMap(...)`; those must remain harmless through the offline guards and must be tested with all networking disabled.

## Required implementation before calling this playable

1. Define a local monster model (identity, map position, HP/max HP, movement, attack range, respawn state).
2. Add deterministic local spawn data for a small starter area, using only assets and sprite metadata already bundled in the repository.
3. Add local target selection that distinguishes monsters from NPCs.
4. Implement hit testing and damage calculation using the player's existing stats/skill levels; do not call server combat APIs.
5. Implement monster attack and player HP loss locally.
6. Award XP/tiềm năng and item drops locally, then persist all changes through the versioned offline save.
7. Add a repeatable gameplay check: spawn -> target -> attack -> defeat -> reward -> save -> restart -> verify progress.
8. Test on a real iPhone with Wi-Fi and cellular data disabled.

## Safety of scope

Do not fake combat by treating NPCs as enemies or showing success messages without changing game state. Do not alter the online branch. The local `OWNER_ADMIN` role remains device-local and is not a secure server administrator identity.

## Build state at audit time

- Latest core compile workflow on commit `128f8cb47b893221398b71da9dfb056a80c22475`: success.
- Latest iOS native package workflow on that commit: pending at the time of this audit.
- Existing iOS artifact from commit `991f1c5` is unsigned validation output, not an installable signed iPhone app.
