# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Project rules (structure, build commands, UDF layering, Kotlin and Compose style, testing policy,
commit format) live in AGENTS.md and apply in full:

@AGENTS.md

Sync progress and open tasks are tracked in `PLAN.md`; Firebase setup, emulator scenarios and rule
deployment are in `firebase/README.md` (both in Russian).

## Commands beyond AGENTS.md

```sh
# Single test class or method (desktop JVM runs commonTest too)
./gradlew :feature:sync:desktopTest --tests '*SyncEngineTest*'
./gradlew :feature:photos:testAndroidHostTest --tests '*PhotoViewModelTest*'
./gradlew :app:testDebugUnitTest --tests '*PhotoViewModelTest*'

# Firestore integration tests: start emulators first in another terminal
(cd firebase && firebase emulators:start --only auth,firestore --project demo-homebookkeeper)
HBK_EMULATORS=1 ./gradlew :composeApp:desktopTest --tests '*familySync*' \
    --rerun-tasks --no-configuration-cache

# Desktop ↔ Android sync bridge (one disposable emulator attached, ports 9099/8080 free)
./firebase/test-bridge.sh
```

`CloudIntegrationTest` is skipped unless `HBK_EMULATORS=1`; `HBK_EMULATORS` and `HBK_BRIDGE` are
declared as test inputs, so changing them re-runs tests. The configuration cache is on by default;
pass `--no-configuration-cache` when env vars must reach the test JVM. `test-bridge.sh` installs a
separate `.kmptest` application id so it never touches a real install.

## Architecture

Modules follow the chain in AGENTS.md. `:common` holds `Problem`, `LibraryFailure` and
`ActionModel`. `:core:database` owns Room, `:core:firebase` the Firebase REST client and
`:core:uikit` the theme `HomeBookKeeperTheme`. `:ui:messages` holds `ActionMessage`, error texts
and strings shared by several modules. Each feature is `:feature:<name>` (`auth`, `books`,
`family`, `photos`, `scanner`, `sync`) with `data`, `domain` and `presentation` packages; what
other features need from it lives in `:api:<name>` (`auth`: `Account`; `photos`: `PhotoImporter`,
`photoIdPattern`; `books`: `Book`, `Location`, `BookRepository` and the book record mapping).

`:composeApp` assembles the features: `di/` builds the graph, `workspace/` selects the active
library and shows `CloudPanel`, `desktopMain/.../Main.kt` starts Desktop. `:app` is a thin Android
launcher that adds CameraX, ML Kit, Tesseract, Keystore and WorkManager and builds the graph in
`app/.../di/AppContainer.kt`. `build-logic/` holds the Gradle setup shared by all library modules.

Every module has its own generated `Res` class. A file that needs strings of another module
imports that class under an alias, such as `Res as MessagesRes`. `AdaptiveBookScreen` does not
know the scanner or the photo cache: `LibraryApp` passes it the photo URIs, the scanner panel and
their callbacks.

### Database module

`:core:database` knows nothing about the app's domain. Its public API is `LibraryDatabase`
(opened by `openLibraryDatabase(...)` per platform): per-table `*LocalDataSource` interfaces that
take and return plain `*Record` classes, plus `transaction { }`. Room entities, DAOs and
`AppDatabase` are `internal`. Mapping records to domain models lives in `:api:books`
(`BookRecordMapping.kt`) and `:feature:family` (`FamilyRecordMapping.kt`), sync merge rules in
`:feature:sync`; `LocalSyncStore` runs them inside `transaction { }` so a book and its outbox
entry are written atomically (`LibraryDatabaseTest` covers commit and rollback). Table and column
names must not change: the schema is `version = 1`, `exportSchema = false`, with no migrations.

### Manual DI

There is no DI framework. `di/LibraryGraph` is the root: each platform implements
`LibraryPlatform` (session vault, photo files, `database(name)`, background scheduling) and passes
it in. `LibraryGraph.androidEmulator(...)` points the same graph at local Firebase emulators.
Firebase is accessed through a hand-written Ktor REST client (`:core:firebase`: `Firebase.kt`,
`Firestore.kt`), not the Firebase SDK, so it works identically on JVM Desktop.

### Libraries and database isolation

`LibraryWorkspace` (`:composeApp`, `workspace/`) owns the session, the current family and the
active `Library`. `di/LibraryFactory.open(account)` builds a `Library` — a bundle of book/photo
use cases plus an optional `SyncCoordinator`:

- Guest (no account or no family): `library-local.db`, `LocalBookRepository`,
  `LocalPhotoRepository`, no sync.
- Family member: `library-<sha256(uid:familyId)>.db`, books wrapped in `SyncedBooks` (saves
  drafts through `LocalSyncStore`), photos cached under `files.cache/<key>`, and a `SyncEngine`
  talking to `families/{id}/{books,photos}`.

Each key gets its own `LibraryDatabase`; never share its data sources across keys.

### Sync

`SyncEngine` pushes the outbox with version checks, pulls by (`updatedAt`, document id), merges
independent field edits (`Merge.kt`) and surfaces true conflicts to `ConflictPanel`. Deletions are
tombstones. `SyncLoop` runs while the app is in the foreground: every 30 s after success, on
`request()` after local edits, exponential backoff (2 s → 5 min) on errors and 15 min on
`Problem.Limit` (quota). Android additionally schedules WorkManager via
`LibraryPlatform.scheduleBackground()`. Photos are content-addressed by SHA-256, compressed to
≤1600 px / ≤700 KiB JPEG and downloaded on demand.

Errors cross layers as `LibraryFailure(Problem)` (`:common`) and are localized in
presentation through `Problem.message()` in `:ui:messages`; books use their own `UiText`.

### Firebase files

`firebase/firestore.rules` and `firestore.indexes.json` are the source of truth for the
`homelibrary-debug` project. Schema: `users`, `invitations`, `families/{id}/{members,books,photos}`.
