# Hands-on guide: moving Filmy to KMP + Compose Multiplatform yourself

The template is in place. Everything below is yours to do by hand, in this order. Each step
lists **what to do**, then **what to watch for**: the KMP/CMP nuances that step teaches.
`docs/kmp-migration-plan.md` has the Filmy-specific detail (file counts, which screens, risks).

## The layout you start from

```
androidApp/  Android application: today's whole app (Hilt, Retrofit, Room, Glance widgets, Firebase)
shared/      Kotlin Multiplatform library, two targets: Android + iOS (arm64 device, arm64 simulator)
  src/commonMain/kotlin        code for both platforms (App.kt, Platform.kt)
  src/commonMain/composeResources   strings in 5 locales (Res.string.*)
  src/androidMain/kotlin       Android `actual`s
  src/iosMain/kotlin           iOS `actual`s + MainViewController() (Compose → UIViewController)
  src/commonTest/kotlin        runs on JVM and iOS simulator
iosApp/      Xcode project: SwiftUI @main → ContentView → MainViewController()
  Configuration/Config.xcconfig   TEAM_ID, BUNDLE_ID, APP_NAME
```

How they connect:
- **androidApp → shared**: a normal Gradle `implementation(project(":shared"))`.
- **iosApp → shared**: Xcode's first build phase, *Compile Kotlin Framework*, runs
  `./gradlew :shared:embedAndSignAppleFrameworkForXcode`. That builds `Shared.framework` for the
  SDK and architecture Xcode is building, and Swift does `import Shared`.

Daily commands:

```bash
./gradlew :androidApp:installDebug                 # Android app
./gradlew :shared:testAndroidHostTest              # shared tests on the JVM (fast)
./gradlew :shared:iosSimulatorArm64Test            # shared tests on the iOS simulator
open iosApp/iosApp.xcodeproj                       # then Run (⌘R) on a simulator
```

Kotlin is 2.3.10, so Compose Multiplatform is pinned to **1.12.2** with JetBrains material3
**1.9.0** (versioned separately). CMP 1.13 needs Kotlin 2.4: upgrade Kotlin, KSP, CMP and
material3 together later, never one alone.

---

## Step 1: Learn the source-set rules on something tiny

**Do:** Replace `Platform.kt` with something real: a `expect fun currentLanguageTag(): String`
with an Android actual (`AppCompatDelegate`/`Locale`) and an iOS actual (`NSLocale`).

**Watch for:**
- `commonMain` sees only Kotlin stdlib + multiplatform libraries. Any `android.*` or `java.*`
  import is a compile error there. That error is your migration to-do list.
- `iosMain` can call Apple APIs directly: `platform.Foundation.NSLocale`, `platform.UIKit.*`.
  Kotlin/Native generated these bindings from the Objective-C headers.
- `expect/actual` is for small platform facts. For bigger seams (open a URL, secure storage),
  prefer a common `interface` with an implementation per platform, injected through DI.
  Interfaces are easier to fake in tests.

## Step 2: Move pure Kotlin first (models and utilities)

**Do:** Move `data/local/model/**` and the pure helpers in `utility/` into
`shared/commonMain`, and have androidApp import them from there.

**Watch for:**
- `@Serializable` (kotlinx) moves as-is. Drop `java.io.Serializable`.
- `SimpleDateFormat`, `Calendar`, `java.util.Locale` → `kotlinx-datetime` plus a small
  expect/actual for localized formatting.
- `HtmlCompat` and `String.format` are JVM-only. Kotlin's `String.format` doesn't exist in
  common code.
- Add each new library to `shared`'s `commonMain.dependencies`, not to androidApp.

## Step 3: DI: Hilt → Koin (before moving anything with dependencies)

**Do:** Add Koin (`koin-core` in commonMain, `koin-android` in androidApp,
`koin-compose-viewmodel` for UI). Rewrite `AppModule` as Koin `module { }` blocks. Keep
platform pieces, like `Context` and `SharedPreferences`, in a `platformModule` defined in
androidMain/iosMain. Start Koin in `FilmyApplication.onCreate()`, and on iOS from
`iOSApp.init()`.

**Watch for:**
- No annotation processing in common code: Hilt/Dagger can't run there, which is why Koin
  (runtime) or Metro (compiler plugin) are the KMP options.
- Calling Kotlin from Swift: a function named `initKoin()` shows up as `doInitKoin()`,
  because `init` is reserved in Swift. Top-level functions live on `<FileName>Kt`.
- Do this step while still Android-only, with the app working after every commit.

## Step 4: Networking: Retrofit → Ktor

**Do:** Add `ktor-client-core`, `ktor-client-content-negotiation` and
`ktor-serialization-kotlinx-json` to commonMain, `ktor-client-okhttp` to androidMain and
`ktor-client-darwin` to iosMain. Re-implement `MoviesApiHelper` / `AccountApiHelper` on Ktor
behind the same interfaces.

**Watch for:**
- The engine is chosen per platform by which artifact sits in which source set. Common code
  just calls `HttpClient { ... }`.
- OkHttp interceptors become Ktor plugins: `defaultRequest {}` for base URL and headers,
  `install(Auth) { bearer {} }`, `createClientPlugin` for the region/language params, and
  `Logging` with `sanitizeHeader` to keep the access token out of logs.
