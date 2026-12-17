# @nosebridge/tsconfig

Private TypeScript presets for this workspace. The root `package.json` depends on it, so every
package resolves `@nosebridge/tsconfig/<preset>.json` without listing it, and published packages
don't mention it.

| Preset          | For                                                                                                                                                                             |
| --------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `base.json`     | Every package's `tsconfig.json`. Resolves workspace packages to their `src/` through the `@nosebridge/source` export condition, so typechecking never waits for upstream builds |
| `build.json`    | Added to a package's `tsconfig.build.json`. Drops the source condition, so a build reads its dependencies' published `build/` output and only emits its own files               |
| `expo-app.json` | Expo apps, next to `expo/tsconfig.base`                                                                                                                                         |
