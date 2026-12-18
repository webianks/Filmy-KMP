# Hands-on guide: moving Filmy to KMP + Compose Multiplatform yourself

The template is in place. Everything below is yours to do by hand, in this order. Each step
lists **what to do**, then **what to watch for**: the KMP/CMP nuances that step teaches.
`docs/kmp-migration-plan.md` has the Filmy-specific detail (file counts, which screens, risks).

## The layout you start from

```
androidApp/          Android application: today's whole app (Hilt, Retrofit, Room, Glance widgets, Firebase)
shared/              the umbrella KMP module: App(), MainViewController(), later the NavHost and Koin start
  src/commonMain/kotlin             code for both platforms (App.kt, Platform.kt)
  src/commonMain/composeResources   strings in 5 locales (Res.string.*)
  src/androidMain/kotlin            Android `actual`s
  src/iosMain/kotlin                iOS `actual`s + MainViewController() (Compose → UIViewController)
  src/commonTest/kotlin             runs on the JVM and the iOS simulator
core/                one module per concern (empty: a package folder each)
  model/  domain/  data/  network/  database/  datastore/  designsystem/  ui/  navigation/
feature/             six features, each split into three layer modules (empty)
  browse/  details/  people/  search/  account/  settings/
    domain/  data/  presentation/
build-logic/         convention plugins, so each module's build file is a few lines
iosApp/              Xcode project: SwiftUI @main → ContentView → MainViewController()
  Configuration/Config.xcconfig     TEAM_ID, BUNDLE_ID, APP_NAME
```

28 KMP modules in all (9 core, 18 feature layers, shared). Every one has the same two targets:
Android, and iOS (arm64 device, arm64 simulator).

**Packages.** New code lives under `com.webianks.filmy`, one package per module, matching its
path: `:core:model` is `com.webianks.filmy.core.model`, `:feature:search:presentation` is
`com.webianks.filmy.feature.search.presentation`, `shared` is `com.webianks.filmy.shared`.
androidApp's code is still `tech.salroid.filmy.*`, and each file changes package as it moves.
The app's identity does **not** change: androidApp keeps `applicationId` and `namespace`
`tech.salroid.filmy` (Play Store updates, `google-services.json`), and iosApp's `BUNDLE_ID` is
set separately in `Config.xcconfig`.

### How the modules depend on each other

Inside one feature, `search` as the example:

```
              :feature:search:presentation ──┐
                                             ├──► :feature:search:domain ──► :core:model (api)
              :feature:search:data ──────────┘                          └──► :core:domain

presentation also ──► :core:model  :core:designsystem  :core:ui  :core:navigation
data         also ──► :core:model  :core:data  :core:network  :core:database  :core:datastore
```

Inside core:

```
:core:domain ──api──► :core:model
:core:data   ──api──► :core:domain,  and ──► :core:model :core:network :core:database :core:datastore
:core:network, :core:database, :core:datastore, :core:navigation ──► :core:model
:core:ui ──► :core:model :core:domain :core:designsystem
```

And around it all:

```
androidApp ──► shared ──► every core and feature module
iosApp ─(Shared.framework)─► shared
```

- **androidApp → shared**: a normal Gradle `implementation(project(":shared"))`.
- **iosApp → shared**: Xcode's first build phase, *Compile Kotlin Framework*, runs
  `./gradlew :shared:embedAndSignAppleFrameworkForXcode`. That builds `Shared.framework` (which
  links in every module) for the SDK and architecture Xcode is building, and Swift does
  `import Shared`.
- **`shared` is the only module that sees everything**, so it's where dependency injection
  joins each feature's `data` to its `presentation`, and where the NavHost lives.

The rules the dependencies enforce:
1. **`presentation` never sees `data`.** A ViewModel talks to a repository *interface* that
   lives in the feature's `domain`; the implementation lives in `data`; Koin in `shared` binds
   one to the other.