- Test with `MockEngine`. Port `WireCompatVerificationTest` first, so you can prove the
  requests didn't change.

## Step 5: Storage: SharedPreferences → DataStore, Room → Room KMP

**Do:**
- Prefs: `androidx.datastore:datastore-preferences` (Google publishes it as KMP). Each platform
  supplies the file path: `context.filesDir` on Android, `NSDocumentDirectory` on iOS.
  On Android, use `SharedPreferencesMigration` so users keep their settings. Put the TMDB
  session in a `SecureStore` interface: the Keychain on iOS.
- Room: move entities, DAOs, converters and migrations to commonMain. Add
  `androidx.sqlite:sqlite-bundled` and an `expect object FilmyDatabaseConstructor :
  RoomDatabaseConstructor<FilmyDatabase>`. Add KSP for **every** target:
  `kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64`.

**Watch for:**
- Room KMP: DAOs must be `suspend` or return `Flow`, with no blocking queries. `room-ktx`
  isn't used. Keep the DB file name and version so Android upgrades in place.
- KSP in KMP is configured per target. Forget one and that target fails with
  "unresolved FilmyDatabaseConstructor".

## Step 6: ViewModels and Paging into commonMain

**Do:** Move the 15 ViewModels and the paging sources. Use
`org.jetbrains.androidx.lifecycle:lifecycle-viewmodel` (+ `-compose`), and
`androidx.paging:paging-common` / `paging-compose`.

**Watch for:**
- The ViewModel API is the same; `viewModelScope` and `SavedStateHandle` both exist.
  Remove `Context` from the 5 ViewModels that take it by injecting interfaces instead.
- **Who publishes what:** Google ships some androidx libraries as KMP itself (`room`, `paging`,
  `datastore`, `collection`, `lifecycle-viewmodel` core). JetBrains republishes the rest for
  non-Android targets under `org.jetbrains.compose.*` and `org.jetbrains.androidx.*` (Compose UI,
  navigation-compose, lifecycle-viewmodel-compose). On Android those JetBrains artifacts
  *resolve to the androidx ones*. That's why adding CMP 1.12.2 moved androidApp's androidx
  Compose from 1.11.0-beta02 to 1.12.1: both apps now run one Compose.
- `Dispatchers.IO` exists on iOS. `Dispatchers.Main` on iOS is the main queue.

## Step 7: UI: resources, then screens

**Do:**
1. Resources: copy `strings.xml` per locale into `composeResources/values-*`, drawables into
   `composeResources/drawable`, fonts into `composeResources/font`. Then switch
   `R.string.x` → `Res.string.x` and the import of `stringResource`/`painterResource`/
   `pluralStringResource` → `org.jetbrains.compose.resources.*`.
2. Seams: `LocalContext` doesn't exist in common code. Use `LocalUriHandler` (built in) for
   links. Custom Tabs / SFSafariViewController and the login flow go behind your own interface.
   Dynamic color goes behind an expect/actual.
3. Move screens leaf-first (reviews, gallery, people), with androidApp calling the moved
   composables. Last: `core/navigation` + home, then `MainActivity.setContent { App() }`.

**Watch for:**
- Compose code itself barely changes: same `androidx.compose.*` packages.
- `Font(Res.font.x)` is a `@Composable` call, so build your `FontFamily` inside composition.
- material-icons-extended on JetBrains is frozen at 1.7.3. Copy the 16 icons Filmy uses as
  `ImageVector`s instead.
- Coil 3 is KMP already. Swap `coil-network-okhttp` for `coil-network-ktor3`.
- Navigation: `org.jetbrains.androidx.navigation:navigation-compose`. The current string routes
  work; `@Serializable` type-safe routes are the idiomatic next step.
- Every new user-facing string needs all 5 locales, `<plurals>` for counts, and semantics
  (role/label) on click targets, as in androidApp today.

## Step 8: Make it an iOS app

**Do:** Set `TEAM_ID` and a `BUNDLE_ID` of your own in `iosApp/Configuration/Config.xcconfig`
to run on a real iPhone. Add the app icon to `Assets.xcassets`. Then the iOS-only work: the
login flow (`ASWebAuthenticationSession`), opening links, Keychain, edge swipe-back,
keyboard insets, VoiceOver.

**Watch for:**
- Kotlin `Flow`s and `suspend` functions are awkward from Swift. Keep Swift as thin as it is
  now: SwiftUI just hosts `MainViewController()`. SKIE helps if you later need more Swift
  interop.
- `Info.plist` must keep `CADisableMinimumFrameDurationOnPhone`, which Compose needs.
- The simulator needs no signing; a device needs your team.

## Step 9: What stays platform-specific

Glance widgets (→ WidgetKit in Swift on iOS), Firebase (per platform behind a `CrashReporter`
interface), the splash screen, the per-app language picker (iOS uses Settings), launcher
shortcuts and deep links (→ quick actions and Universal Links).

## Tests along the way

- `commonTest` uses `kotlin.test`. Turbine and `kotlinx-coroutines-test` are KMP.
- MockK is JVM-only, so in commonTest write fakes (like `FakeSharedPreferences` today).
  Robolectric tests stay in androidApp.
- CI runs on every push to `kmp`: Android lint, tests, screenshot tests and release build on
  Linux, plus the shared tests on the iOS simulator and an iosApp build on macOS.
