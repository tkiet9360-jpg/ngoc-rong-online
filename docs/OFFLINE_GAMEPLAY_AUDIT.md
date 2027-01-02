# Offline Gameplay Audit — 2027-01-02

This audit is for `offline/ios-private-singleplayer` only. The online branch is intentionally unchanged.

## Confirmed from the current client source

- The offline mode has a local profile with the device-local `OWNER_ADMIN` role, local persistence, and guards that avoid the online API/socket paths.
- Offline map population currently creates local NPCs and props on map ID 1 (Nhà Gôhan): Ông Gôhan, a seed tree, a red chest, and a chicken.
- Map ID 2 currently has three **provisional test combat entries** in `LocalOfflineCombat.createStarterAreaMonsters()`: two "Nấm lùn" and one "Chó sói". Their coordinates, HP, damage, range, speed, and XP are prototype values, not verified original game spawn data.
- Local combat has basic target selection, player damage, monster HP/defeat, monster counterattack, XP award, and persistence of defeated monster IDs. It is a prototype loop, not yet equivalent to the original online combat system.
- Character skill descriptions and progression exist in `NhanVat`, but this does not automatically provide offline skill hit detection, energy cost, cooldown, animations, or server-equivalent damage.
- Map transitions and movement must continue to be checked with Wi-Fi and cellular data disabled; compile success alone does not prove runtime offline behavior.

## Bundled asset inventory checked on 2027-01-02

The repository tree contains 2,279 files under `assets/`, grouped into `font`, `gacha`, `hieuung`, `hud`, `kynang`, `map`, `nhacnen`, `nhanvat`, and `vatpham`.

Verified relevant paths include:
- `assets/nhanvat/npc/ong_gohan/` — Ông Gôhan body/head/legs/avatar pieces.
- `assets/nhanvat/npc/dui_ga/1.png` — chicken NPC image.
- `assets/nhanvat/npc/ruong_do/` — red chest images.
- `assets/map/traidat/nha_gohan/` and `assets/map/traidat/chung/` — Earth / Nhà Gôhan terrain and decoration images.
- `assets/nhanvat/traidat/`, `assets/nhanvat/namek/`, and `assets/nhanvat/xayda/` — player character/avatar and equipment assets.

The checked asset paths do **not** currently identify a clearly named, verified monster sprite directory or source metadata for "Nấm lùn" / "Chó sói". The presence of many numbered item and character PNGs is not enough to safely identify them as enemy sprites. Do not wire arbitrary numbered images as monsters. The provisional map-2 combat entries should remain clearly marked as test data until their real sprite IDs, animation frames, and spawn metadata are confirmed from the source asset pack or source code.

## Required implementation before calling this fully playable

1. Identify verified monster sprite IDs, frame layout, animation states, and map spawn metadata from the original assets/source.
2. Replace provisional map-2 test entries with verified local spawn data.
3. Add local monster movement/chasing and collision/terrain boundaries.
4. Complete local targeting, hit testing, player HP/KI costs, skill cooldowns, and animation feedback.
5. Implement local loot/item drops and a balanced XP/tiềm năng progression loop.
6. Add a repeatable gameplay check: spawn -> target -> attack -> defeat -> reward -> save -> restart -> verify progress.
7. Test on a real iPhone with both Wi-Fi and cellular data disabled.

## Safety of scope

Do not fake combat by treating NPCs as enemies or showing success messages without changing game state. Do not alter the online branch. The local `OWNER_ADMIN` role is device-local only; it is not a secure administrator identity for an online server.

## Build and install status

- Core compile has passed on the latest code commit recorded in the project history.
- The latest iOS package workflow failed before a macOS runner was assigned; there was no compiler/build log proving a source failure.
- An earlier unsigned IPA artifact is only a packaging validation output. It is not installable on iPhone without valid Apple signing.
