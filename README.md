# Morph

Multi-loader build of Morph for Minecraft 1.21.1. One repo builds both:

| MC     | Fabric | NeoForge | Java |
|--------|--------|----------|------|
| 1.21.1 | yes    | yes      | 21   |

## Layout

```
common-1.21.1/       shared, loader-agnostic code (source-only, compiled by each loader module)
fabric-1.21.1/       Fabric entrypoint + platform impl
neoforge-1.21.1/     NeoForge entrypoint + platform impl
```

Common code never touches loader APIs. Anything loader-specific goes behind the
`PlatformHelper` ServiceLoader interface in `common-1.21.1/.../platform/` — each loader
module provides an implementation and registers it in `META-INF/services/`. Add more
capabilities (networking, config, events) the same way.

The loader modules don't depend on the common jar — they add the common module's source
directories to their own source set and compile everything together, so there is no runtime
common artifact to ship.

## Commands

```
./gradlew build
./gradlew :fabric-1.21.1:runClient
./gradlew :neoforge-1.21.1:runClient
```

Jars land in `<module>/build/libs/`.

IntelliJ users: `.run/` ships shared run configurations for both loaders' `runClient`,
so they show up in the run dropdown as soon as the project is opened.

## CI / publishing

Forgejo Actions workflows in `.forgejo/workflows/`:

- `build.yml` — builds both loader jars on every push/PR and stashes them as artifacts.
- `publish.yml` — on a `v*` tag: builds the matrix, publishes to Modrinth/CurseForge
  (mc-publish), publishes both modules to the Forgejo Maven, creates a Forgejo release with
  the jars attached, and announces it via the Discord bot. A `workflow_dispatch` run stops
  after the build step (dry run).

Both read `mod_id`/`mod_name`/`mod_group_id` from `gradle.properties` at runtime. Required
repo secrets for publishing: `MODRINTH_PROJECT_ID`, `MODRINTH_TOKEN`, `CURSEFORGE_PROJECT_ID`,
`CURSEFORGE_TOKEN`, `MAVEN_PUBLISH_TOKEN`, `DISCORD_RELEASE_WEBHOOK_SECRET`. Delete the
steps/jobs this project doesn't use (e.g. `notify-discord`, or the mc-publish step before the
first public release).

Release notes come from `CHANGELOG.md`: keep one `## vX.Y.Z` section per release — the
pipeline extracts the section matching the pushed tag.

## Version notes

- Versions are pinned in `gradle.properties`.
- Fabric 1.21.1 uses the `fabric-loom-remap` plugin with Mojang mappings — the stock plugin
  refuses Mojang mappings in a non-obfuscated multi-loader workspace.
- Mixin `compatibilityLevel`: `JAVA_21`.
- Publishing: `publish` pushes to `mavenRepoPath` (defaults to `build/maven-repo`) and to the
  Forgejo maven if `forgejoActor`/`forgejoToken` (or the env vars) are set.

## Credits

Structure follows [jaredlll08/MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template),
adapted from the multi-version template with patterns from EmbersTextAPI. Original Morph mod
by iChun; this port continues from the Morph V2 (1.21.1 NeoForge) codebase.
