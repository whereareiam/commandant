# AGENTS.md

Commandant applies definition-driven configuration to Cloud commands. A plugin reads its commands from Cloud's
annotations with `AnnotatedCommands` (or its own parser) and hands them to Commandant, which applies a definition's aliases, usage, permission,
description and cooldown, and registers them. It also builds help pages and pagination, tells senders why
a command failed and enforces cooldowns, in each sender's language: the plugin's Keystone 2 `Messenger` (the cooldowns)
or its reply to a sender, such as `messenger::send` (the exception handlers).

## Modules

- `commandant-api`: what plugins use. The `@Definition` annotation, the `DefinitionAdapter` contract, the
  help and pagination builders, `TranslatableDescription`, the command metadata keys (`key/CommandantKeys`), exception formatting, and Commandant's own texts:
  `message/CommandantMessages` hands out the Semantica `@Messages` interfaces `ExceptionMessages` (`command.error.*`)
  and `HelpMessages` (`command.help.*`, with the group `PaginationMessages`). Their keys name what they are about and
  never the library, because an administrator reads them as file names. The defaults mark words with Semantica's named
  styles only (`semantica { styled }` fails any other tag), so they wear the colours of the plugin that sends them.
  A text begins with a plain word, never a coloured one. A `<good>`, `<warn>` or `<bad>` may mark up to three words, but never stands directly beside another coloured part:
  plain words or punctuation stand between them (`<bad>must</bad> wait <number>3 seconds</number>`). The `semantica-processor` writes the
  `Generated...` classes and the English defaults (`META-INF/semantica/en/command/`) when it compiles; Semantica's Gradle plugin
  exports them into `translations/en/` and `check` fails while that file is behind. Its test fixtures
  (`fixture/TestMessenger`, `TestSender`) give every module's tests a real Keystone messenger whose Semantica
  reads Commandant's defaults. Public API: every change is compatibility-sensitive and needs complete Javadocs.
- `commandant-common`: definition parsing, with descriptions and argument names that refer to a declared text (`WrittenText`), and
  the default help and pagination builders.
- `commandant`: the entry point plugins depend on (`Commandant`, `AnnotatedCommands`, `Help`, `Pagination`), the exception
  handlers (`ExceptionHandlerRegistrar`), the cooldowns (`CommandCooldowns`) and the built-in permission
  formatters (`exception/CloudPermissionFormatters`).
- `commandant-platform/`: a side of Commandant for one platform each, published as `commandant-<platform>`.
  - `platform-neoforge` (`commandant-neoforge`): `CommandHandOver`, for a mod whose commands Cloud registers into the game's Brigadier tree.
    The game reads a command before Cloud does and answers one it cannot run itself ("Unknown or incomplete
    command"); the hand-over listens to NeoForge's `CommandEvent` and gives such a command, when its root is the
    manager's and the sender may see it, to Cloud, so that the plugin's exception handlers answer it; a root the
    sender may use none of stays hidden, as the game hides it. It takes Cloud's manager for NeoForge, or any manager
    with its sender mapper, and hands over until what `register` returns is closed. It compiles against Minecraft and NeoForge through
    ModDevGradle, its tests run inside NeoForge, and its jar is a game library (`FMLModType: GAMELIBRARY`). Cloud
    for NeoForge stays the mod's.
- `build-logic`: the `commandant.java-common` convention every module applies (Java 21, the shared
  `compileOnly` dependencies, a module name per jar, publishing, the version from `VERSION`), and
  `commandant.package-ownership`, which the root project applies.

Every jar loads as a Java module of its own (NeoForge loads each library as one), so no package is shipped by
two modules: a module's classes live in packages only it owns. `check` runs `checkPackageOwnership`, which
fails when two jars ship the same package.

`AnnotatedCommands` exists because Cloud's `AnnotationParser` registers what it parses, while a command must be
registered only after its definition is applied. A plugin writes its commands with Cloud's annotations
(`@Command`, `@Argument`, `@Default`, `@Permission`, `@CommandDescription`, `@Parser`, `@Suggestions`, Cloud's
`@Range`) and Commandant's `@Definition`; Commandant declares no annotations of its own beside `@Definition`.

Commandant brings Cloud along: `cloud-core` (through `commandant-api`) and `cloud-annotations` (through
`commandant`) are `api` dependencies, so a plugin that uses Commandant writes commands without declaring Cloud
itself. A platform's Cloud (`cloud-velocity`, `cloud-neoforge`, ...), `cloud-processors-cooldown` and Lombok stay the
plugin's. Commandant also brings Keystone's API (and Semantica's through it); the plugin builds its own messenger and Semantica, and adds
Commandant's defaults as a layer: `Layer.of(ClasspathSource.of(CommandantMessages.class, configura), Layer.DEFAULTS)`.
Texts are never key strings in code: a text of Commandant's is a method of `CommandantMessages`.

## Build and test

- `./gradlew test build` builds everything and runs the tests; Java 21.
- `./gradlew :commandant-api:translationsExport` rewrites `translations/en/` after a default changed.
- `VERSION=<version> ./gradlew publishToMavenLocal` lets a plugin build against a local version.
- Keystone 2 and Semantica come from `mavenLocal()` until they are published; `gradle/libs.versions.toml`
  names them.

## Pull requests and releases

Build each change in its own `feature/...` branch and merge it into `dev` through a pull request.
Every pull request is checked for its title and label and runs the tests. Publishing a release draft
tags `dev` (tags carry no `v` prefix, for example `0.0.2`), publishes the Maven artifacts and attaches
the jars. A manual run of `Development build` publishes the selected branch as the next
release with the commits since the last one and its commit (`3.0.0-dev.17+a92e014`, devops' `release/version/resolve`): to Maven, and as a GitHub pre-release of that name with the jars and the
changes since the previous pre-release (the release categories of `.github/release-drafter.yml` under
a development heading; the steps are devops' `release/notes/compose`, `release/prerelease/create` and
`release/files/attach`, the last one shared with the release). The workflow token makes it, so it
starts no release workflow and the release draft keeps counting from the last release.

### Release notes

A merged pull request lands in the release draft as `* <title> ([#<number>](<url>))`, under the
category of its label. Readers are plugin developers.

- Titles use `Area: Description`, with a past-tense description of what changed for a plugin:
  `Introduced`, `Changed`, `Fixed`, `Removed`.
- Areas: `Definitions` (parsing and applying definitions: aliases, usage, permissions, descriptions,
  cooldowns), `Help`, `Pagination`, `Exceptions` (exception handling, messages and formatting),
  `Messages` (Commandant's texts and how they are sent). Add an area only for
  something plugins recognise by that name, and add it to this list in the same pull request.
- Never use module or class names such as `Common` or `Builder` as an area.

| Label | Use for |
| --- | --- |
| `feature` | something new for plugins |
| `change` | changed behavior or API |
| `bug` | a fix for a bug that shipped in a release |
| `dependencies` | a library update |
| `skip-changelog` | refactors, build, CI, tests and documentation, and fixes of bugs that never shipped |

Add `major` next to the category when plugins must change their code on upgrade.

Text written by hand, the subtitle, the summary and upgrade notes, lives in `.github/release-notes.md`;
it replaces the draft's placeholders while its `version` matches the drafted version. The release
workflow stops while a placeholder is left.
