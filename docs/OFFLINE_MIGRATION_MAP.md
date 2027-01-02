# Offline iPhone Migration Map

This document records code-level findings from the current `master` source. It is intentionally separate from gameplay code so the online game is not broken by an untested offline switch.

## Verified entry and startup flow

- Game entry point: `core/src/main/java/com/dang/dragonboy/he_thong/Main.java`.
- `Main.create()` opens `ManHinhKhoiDong`, then loads a previously saved user and calls `ApiService.getProfile(token)` to validate the remote session.
- `Main.dispose()` sends inventory through `ApiItemService.saveItems(...)`, sends player state through `ApiService.saveGameAsync(...)`, and disconnects the remote socket.
- Therefore, merely skipping login is not enough: the shutdown path itself still attempts remote persistence.

## Existing local storage (not a complete offline save)

- `du_lieu/LocalStorage.java` writes `DragonBoy/user_data.json` using LibGDX local files.
- It currently stores only `lastUsername` and `access_token`.
- It is an authentication cache, not a full character save. It stores no inventory, equipment, currency, skills, map position, NPC state, or progression.
- Offline mode must not treat an old remote access token as a local player identity.

## Remote dependencies confirmed

- `he_thong/AppConfig.java` loads `/secrets.properties` and throws if that resource is missing.
- `network/ApiService.java` builds its base URL from `AppConfig.get("api.base.url")` and contains HTTP auth/profile/game-save calls.
- `websocket/GameSocket.java` connects to the configured Socket.IO endpoint and starts the Go socket service; its reconnect path calls the remote `/game/play` endpoint.
- `giao_dien_ngoai/ManHinhChonMayChu.java` presents remote universe/server choices and routes into `ManHinhMenu`; it does not currently provide a local single-player server.
- `giao_dien_ngoai/ManHinhKhoiDong.java` checks a remote GitHub version manifest and can download a desktop JAR. This updater is not an iOS app-update mechanism and must not run in an iPhone build.

## Safe implementation sequence

1. Add an explicit platform/game-mode configuration with online mode remaining the default.
2. Create a local profile model and versioned save repository using LibGDX's app-private local storage. Do not serialize tokens or secrets into the offline profile.
3. Add a local first-run owner profile and local owner-only admin authorization. Clearly document that this is local-device administration, not a remotely secure server identity.
4. Introduce interfaces for profile, inventory, game progression, map/NPC data, and player actions. Keep online implementations as adapters; add local implementations only where the gameplay rules/data actually exist.
5. Trace every gameplay screen and action for HTTP/Socket.IO dependencies. Disable or replace online-only multiplayer features (trade, player presence, remote chat, payments, gift-code validation) in local mode rather than silently failing.
6. Add an iOS backend/launcher only after checking the exact LibGDX version, Box2D/FreeType/controllers native dependencies, asset compatibility, and RoboVM/MobiVM build requirements.
7. Build on a macOS CI runner, sign with a valid Apple distribution/development identity and provisioning profile, then test on a real iPhone with Wi-Fi and cellular data disabled.

## iOS status

- Root `settings.gradle` includes `lwjgl3`, `html`, `core`, and `android`; no iOS module is included.
- The existing desktop launcher uses LWJGL3 and cannot be repackaged as an iOS app.
- Android native libraries in `android/build.gradle` are Android ABIs and are not iOS native libraries.
- A previous unsigned IPA attempt is not evidence of a valid installable iOS build. A properly signed build and real-device installation test are required.

## Scope and non-goals

- Preserve the existing online branch and online behavior.
- Do not change KIỆT WATCH or any other project.
- Do not connect this offline client to the original author's production server.
- Do not claim the app is offline-ready until a complete gameplay loop works with networking disabled and saves survive app termination.

## First offline code foundation added

- Added `du_lieu/LocalOfflineProfile.java`: a versioned local owner-profile model with a generated local owner ID and the `OWNER_ADMIN` role.
- Added `du_lieu/LocalOfflineStorage.java`: first-run creation and local save/load under `DragonBoy/offline_owner.json`; it does not reuse or persist online access tokens.
- This foundation is not yet connected to `Main`, the character model, inventory, or gameplay screens. It does not yet make the game playable offline.
- The local owner role is only a client-side single-device role. It must not be represented as secure server-side administration.
- No compile or iPhone installation test has been run yet.

## Startup and character-construction blockers confirmed

- `ManHinhKhoiDong.show()` starts a remote GitHub version check unconditionally. Its updater uses desktop filesystem paths, downloads a JAR, and launches desktop processes; this path must be replaced, not merely hidden, in the iOS target.
- `Main.create()` calls `ApiService.getProfile(token)` before the normal screen flow. The offline app needs to create a local `UserResponse` (or remove that coupling through a refactor) before existing character constructors can run.
- `DuLieuNguoiChoi` constructor reads its character name, strength, currency and web-item data from `State_Management.getUserResponse()`, rather than taking all of those values from its parameters.
- `NhanVat` constructor also reads starting x/y from `State_Management.getUserResponse()`. Therefore the local profile class alone cannot boot a character; a complete local character bootstrap and map selection path are required.
- Item restoration currently depends on constructing runtime `Item` objects (which allocate textures) and calling equipment helpers through `VeHUD`. A durable save format must store item data only and restore it after the HUD/assets are initialized.
- Because the current constructors and startup path have these cross-dependencies, no speculative patch was made to `Main` or the gameplay screens. The online branch remains untouched.

## Local identity compatibility bridge added

- Added `UserResponse.createOfflineOwner(...)` to create the minimal local identity shape expected by legacy character code, with zero starting currency/power and an empty web-item list.
- Added `LocalOfflineBootstrap.initialize(...)` to load/create the app-private owner profile, create that local `UserResponse`, install it in `State_Management`, and clear the online token.
- These classes are currently an isolated bootstrap bridge. `Main.create()` has NOT yet been switched to call it, the splash/login/menu flow is NOT yet bypassed, and shutdown autosave/network calls are NOT yet isolated.
- No compile, gameplay launch, offline-network-disabled test, or iPhone build has been run.


## Implementation progress — 2027-01-02

A guarded offline-mode foundation has now been added on this branch:

- `State_Management` exposes an explicit offline-mode flag.
- `LocalOfflineBootstrap.initialize(...)` enables that flag only after successfully loading/creating a valid local owner profile.
- `DuLieuNguoiChoi` skips its periodic remote character save, remote disciple creation call, and socket-based item write while offline mode is active.
- `Main.dispose()` skips remote item save, remote character save, trade cancellation, and socket disconnect while offline mode is active.
- Added `.github/workflows/offline-core-check.yml` to compile `:core:compileJava` on pushes to this branch.

Important limitations remain:

- The bootstrap is not yet wired into `Main.create()`; therefore this does not yet start the game in offline mode.
- The current startup screen still performs the desktop-oriented online version check.
- Character, inventory, equipment, disciple, map and progression data are not yet persisted as a complete local save.
- Other API/socket call sites throughout gameplay still require audit and offline replacements.
- The repository still has no `ios` Gradle module or iOS launcher.
- No successful compile result or iPhone test is claimed until the workflow completes and the app is tested with all network connections disabled.

This commit is an isolation/safety layer, not a playable offline release.