2. **`domain` is plain Kotlin:** no Compose, no Ktor, no Room. Repository interfaces, use-cases
   (only where there's real logic) and feature-specific models.
3. **No feature depends on another**, at any layer. Something two features need moves to core.
   One feature opening another's screen goes through a route (Step 7).
4. **Start in the feature.** Code moves to core only when a second feature needs it.
5. **`internal` by default.** With modules this small, the compiler enforces every boundary
   you mark.

One consequence to notice early: a feature's `domain` uses `:core:domain` through
`implementation`, so its `presentation` can't see core's interfaces (like a shared
`SessionRepository`). Either the feature's domain wraps what it needs, or you change that line
to `api(...)`. Both are fine; pick one and be consistent. That `implementation` vs `api`
choice is the main design tool this layout gives you.

### The convention plugins (`build-logic/convention`)

| Plugin id | What it does | Used by |
|---|---|---|
| `filmy.kmp.library` | KMP + AGP KMP library plugin, Android + iOS targets, SDKs, JDK 21, `kotlin-test` in commonTest. Namespace from the path (`:feature:search:data` → `com.webianks.filmy.feature.search.data`) and a Kotlin module name from the path too | everything below, and the plain core modules |
| `filmy.kmp.compose` | library + the Compose compiler + Compose Multiplatform (runtime, foundation, ui, material3, preview) | `:core:designsystem`, `:core:ui`, presentation |
| `filmy.feature.domain` | library + `api(:core:model)`, `:core:domain` | each `:feature:*:domain` |
| `filmy.feature.data` | library + its own `domain` + `:core:model`, `data`, `network`, `database`, `datastore` | each `:feature:*:data` |
| `filmy.feature.presentation` | compose + its own `domain` + `:core:model`, `designsystem`, `ui`, `navigation` | each `:feature:*:presentation` |

The data and presentation plugins find "their own domain" from the module's path
(`siblingPath("domain")`), which is why every feature's three build files are identical.

Why the Kotlin module name is set: six modules are called `data` (and six `domain`, six
`presentation`). Without unique names their `META-INF/*.kotlin_module` files would collide when
androidApp is packaged.

Where a new dependency goes:
- Only one module needs it → that module's `build.gradle.kts`, in a
  `kotlin { sourceSets { commonMain.dependencies { … } } }` block, like `core/data` does.
- Every module of one layer needs it (say Koin's ViewModel support in every presentation
  module) → that layer's plugin in `FeatureLayerConventionPlugins.kt`.
- Every KMP module needs it (say coroutines) → `KmpLibraryConventionPlugin`.
- Always through the version catalog. Inside `build-logic`, read it with
  `libs.library("alias-with-dashes")` (see `ProjectExtensions.kt`), since the generated
  `libs.foo.bar` accessors don't exist there.

`:shared` still configures itself by hand (it also builds the iOS framework and owns the
template's resources). Leave it; it reads well as the reference version of what the plugins do.

### Where today's code lands

Core:

| Today, in androidApp (`tech.salroid.filmy.…`) | Goes to |
|---|---|
| `data/local/model/**`, `data/model/**` | `:core:model`, or a feature's `domain` if only that feature uses the type |
| `data/network/**`, the OkHttp interceptors in `di/AppModule.kt` | `:core:network` |
| `data/local/db/**` (database, DAOs, entities, migrations, converters) | `:core:database`: one database for the whole app |
| `utility/PreferenceHelper`, `di/AccountPrefs` | `:core:datastore` |
| `ui/home/MoviesRepository`, `AccountRepository`, `AccountSyncRepository` (used across features) | interfaces in `:core:domain`, implementations in `:core:data` |
| `ui/theme/**`, the generic parts of `ui/common/**` (icons, components that know nothing of movies) | `:core:designsystem` |
| parts of `ui/common/**` built on the models (poster cards, paging states), `utility/ImageConfig` | `:core:ui` |
| the rest of `ui/common/**`: details content and its UI models, category selector, home top bar, country picker, person role label | the one feature that uses it |
| routes from `core/navigation/AppRoute.kt` that a feature other than the owner opens | `:core:navigation` |
| the other routes in `AppRoute.kt` | the owning feature's `presentation`; the four tab graph routes go to `shared` |
| `AppNavHost`, `AppNavigationBar`, `TopLevelDestination`, the scaffold in `MainActivityCompose` | `shared` |
| `ui/widget/**`, `FilmyApplication`, `MainActivity`, Firebase setup | stay in `androidApp` |

Features (which feature, then which layer):

| Feature | Today |
|---|---|
| `browse` | `ui/movies`, `ui/shows`, `ui/discover`, `ui/full`, and the movie, TV and discover paging sources |
| `details` | `ui/details`, `ui/movies/details`, `ui/shows/details`, `ui/season`, `ui/reviews`, `ui/gallery`, `ui/franchise` |
| `people` | `ui/people`, `ui/cast_crew`, `PeoplePagingSource` |
| `search` | `ui/search` |
| `account` | `ui/account` (it holds the language picker), `ui/onboarding`, `ui/lists`, `ui/collections`, `ui/home/Login*`, `utility/LanguageOption`, `utility/IpGeolocation` |
| `settings` | `ui/settings` (About, licences), `utility/OpenSourceLicenses` |

| Kind of code | Layer |
|---|---|
| screens, components, ViewModels, mappers to UI state (`*PreviewMapper`, `MediaDetailsMapper`) | `presentation` |
| repository interfaces, use-cases, models only this feature uses | `domain` |
| repository implementations, paging sources, the feature's API calls and DAO use | `data` |

The tables are a starting point, not a contract. When a file fits nowhere, it usually mixes
two jobs: split it.

### Daily commands

```bash
./gradlew :androidApp:installDebug                      # Android app
./gradlew testAndroidHostTest                           # common tests of every KMP module, on the JVM (fast)
./gradlew iosSimulatorArm64Test                         # the same tests on the iOS simulator
./gradlew :feature:search:data:testAndroidHostTest      # one module only
open iosApp/iosApp.xcodeproj                            # then Run (⌘R) on a simulator
```

A task name without a module path runs in every module that has it.

Kotlin is 2.3.10, so Compose Multiplatform is pinned to **1.12.2** with JetBrains material3
**1.9.0** (versioned separately). CMP 1.13 needs Kotlin 2.4: upgrade Kotlin, KSP, CMP and
material3 together later, never one alone.

---

## Step 1: Learn the source-set rules on something tiny

**Do:** Replace `Platform.kt` in `shared` with something real: a
`expect fun currentLanguageTag(): String` with an Android actual (`AppCompatDelegate`/`Locale`)
and an iOS actual (`NSLocale`). Once it works, move it to the core module that should own it
(`:core:datastore` keeps the language setting) and call it from `shared`.

**Watch for:**
- `commonMain` sees only Kotlin stdlib + multiplatform libraries. Any `android.*` or `java.*`
  import is a compile error there. That error is your migration to-do list.
- `iosMain` can call Apple APIs directly: `platform.Foundation.NSLocale`, `platform.UIKit.*`.
  Kotlin/Native generated these bindings from the Objective-C headers.
- The core and feature modules have only `commonMain`. Create
  `src/androidMain/kotlin/…` and `src/iosMain/kotlin/…` by hand when a module needs them; the
  KMP plugin picks them up by name.
- `expect/actual` is for small platform facts. For bigger seams (open a URL, secure storage),
  prefer a common `interface` with an implementation per platform, injected through DI.
  Interfaces are easier to fake in tests.

## Step 2: Move pure Kotlin first (models and utilities)

**Do:** Move `data/local/model/**`, `data/model/**` and the pure helpers in `utility/` into
`:core:model` (or a feature's `domain`), and have androidApp import them from there. androidApp
reaches the modules only through `shared`, which uses `implementation`, so add
`implementation(project(":core:model"))` to androidApp for as long as its own code uses them.

**Watch for:**
- `@Serializable` (kotlinx) moves as-is. `:core:model` needs the `kotlin-serialization` plugin
  and `kotlinx-serialization-json` in its commonMain. Drop `java.io.Serializable`.
- Most of today's models are TMDB response shapes used straight in the UI. The quick path is
  to move them to `:core:model` as they are. The layered path is to keep the `@Serializable`
  response classes in `:core:network` (or the feature's `data`) and map them to plain models.
  Start with the quick path; split a type when its JSON shape and UI shape actually differ.
- `SimpleDateFormat`, `Calendar`, `java.util.Locale` → `kotlinx-datetime` plus a small
  expect/actual for localized formatting.
- `HtmlCompat` and `String.format` are JVM-only. Kotlin's `String.format` doesn't exist in
  common code.
- Moving a class changes its package, from `tech.salroid.filmy.data.local.model` to
  `com.webianks.filmy.core.model`. Use Android Studio's *Move* refactoring so imports update
  everywhere, tests included. If you care about `git log --follow`, commit the file move and
  the package change separately: git spots a rename only when the content barely changed.

## Step 3: DI: Hilt → Koin (before moving anything with dependencies)

**Do:** Add Koin to the catalog. `koin-core` goes where Koin modules are declared (the `data`
and `presentation` plugins, and the core modules that provide things), `koin-android` in
androidApp, `koin-compose-viewmodel` in the `presentation` plugin. Rewrite `AppModule` as Koin
`module { }` blocks:
- one per core module that provides something (`networkModule`, `databaseModule`, …);
- per feature, a data module that binds the implementation to the domain interface
  (`singleOf(::SearchRepositoryImpl) bind SearchRepository::class`) and a presentation module
  with the ViewModels (`viewModelOf(::SearchViewModel)`);
- platform pieces, like `Context` and `SharedPreferences`, in a `platformModule` defined in
  androidMain/iosMain.

`shared` collects them all in one `initKoin()`. Start it from `FilmyApplication.onCreate()`,
and on iOS from `iOSApp.init()`.

**Watch for:**
- No annotation processing in common code: Hilt/Dagger can't run there, which is why Koin
  (runtime) or Metro (compiler plugin) are the KMP options.
- `domain` modules stay free of Koin. They declare interfaces; they don't wire anything.
- Koin resolves at runtime, so a missing binding crashes at launch instead of failing the
  build. Add a test in `shared` that calls `verify()` (or `checkModules`) on the full list.
- Calling Kotlin from Swift: a function named `initKoin()` shows up as `doInitKoin()`,
  because `init` is reserved in Swift. Top-level functions live on `<FileName>Kt`.
- Do this step while still Android-only, with the app working after every commit.

## Step 4: Networking: Retrofit → Ktor

**Do:** Add `ktor-client-core`, `ktor-client-content-negotiation` and
`ktor-serialization-kotlinx-json` to `:core:network`'s commonMain, `ktor-client-okhttp` to its
androidMain and `ktor-client-darwin` to its iosMain. Build the one `HttpClient` there and
re-implement `MoviesApiHelper` / `AccountApiHelper` on Ktor behind the same interfaces. Later,
as features move, each feature's endpoints can move to its own `data` module, taking the
`HttpClient` from Koin.

**Watch for:**
- The engine is chosen per platform by which artifact sits in which source set. Common code
  just calls `HttpClient { ... }`.
- Feature `data` modules use `:core:network` through `implementation`, so Ktor's types are not
  visible to them unless `:core:network` exposes Ktor with `api(...)`. Decide whether features
  get the raw `HttpClient` (then `api`) or only call core's API classes (then keep it hidden).
- OkHttp interceptors become Ktor plugins: `defaultRequest {}` for base URL and headers,
  `install(Auth) { bearer {} }`, `createClientPlugin` for the region/language params, and
  `Logging` with `sanitizeHeader` to keep the access token out of logs.
- API keys: `BuildConfig` exists only in androidApp. Pass the keys into `:core:network`
  through Koin (a small `ApiKeys` class built in androidApp, and on iOS from the xcconfig or a
  generated Kotlin file), not by reading `BuildConfig` from common code.
- Test with `MockEngine`. Port `WireCompatVerificationTest` first, so you can prove the
  requests didn't change.

## Step 5: Storage: SharedPreferences → DataStore, Room → Room KMP

**Do:**
- Prefs, in `:core:datastore`: `androidx.datastore:datastore-preferences` (Google publishes it
  as KMP). Each platform supplies the file path: `context.filesDir` on Android,
  `NSDocumentDirectory` on iOS. On Android, use `SharedPreferencesMigration` so users keep
  their settings. Put the TMDB session in a `SecureStore` interface: the Keychain on iOS.
- Room, in `:core:database`: move entities, DAOs, converters and migrations there. Apply the
  `ksp` and `androidx.room` plugins in `core/database/build.gradle.kts` only. Add
  `androidx.sqlite:sqlite-bundled` and an `expect object FilmyDatabaseConstructor :
  RoomDatabaseConstructor<FilmyDatabase>`. Add the Room compiler to KSP for **every** target:
  `kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64`. Move `androidApp/schemas/` along with it
  and point `room { schemaDirectory(…) }` at the new place. The schema folder is named after
  the database's full class name, so rename
  `tech.salroid.filmy.data.local.db.FilmyDatabase/` to match its new package, or
  `MigrationTest` won't find version 5. Installed databases are unaffected: the file and table
  names don't depend on the package.

**Watch for:**
- One database, in core. Feature `data` modules get DAOs from Koin; they don't own tables.
  Entities are a `data` detail: `presentation` never sees them, which the graph already
  enforces.
- Room KMP: DAOs must be `suspend` or return `Flow`, with no blocking queries. `room-ktx`
  isn't used. Keep the DB file name and version so Android upgrades in place, and keep
  `MigrationTest` green.
- KSP in KMP is configured per target. Forget one and that target fails with
  "unresolved FilmyDatabaseConstructor".

## Step 6: ViewModels and Paging into the features

**Do:** One feature at a time, smallest first (`search` or `people`):
1. In `domain`: the repository interface the ViewModel needs.
2. In `data`: its implementation (today's repository code and paging sources), plus the
   Koin binding.
3. In `presentation`: the ViewModel, now taking the interface.

Add `org.jetbrains.androidx.lifecycle:lifecycle-viewmodel` (+ `-compose`) to the presentation
plugin, and `kotlinx-coroutines-core` wherever `Flow` appears (domain included). androidApp's
screens call the moved ViewModels until the screens move too.

**Watch for:**
- The ViewModel API is the same; `viewModelScope` and `SavedStateHandle` both exist.
  Remove `Context` from the 5 ViewModels that take it by injecting interfaces instead.
- Paging crosses layers: if a domain interface returns `Flow<PagingData<T>>`, the domain
  module needs `androidx.paging:paging-common` (it's KMP and has no UI). That's the usual
  pragmatic choice. `paging-compose` goes to presentation only.
- Today the ViewModels use the concrete `MoviesRepository` and `AccountRepository`. Here they
  can't: presentation sees only interfaces. Extracting those interfaces is most of the work of
  this step, and it's exactly what makes the ViewModels testable with fakes.
- **Who publishes what:** Google ships some androidx libraries as KMP itself (`room`, `paging`,
  `datastore`, `collection`, `lifecycle-viewmodel` core). JetBrains republishes the rest for
  non-Android targets under `org.jetbrains.compose.*` and `org.jetbrains.androidx.*` (Compose UI,
  navigation-compose, lifecycle-viewmodel-compose). On Android those JetBrains artifacts
  *resolve to the androidx ones*. That's why adding CMP 1.12.2 moved androidApp's androidx
  Compose from 1.11.0-beta02 to 1.12.1: both apps now run one Compose.
- `Dispatchers.IO` exists on iOS. `Dispatchers.Main` on iOS is the main queue.

## Step 7: UI: resources, then screens, then navigation

**Do:**
1. Resources, per module. Each module with `composeResources` gets its own generated `Res`
   class. Strings one feature uses go to its `presentation` module's
   `src/commonMain/composeResources/values-*`; strings, drawables and fonts used everywhere go
   to `:core:designsystem`. Then switch `R.string.x` → `Res.string.x` and the import of
   `stringResource`/`painterResource`/`pluralStringResource` →
   `org.jetbrains.compose.resources.*`.
2. Seams: `LocalContext` doesn't exist in common code. Use `LocalUriHandler` (built in) for
   links. Custom Tabs / SFSafariViewController and the login flow go behind your own interface.
   Dynamic color goes behind an expect/actual in `:core:designsystem`.
3. Theme into `:core:designsystem`, shared components into `:core:ui`, then screens leaf-first
   (reviews, gallery, people) into their `presentation` modules, with androidApp calling the
   moved composables.
4. Navigation last: each feature's own routes in its `presentation`, `AppNavHost`, the graph
   routes and the bottom bar in `shared`,
   then `MainActivity.setContent { App() }`.

**Watch for:**
- The convention plugins don't set up resources yet. The first module that gets
  `composeResources` needs `components-resources` in commonMain, `androidResources { enable =
  true }` in its `android {}` block, and `compose.resources { packageOfResClass = … }`, like
  `shared/build.gradle.kts`. Once a second module needs it, move that into
  `filmy.kmp.compose`.
- `Res` is `internal` by default (`publicResClass = false`). Presentation modules can use
  `:core:designsystem`'s strings only if it sets `publicResClass = true`.
- `:core:navigation` is a plain library, without Compose. It holds only the routes a feature
  other than the owner opens: details, cast and crew, people, discover, a person's movies,
  about and licences. A route used only inside its feature stays in that feature, and moves
  to core once another feature opens it. Routes are string constants today (`@Serializable`
  objects later, which needs the serialization plugin there). The NavHost is in `shared`, so
  add
  `org.jetbrains.androidx.navigation:navigation-compose` to `shared`, and to the presentation
  plugin if features contribute their own `NavGraphBuilder` functions.
- Navigating across features: a screen never imports another feature's screen. It takes
  lambdas (`onPersonClick: (Int) -> Unit`), and `shared`'s NavHost wires that lambda to the
  other feature's route from `:core:navigation`.
- Compose code itself barely changes: same `androidx.compose.*` packages.
- `Font(Res.font.x)` is a `@Composable` call, so build your `FontFamily` inside composition.
- material-icons-extended on JetBrains is frozen at 1.7.3. Copy the 16 icons Filmy uses as
  `ImageVector`s into `:core:designsystem` instead.
- Coil 3 is KMP already. Swap `coil-network-okhttp` for `coil-network-ktor3`.
- Every new user-facing string needs all 5 locales, `<plurals>` for counts, and semantics
  (role/label) on click targets, as in androidApp today.

## Step 8: Make it an iOS app

**Do:** Set `TEAM_ID` and a `BUNDLE_ID` of your own in `iosApp/Configuration/Config.xcconfig`
to run on a real iPhone. Add the app icon to `Assets.xcassets`. Then the iOS-only work: the
login flow (`ASWebAuthenticationSession`), opening links, Keychain, edge swipe-back,
keyboard insets, VoiceOver.

**Watch for:**
- Swift sees only what `shared` declares. Every other module is linked into the framework but
  left out of its header. Keep it that way: Swift calls `MainViewController()` and
  `initKoin()`. If Swift ever truly needs a core type, `export(project(":core:model"))` in the
  framework block (with an `api` dependency) makes it visible, at the cost of a bigger header
  and slower builds.
- 28 modules mean a slower first iOS link. Gradle's build cache and configuration cache help
  on later runs; build `iosSimulatorArm64` only (Xcode already does) while developing.
- Kotlin `Flow`s and `suspend` functions are awkward from Swift. Keep Swift as thin as it is
  now: SwiftUI just hosts `MainViewController()`. SKIE helps if you later need more Swift
  interop.
- `Info.plist` must keep `CADisableMinimumFrameDurationOnPhone`, which Compose needs.
- The simulator needs no signing; a device needs your team.

## Step 9: What stays platform-specific

Glance widgets (→ WidgetKit in Swift on iOS), Firebase (per platform behind a `CrashReporter`
interface in core), the splash screen, the per-app language picker (iOS uses Settings),
launcher shortcuts and deep links (→ quick actions and Universal Links).

## Tests along the way

- `commonTest` uses `kotlin.test`. Turbine and `kotlinx-coroutines-test` are KMP. Each module
  has its own `commonTest`: ViewModel tests in `presentation` with a fake of the domain
  interface, repository tests in `data` with `MockEngine` and fake DAOs.
- Fakes several modules need (a fake `SessionRepository`, a `MainDispatcherRule`
  replacement) want a home: a small `:core:testing` module, used from `commonTest` only.
- MockK is JVM-only, so in commonTest write fakes (like `FakeSharedPreferences` today).
  Robolectric tests stay in androidApp until their code no longer needs Android.
- CI runs on every push to `kmp`: Android lint, tests, screenshot tests and release build on
  Linux, plus tests on the iOS simulator and an iosApp build on macOS. **It only runs
  `:shared`'s tests so far.** Switch the CI tasks to the unqualified `testAndroidHostTest` and
  `iosSimulatorArm64Test` as soon as another module has a test of its own.
