# 0001: Platform structure, build and release

Status: accepted · Date: 2026-12-17

## Context

Nosebridge started as Expo modules for Meta's Wearables Device Access Toolkit (DAT). It is
becoming a platform for Meta glasses apps, the way Expo is for React Native: phone SDK, glasses web
libraries, CLI, project templates, docs, playground and hosted services. This record fixes how this
repository is organized, built, tested and released so it scales to all of them.

## Decisions

| #   | Decision                                                                                                                                                                             |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| D1  | This repository is public and is the complete open-source platform: everything a developer installs, runs or builds on lives here.                                                   |
| D2  | Hosted services (APIs, dashboard, infrastructure, the cloud CLI) live in a separate private repository. Nobody self-hosts them.                                                      |
| D3  | The `nosebridge` CLI and `create-nosebridge-app` live here: they change together with the SDK manifest, templates and validation rules.                                              |
| D4  | Cloud commands (`login`, `deploy`, keys, logs) are a separate package released from the cloud repository and always run at `@latest`; `nosebridge deploy` hands off to it.           |
| D5  | The two repositories talk only through a versioned OpenAPI contract, published as `@nosebridge/cloud-api`. Tests here use mocks generated from it, so they never need cloud secrets. |
| D6  | pnpm workspaces + Turborepo.                                                                                                                                                         |
| D7  | Directories group by domain; npm names stay flat (`packages/native/camera` is `@nosebridge/camera`).                                                                                 |
| D8  | Issues and pull requests are separated by `area:` labels and issue forms, not by repositories.                                                                                       |
| D9  | No infrastructure code here: the sites are uploaded as built files to hosting managed elsewhere.                                                                                     |

## Layout

```
apps/            deployables and internal apps (private, never published)
  www/             nosebridge.dev: landing, blog, changelog, showcase, /r registry
  docs/            docs.nosebridge.dev
  playground/      play.nosebridge.dev
  phone-example/   Expo kitchen-sink app + Maestro E2E
  glasses-example/ every theme and block at 600×600 + visual tests
packages/        everything published to npm
  native/          Expo modules for phone apps (core, camera, display, mock-device, inputs, motion, speech)
  web/             libraries that run on the glasses (ui, auth, ai, validate)
  tools/           cli (nosebridge), create-app (create-nosebridge-app), sdk (compatibility manifest)
templates/       create-nosebridge-app templates (phone-app, glasses-web, both)
examples/        small focused examples
tooling/         private shared config (@nosebridge/tsconfig, presets) and repo scripts
docs/            internal notes and these records
```

- An area is created when its first package is, with its `AGENTS.md`, issue-form option, `area:`
  label, labeler rule and CODEOWNERS line. No empty placeholder packages.
- Templates and examples are workspace members using `workspace:^`, so every pull request builds
  them against current source. `create-nosebridge-app` replaces `workspace:^` with the SDK
  manifest's versions when it scaffolds a project.
- The shadcn registry is a build output of `packages/web/ui`, copied into `apps/www/dist/r`.
  Generated files are never committed.

## Build and cache

- **Workspace consumers read source.** Each package's `exports` lists a `@nosebridge/source`
  condition first, pointing at `src/`. TypeScript (`customConditions`), Metro, Vite and the test
  runners enable it, so `typecheck`, `test` and `dev` don't wait for upstream builds. npm
  consumers never see the condition; package builds turn it off.
- **Turbo's transit-node pattern** keeps the cache correct without `^build`:
  `transit` depends on `^transit`, and `typecheck` and `test` depend on `transit`.
- **Per-package `turbo.json`** with precise inputs (`$TURBO_DEFAULT$` minus tests, markdown and
  native folders for JS builds); strict env: anything a task reads is declared in `env`.
- **Remote cache** with signed artifacts; read-only for pull requests from forks.
- **Builders:** native packages build with `tsc`; web, tools and other Node packages with `tsdown`
  (`isolatedDeclarations`) and test with Vitest. React Native code tests with `jest-expo`.
- **pnpm:** named catalogs per stack (`expo`, `web`, `node`) that upgrade independently. CI
  installs the whole workspace for now; jobs switch to filtered installs once the web and tools
  stacks make the full install slow.

## CI

```
plan ─► js        lint; build, typecheck, test for affected packages
     ├► android   when the Android native fingerprint has no green build yet
     ├► ios-e2e   when the example app or anything it depends on changed
     ├► templates create → install → build, when tools, templates or packages changed
     ├► sites     build + preview, when a site or its dependencies changed
     └► ci-ok     always runs; the single required check
```

`templates` and `sites` are added with the first template and the first site.

- `plan` computes affected packages with `turbo ls --affected` against the pull request base (or
  the previous `main` commit); the list includes dependents. A change to the CI workflow or the
  setup action runs every job.
- **Android** is skipped when its native fingerprint (`@expo/fingerprint`) already built green:
  after a green build the job saves an empty cache entry keyed on the fingerprint, and `plan`
  looks the key up. JS-only changes keep the fingerprint. Entries saved on `main` serve every
  pull request; entries saved on a pull request serve that pull request's later pushes.
- **iOS E2E** runs whenever the example app is affected, fingerprint or not: the Maestro flows
  test the JS too.
- Native jobs cache Gradle (dependencies and build cache, written from `main` only), CocoaPods
  and Swift packages. No ccache: React Native ships its core prebuilt, so little C++ is compiled.
- One composite action (`.github/actions/setup`) installs pnpm, Node, dependencies and Turbo's
  cache: the remote cache when `TURBO_TOKEN` (secret) and `TURBO_TEAM` / `TURBO_API` (variables)
  are set, plus a per-job local cache in `actions/cache`. The release job uses no Turbo cache.
- Actions are pinned to commit SHAs.

## Releases

- Changesets. Groups: the stable native packages are `fixed` (they move with DAT); experimental
  native packages are independent 0.x; web packages form their own `fixed` group; tools are
  independent.
- SDK versions: the SDK number is the major version of the `nosebridge` package, which carries the
  compatibility manifest (package versions, DAT, glasses software, Meta AI app, Expo, React Native,
  Meta UI Toolkit). The docs table, `nosebridge install` and `nosebridge doctor` read it.
- npm trusted publishing (OIDC, no tokens) with provenance, from `release.yml`.

## Collaboration

- Pull requests: Conventional Commit titles, squash-merged, linear history, one required check
  (`ci-ok`).
- Issues: forms with a required Area field; a workflow turns it into an `area:` label.
- Pull requests get `area:`, `pkg:` and `platform:` labels from the labeler, on `pull_request`
  (GitHub blocks `pull_request_target` in public repositories by default); fork pull requests are
  labeled by hand.
- CODEOWNERS per area.

## Open

- **Remote cache host:** a self-hosted cache (managed with the cloud infrastructure) or Vercel's.
- **SDK versioning** details are settled when the `nosebridge` package ships.
