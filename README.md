# TruckTrack

[![Build Debug Apps](https://github.com/piskula/TruckerTracker/actions/workflows/build-app.yml/badge.svg)](https://github.com/piskula/TruckerTracker/actions/workflows/build-app.yml)
[![Release App](https://github.com/piskula/TruckerTracker/actions/workflows/release-app.yml/badge.svg)](https://github.com/piskula/TruckerTracker/actions/workflows/release-app.yml)
[![Build Server](https://github.com/piskula/TruckerTracker/actions/workflows/build-server.yml/badge.svg)](https://github.com/piskula/TruckerTracker/actions/workflows/build-server.yml)

Fleet-management monorepo for drivers and mechanics to report and track vehicle issues, manage
vehicles, and sign in via OAuth/OIDC — a Kotlin Multiplatform client (Android + iOS) and a Spring
Boot backend, sharing one contract module of DTOs.

## Contents

- [Architecture](#architecture)
- [Environments](#environments)
- [Repository layout](#repository-layout)
- [Getting started](#getting-started)
- [Continuous integration](#continuous-integration)
- [AI and agent context](#ai-and-agent-context)
- [Contributing](#contributing)
- [Docs](#docs)

## Architecture

### Use Case Diagram

```mermaid
flowchart LR
    Driver(["Driver"])
    Mechanic(["Mechanic"])
    User(["All Users"]) -.->|can be| Driver
    User(["All Users"]) -.->|can be| Mechanic

    subgraph flow["Issue Flow"]
        CI["Create Issue"]
        SI["Start Issue<br/>(when OPEN)"]
        AI["Assign To Me<br/>(when not OPEN)"]
        RI["Resolve Issue"]
    end

    subgraph read["Issue Read"]
        IR1["View List"]
        IR2["View Detail"]
        IR3["View History"]
    end

    subgraph attach["Issue Attachment Management"]
        IA1["Upload Photo"]
        IA2["View Photo"]
    end

    subgraph write["Issue Write"]
        IW1["Add Comment"]
    end

    subgraph vehicles["Vehicle Read"]
        BV["Browse Vehicles"]
    end


    User --> vehicles
    User --> attach
    User --> write
    User --> read
    Driver --> CI
    Mechanic --> SI & RI & AI
```

### Issue Lifecycle

```mermaid
stateDiagram-v2
    [*] --> OPEN : Driver creates issue
    OPEN --> IN_PROGRESS : Mechanic starts issue
    IN_PROGRESS --> IN_PROGRESS : Mechanic assigns to themselves
    IN_PROGRESS --> RESOLVED : Mechanic resolves issue
    RESOLVED --> [*]
```

### Component Diagram

```mermaid
flowchart TD
    User(["User"])

    subgraph Mobile["Mobile App"]
        MobileApp["Android & iOS<br/>Kotlin / Compose Multiplatform"]
    end

    subgraph BrowserApp["Administration Web"]
        Angular["Angular SPA"]
    end

    subgraph Backend["Backend"]
        direction LR
        API["REST API<br/>Spring Boot / Kotlin"]
        DB[("PostgreSQL")]
        Files["File Storage<br/>S3-compatible"]
    end

    subgraph AuthServer["Authorization Server"]
        direction LR
        Keycloak["Keycloak<br/>OAuth 2.0 / OIDC"]
        AuthDB[("PostgreSQL")]
    end

    User --> MobileApp
    User --> Angular
    MobileApp --> API
    Angular --> API
    API --> DB & Files
    MobileApp -.->|OIDC| Keycloak
    Angular -.->|OIDC| Keycloak
    API -.->|validates tokens| Keycloak
    Keycloak --> AuthDB
```

## Environments

| | Staging | Prod |
|---|---|---|
| Backend API | [tt.momosi.org](https://tt.momosi.org/) | [transroute.org](https://transroute.org/) |
| Keycloak realm | [sso.momosi.org/realms/trucktrack](https://sso.momosi.org/realms/trucktrack/) | [sso.transroute.org/realms/transroute](https://sso.transroute.org/realms/transroute/) |
| Keycloak admin console | [sso.momosi.org/admin/trucktrack/console](https://sso.momosi.org/admin/trucktrack/console/) | [sso.transroute.org/admin/transroute/console](https://sso.transroute.org/admin/transroute/console/) |

User accounts and roles (`DRIVER` / `MECHANIC`) are managed in the Keycloak admin console.

## Repository layout

Three independent Gradle builds, orchestrated from the repo root as a **composite build**:

```
/
  settings.gradle.kts   ← thin orchestrator: includeBuild("app"), includeBuild("server"), includeBuild("shared")
  gradle/libs.versions.toml   ← single version catalog, shared by all three builds
  app/       ← Kotlin Multiplatform client (Android + iOS) — own settings.gradle.kts
  server/    ← Spring Boot backend — own settings.gradle.kts
  shared/    ← KMP contract module: DTOs used by both app/ and server/ — own settings.gradle.kts
```

Each is a fully self-contained Gradle build (own `gradlew`, own `settings.gradle.kts`) — not a
subproject of one giant build. This is deliberate: mixing the client's `kotlin.multiplatform`
plugin and the server's plain `kotlin.jvm` plugin in one shared build classpath triggers a
reproducible Kotlin 2.4.0 / Gradle 9.6.0 crash. Keeping the three builds structurally separate,
connected only by Gradle's composite-build dependency substitution, avoids it entirely.

| Part | What it is | Details |
|---|---|---|
| `app/` | Kotlin Multiplatform client — Compose Multiplatform UI, targets Android + iOS | `app/README.md` |
| `server/` | Spring Boot 4 backend — REST API, JPA/PostgreSQL, Keycloak auth | `server/README.md` |
| `shared/` | Contract module — `@Serializable` DTOs/enums consumed by both sides | `shared/README.md` |

## Getting started

Building everything at once, from the repo root:

```bash
./gradlew :app:app:android:assembleStagingDebug :server:module-server:bootJar
```

For day-to-day work you'll usually want just one side:

- **Client work** — `cd app && ./gradlew ...`, a fully independent build that doesn't need
  `server/` or the repo root at all. See `app/README.md` for prerequisites, build/run
  instructions, and releasing.
- **Server work** — `cd server && ./gradlew ...`. See `server/README.md` for prerequisites
  (Docker for local Postgres/MinIO) and run instructions.
- **Opening in an IDE** — open the repo root for the full linked composite workspace, or open
  `app/` (or `server/`) alone for a faster, decoupled single-purpose workspace.

## Continuous integration

| Trigger | Result |
|---|---|
| Pull request | Applicable build and static checks; no backend deployment |
| Push to `main` | Applicable CI, automatic staging backend deployment, mobile debug distribution |
| Push `server-X.Y.Z` | Checked, versioned server JAR + checksum on GitHub Releases, then production deployment |
| Push `mobile-X.Y.Z` | Signed mobile release, Firebase distribution, Google Play internal track and TestFlight when configured |

Signed iOS archives generate and upload dSYMs to Firebase Crashlytics for both `main` Debug
deployments and tagged Release builds. A missing or empty app dSYM fails the archive action
before distribution. Unsigned Simulator fallback builds do not upload symbols.

Release tags must point to a commit already on `main`; server and mobile versions advance
independently. Each release includes component-specific notes and its source commit.
After merging, tag the desired commit:

```bash
git fetch origin main --tags
git tag server-1.2.3 origin/main
git push origin server-1.2.3
git tag mobile-1.2.3 origin/main
git push origin mobile-1.2.3
```

Push only the component you intend to release. Legacy `vX.Y.Z` tags no longer trigger releases;
mobile numbering continues from them. Public app-store rollout remains manual.
See [server setup and deployment](server/README.md#continuous-integration) for required
`staging` / `production` environments and [mobile releasing](app/README.md#releasing) for signing
and distribution secrets. Infrastructure and VM scripts live in
[`piskula/truckTrack-devOps`](https://github.com/piskula/truckTrack-devOps); release workflows live here.

## AI and agent context

Project context is hierarchical and single-sourced so Claude Code and GitHub Copilot receive the
same guidance without loading every module's details into every task:

| Layer | Purpose |
|---|---|
| Root and nested `AGENTS.md` files | Canonical repo and module instructions, loaded for the affected area |
| Root and nested `CLAUDE.md` files | One-line Claude Code imports of the sibling `AGENTS.md` |
| `.github/copilot-instructions.md` | Thin Copilot entry point to the same `AGENTS.md` hierarchy |
| `app/.claude/skills/` | Client-specific Agent Skills loaded on demand by both Claude Code and Copilot |
| `.mcp.json` | Shared Firebase MCP configuration for Claude Code and Copilot CLI |

## Contributing

- Read [AI and agent context](#ai-and-agent-context) before changing project instructions or
  reusable Agent Skills.
- Run `./gradlew spotlessApply` inside `app/` to auto-format before committing (ktlint +
  compose-rules-ktlint). `server/` doesn't have Spotless configured yet.
- `app/.claude/skills/` has reusable workflows for common client tasks (scaffolding a feature
  module, adding a screen, fixing Spotless violations, diagnosing CI failures, cutting a release,
  onboarding a new machine, managing iOS signing) — scoped to `app/` since all are client-specific.

## Security — this repository is public

`piskula/TruckerTracker` is a **public** GitHub repository. Never commit secret values,
log decoded secret content in CI, or hardcode environment-specific identifiers into tracked files.
See `AGENTS.md`'s "Security — This Repository Is Public" section for the full policy.

## Docs

- **`AGENTS.md`** — monorepo layout, repo-wide security policy, pointers to each part's own docs.
- **`.github/copilot-instructions.md`** — Copilot adapter for the canonical `AGENTS.md` hierarchy.
- **`app/AGENTS.md`**, **`server/AGENTS.md`**, **`shared/AGENTS.md`** — module structure,
  dependency rules, architecture (MVVM for the client), coding conventions for each part.
- **`app/README.md`** — client tech stack, getting started, CI, project structure, testing,
  releasing.
- **`server/README.md`** — server tech stack, getting started, project structure, configuration.
- **`shared/README.md`** — what the contract module is, why it exists, how to consume it.
- **`docs/TODO.md`** — product feature backlog.
- **`app/.claude/skills/`** — reusable agent workflows, including `setup-local-tools` for
  onboarding a new machine.
