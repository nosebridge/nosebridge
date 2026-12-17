# Nosebridge: notes for contributors and coding agents

Nosebridge is the open-source platform for building apps for Meta's AI glasses: the phone SDK
(Expo modules for Meta's Wearables Device Access Toolkit) today, and glasses web libraries, a CLI,
templates and examples as they ship. The structure, the build and the release rules are decided in
[docs/decisions/0001-platform-structure.md](docs/decisions/0001-platform-structure.md).

Each area has its own `AGENTS.md` with the rules for working there. Read it before changing code in
that area.

## Layout

| Path                 | What's there                                               | Guide                                                        |
| -------------------- | ---------------------------------------------------------- | ------------------------------------------------------------ |
| `packages/native/*`  | Phone SDK: Expo modules, published as `@nosebridge/<name>` | [packages/native/AGENTS.md](packages/native/AGENTS.md)       |
| `apps/phone-example` | Expo app using every native package; Maestro E2E flows     | [apps/phone-example/AGENTS.md](apps/phone-example/AGENTS.md) |
| `tooling/`           | Private shared config and repo scripts                     | this file                                                    |
| `docs/`              | Internal notes and decisions (ADRs), not the user docs     | [docs/README.md](docs/README.md)                             |

Planned areas, created only when their work starts (no empty placeholder packages):
`packages/web/*` (glasses web libraries), `packages/tools/*` (`nosebridge` CLI,
`create-nosebridge-app`, SDK manifest), `apps/www`, `apps/docs`, `apps/playground`,
`apps/glasses-example`, `templates/*`, `examples/*`.

The docs site ([docs.nosebridge.dev](https://docs.nosebridge.dev)) and the landing page
([nosebridge.dev](https://nosebridge.dev)) are not in this repository yet. When a public API
changes, say so in the pull request so their pages get updated.

## Repository rules

- **Public by default.** Everything a developer installs, runs or builds on lives here. Hosted
  services live in a separate private repository and are reached only through their published
  API client.
- **Directories group by domain; npm names stay flat:** `packages/native/camera` is
  `@nosebridge/camera`.
- **A new area** gets its folder, `AGENTS.md`, issue-form option, `area:` label, labeler rule and
  CODEOWNERS line in the same pull request that adds its first package.
- **Pull requests** have a Conventional Commit title and are squash-merged. They get `area:`
  labels from the labeler; issues get them from the Area field of the issue forms.

## Commands

`pnpm build`, `pnpm typecheck`, `pnpm test`, `pnpm lint` (Biome), `pnpm format`, `pnpm changeset`.

Workspace packages resolve each other's `src/` through the `@nosebridge/source` export condition
(`tooling/tsconfig`), so `typecheck` and `test` never wait for builds. Run `pnpm build` before
`expo prebuild` or a native build: the config plugin and npm consumers use `build/`. Versions shared
by several packages come from the named catalogs in `pnpm-workspace.yaml` (`catalog:expo`,
`catalog:node`).

Human-facing contributor guide: [CONTRIBUTING.md](CONTRIBUTING.md); keep it in step with this file.
Releases: a changeset per user-visible package change; `.github/workflows/release.yml` opens the
version pull request and publishes to npm when it merges.
