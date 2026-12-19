# Repository Guidelines

## Project Structure

HomeBookKeeper targets Android and JVM Desktop with Compose Multiplatform.

- `composeApp/` assembles the app: dependency wiring in `di/`, library selection in `workspace/` and the Desktop entry point in `desktopMain/`.
- `common/` holds `Problem`, `LibraryFailure` and `ActionModel`.
- `core/database/` owns Room behind `LibraryDatabase`; it has no app domain, and table or column changes need a migration.
- `core/firebase/` holds the Firebase REST client; `core/uikit/` holds the theme and base components without app domain or strings.
- `ui/messages/` holds `ActionMessage`, error texts and strings shared by several modules.
- `feature/<name>/` holds one feature: `auth`, `books`, `family`, `photos`, `scanner` or `sync`. `api/<name>/` holds what other features need from it.
- Each module keeps its strings in its own `composeResources/`; update `values/` and `values-ru/` together. Tesseract models live in `feature/scanner`.
- A feature's `desktopMain/` owns its Desktop code: OpenCV webcam, file chooser, OCR and system keyring. Desktop data lives in `~/.homebookkeeper/`.
- The `:app` launcher owns CameraX, ML Kit, Tesseract, Keystore and WorkManager.
- `build-logic/` holds the shared Gradle setup: `homebookkeeper.kmp.library` and `homebookkeeper.kmp.compose`.

## Build and Run

From the project root, use Android SDK 37, JDK 25 for Gradle and JDK 21 with `jpackage` for Desktop.

| Command | Purpose |
| --- | --- |
| `./gradlew :composeApp:run` | Launch Desktop. |
| `./gradlew :composeApp:createDistributable` | Package for the host OS. |
| `./gradlew :app:assembleDebug` | Build the Android APK. |
| `./gradlew :app:installDebug` | Install on Android API 27+. |
| `./gradlew :app:lintDebug` | Run Android lint. |

## Architecture and Style

Follow UDF in `presentation`. Screens render state and send events to ViewModels. ViewModels call framework-independent `domain` use cases through constructor injection. Implement repository interfaces in `data`. Never expose repositories through UI state, composables or `CompositionLocal`.

Use descriptive names and single-purpose classes. Propagate cancellation and localize errors. Declare dependencies in `gradle/libs.versions.toml`.

Keep local saves independent of connectivity. Isolate guest and family databases. Store credentials in platform vaults.

### Module dependencies

Split modules by subject area and responsibility, not by layer. Groups form one chain: `:common` depends on nothing; `core` on `:common`; `ui` and `api` on `:common` and `core`; `feature` on all of them. Modules of one group never depend on each other. An `api` module holds only what other features need; everything else stays inside its `feature` module. Only `:composeApp` and `:app` combine features. `:core:uikit` knows nothing about the app; app-aware composables and strings used by two or more modules go to `:ui:messages`.

### Kotlin style

Follow both the [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html) and the [Android Kotlin Style Guide](https://developer.android.com/kotlin/style-guide) in shared and platform code, including tests.

- Indent with four spaces and keep Kotlin code within 100 columns, using the exceptions in the Android guide for package and import statements and other lines that cannot reasonably be wrapped.
- When a function or constructor declaration or call needs wrapping, put each parameter or argument on its own line, indented four spaces. Put the closing parenthesis on its own line, aligned with the start of the declaration or call. Wrap call chains before `.` or `?.`.
- Keep a short lambda on one line, such as `filter { it.isNotBlank() }`. Break a lambda onto multiple lines when it does not fit within the line limit or has more than one statement. Then keep the opening `{` and any parameters followed by `->` on the same line, start the body on the next line with a four-space indent, and align the closing `}` with the line that opens the lambda.
- Use named arguments in calls to functions and constructors with long parameter lists, and wherever names clarify the meaning of an argument. Pay particular attention to Boolean flags and adjacent arguments of the same primitive type.
- Separate logical blocks within methods with a single blank line. Keep related statements together and use blank lines at transitions such as input checks, data preparation, and updates or other side effects.
- Give every function and lambda a single exit point. Compute the result with `if`/`when` expressions, `?.let` or local values and return it once; do not use early returns, `?: return` or labeled returns such as `return@launch`.

## Compose APIs

Follow [Android’s Compose guidelines](https://developer.android.com/develop/ui/compose/api-guidelines) for app developers on both targets.

- Name `Unit` composables with PascalCase nouns (`BookListItem`). Use camelCase for value producers and `remember…` for remembered mutable state factories.
- Hoist shared state. Pass values and event callbacks such as `onTitleChange` to reusable components.
- Put required parameters first, then `modifier: Modifier = Modifier`, other options and trailing content. Apply the caller’s modifier once to the root before internal modifiers.
- In a chain of several modifiers, keep the first one on the same line as `modifier` or `Modifier` and put each following one on its own line, such as `modifier.fillMaxSize()` followed by `.imePadding()` and `.focusable()` on separate lines.
- Check accessibility semantics and localize meaningful image descriptions.

## Testing

Prefer focused checks. Avoid routine app launches and full test runs after individual edits. Use Kotlin Test in `commonTest` and JUnit for platform tests. Name regression suites `<Subject>Test`.

Tests live in the module they cover. Select relevant Gradle tasks from `:<module>:desktopTest`, `:<module>:testAndroidHostTest` and `:app:testDebugUnitTest`. Reserve `:app:connectedDebugAndroidTest` and [sync tests](firebase/README.md) for changes requiring device or integration coverage.

## Commits and Pull Requests

Use imperative subjects like `Preserve photo paths on edit`. Describe changes, link issues, list both platforms’ checks and attach UI screenshots when relevant.
