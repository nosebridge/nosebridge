# Nosebridge: notes for contributors and coding agents

Expo modules bridging the Meta Wearables Device Access Toolkit (DAT). Plan and status:
[docs/native/PLAN.md](docs/native/PLAN.md), including the native build pitfalls already solved. Read them before
changing podspecs, `packages/native/core/ios/nosebridge_dat.rb` or the config plugin.

## Layout

- `packages/native/<name>/src`: TypeScript API (one package per DAT module)
- `packages/native/<name>/ios`: Swift (Expo Modules API) + podspec
- `packages/native/<name>/android`: Kotlin (Expo Modules API) + `build.gradle`
- `packages/native/core/plugin`: Expo config plugin (Info.plist, entitlements, manifest, Xcode project)
- `apps/phone-example`: example app using every package; part of the documentation, so keep its code
  commented and readable (`src/ui` is app-only design code). Its colours in `src/ui/theme.ts`
  follow the Nosebridge brand tokens; its icon and splash images are rendered from the logo mark
- `tooling/scripts`: repo scripts (`fetch-sdk-reference.sh`, `npm-trust.sh`)
- `docs`: internal notes (`docs/native/PLAN.md`), not the user docs

The docs site ([docs.nosebridge.dev](https://docs.nosebridge.dev)) and the landing page
([nosebridge.dev](https://nosebridge.dev)) are not in this repository yet. When a public API
changes, say so in the pull request so their pages get updated.

## Conventions

- Match the exact native signatures: run `pnpm sdk-reference` and read
  `.sdk-reference/<version>/ios/*.swiftinterface` and `.sdk-reference/<version>/android/*.md`.
- JS enums are camelCase string unions; error codes are `SCREAMING_SNAKE` shared by both platforms
  (`packages/native/core/src/errors.ts`). iOS maps them in `NBException.swift`, Android in `NBException.kt`.
- Native handles are Expo `SharedObject`s. Capability modules take core's session object
  (`NBDeviceSession`) as an argument.
- Never register a DAT listener while holding a lock its callback takes: the SDK calls listeners
  synchronously with the current value.
- Keep frames out of JS: render natively, use the `NBFrameConsumer` hook, or a frame processor
  (a worklet that gets a small scaled copy of the pixels).
- Never commit Meta's binaries or reference docs.

## Commands

`pnpm build`, `pnpm typecheck`, `pnpm test`, `pnpm lint` (Biome), `pnpm changeset`.

Human-facing contributor guide: [CONTRIBUTING.md](CONTRIBUTING.md); keep it in step with this file.
Releases: a changeset per user-visible package change; `.github/workflows/release.yml` opens the
version pull request and publishes to npm when it merges.
