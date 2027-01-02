# Offline iPhone Port — Technical Audit

## Current verified baseline

- The repository's root Gradle settings currently include only `lwjgl3`, `html`, `core`, and `android`.
- There is no `ios` Gradle module included in the root build.
- The checked-in project README describes a Java/LibGDX multiplayer client that connects to remote HTTPS/WSS API endpoints.
- The README's setup instructions require backend URL configuration and describe server connectivity; this is not an offline single-player implementation.
- The README describes the project as a fan-made learning/research recreation. Preserve upstream license notices and verify the license of every separately sourced backend component before reuse.

## Target

Create a genuinely local single-player mode for an iPhone build:

1. Keep the existing online client path intact.
2. Introduce a local game-services boundary so single-player gameplay does not require API Gateway, WebSocket, or remote database access.
3. Persist the local player's save data on-device.
4. Add a first-run owner/admin identity with privileged actions enforced in the local game logic (not merely hidden UI controls).
5. Add and validate a real iOS launcher only after confirming the existing LibGDX version, native dependencies, asset pipeline, and signing/build toolchain.
6. Keep any server-side multiplayer work separate; an iPhone app cannot be assumed to host a persistent MMORPG server in the background.

## Required implementation investigation

- Locate the actual game entry point and all API/WebSocket call sites.
- Identify which gameplay systems currently execute locally versus on the remote services.
- Identify authentication, player state, inventory, combat, NPC, map, and save dependencies.
- Check all assets and native libraries for iOS compatibility.
- Establish an iOS build workflow and a signed installation route before claiming an installable IPA exists.

## Acceptance criteria

- The game launches on a supported iPhone/iOS version.
- It can enter and play a single-player session with network access disabled.
- Player progress survives force-quit and device restart.
- The owner/admin role is initialized securely and cannot be granted to another account through ordinary player actions.
- Existing online builds remain unaffected.
- Build logs and a tested installation artifact are available before calling the port complete.

## Important limitation

This document is an audit and implementation plan, not a claim that offline mode or an iOS build has already been implemented. The current root build configuration does not include an iOS target, so the next code change must be based on inspection of the actual game entry point and networking dependencies rather than a blind RoboVM/IPA configuration.
