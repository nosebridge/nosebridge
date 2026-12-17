# Phone SDK (`packages/native`)

Expo modules bridging the Meta Wearables Device Access Toolkit (DAT), one npm package per DAT
module. Plan, status and the native build pitfalls already solved:
[docs/native/PLAN.md](../../docs/native/PLAN.md). Read them before changing podspecs,
`core/ios/nosebridge_dat.rb` or the config plugin.

## Layout

- `<name>/src`: TypeScript API (one package per DAT module)
- `<name>/ios`: Swift (Expo Modules API) + podspec
- `<name>/android`: Kotlin (Expo Modules API) + `build.gradle`
- `core/plugin`: Expo config plugin (Info.plist, entitlements, manifest, Xcode project)
- `camera/native-tests`: macOS checks for the MP4 recorder (`pnpm --filter @nosebridge/camera test:native`)

`core`, `camera`, `display` and `mock-device` share one version (Changesets `fixed` group).
`inputs`, `motion` and `speech` wrap features Meta marks "dev and beta only"; they are versioned on
their own and stay 0.x.

## Conventions

- Match the exact native signatures: run `pnpm sdk-reference` and read
  `.sdk-reference/<version>/ios/*.swiftinterface` and `.sdk-reference/<version>/android/*.md`.
- JS enums are camelCase string unions; error codes are `SCREAMING_SNAKE` shared by both platforms
  (`core/src/errors.ts`). iOS maps them in `NBException.swift`, Android in `NBException.kt`.
- Native handles are Expo `SharedObject`s. Capability modules take core's session object
  (`NBDeviceSession`) as an argument.
- Never register a DAT listener while holding a lock its callback takes: the SDK calls listeners
  synchronously with the current value.
- Keep frames out of JS: render natively, use the `NBFrameConsumer` hook, or a frame processor
  (a worklet that gets a small scaled copy of the pixels).
- Behaviour must match on iOS and Android; document any difference.
- Never commit Meta's binaries or reference docs.
- A public API change also updates the example app (`apps/phone-example`) and the README.
