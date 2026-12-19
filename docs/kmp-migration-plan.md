# Filmy: Kotlin Multiplatform + Compose Multiplatform migration plan

Goal: one shared Kotlin codebase that ships the existing Android app **and** a new iOS app,
without a big-bang rewrite. Android keeps shipping from upstream `development` the whole time.

## Workflow

- The work lives on the fork **webianks/Filmy-KMP**, not on salRoid/Filmy.
- Branches: `master` and `development` mirror upstream; all migration work goes on `kmp`.
- Solo, so no PRs: one commit per plan step straight on `kmp`, with the Android build and unit
  tests green after every commit. Run a local code review before committing a step.
- Merge upstream `development` into `kmp` regularly, and always right before the steps that touch
  the most files (Hilt → Koin, the resource move).

## Where we start (as of 4.0.0)

- Single `:app` module, Groovy build scripts, no version catalog. AGP 9.4.1, Kotlin 2.3.10,
  Gradle 9.8, with the AGP 9 compatibility flags `android.builtInKotlin=false` and
  `android.newDsl=false` still set.
- About 21k lines of Kotlin, no Java. Already Compose-only, kotlinx-serialization models,
  Coil 3, Room 2.8, Paging 3.4: a good starting point.
- 15 `@HiltViewModel`s with no `SavedStateHandle`. 5 of them touch `Context` or
  `SharedPreferences`: Login, MovieDetails, Search, Movies, Shows.
- 63 Retrofit endpoints (40 movies/TV, 23 account) behind `MoviesApiHelper` / `AccountApiHelper`
  interfaces, plus 4 OkHttp interceptors in `di/AppModule.kt`.
- Room DB at version 5 (Movie, MovieDetails, Profile) with migrations 2→4 and 4→5.
- Resources: 214 strings + 2 plurals in 5 locales (en, de, es-ES, hi-IN, nl-NL), 21 vector
  drawables, 5 webp, 5 fonts. Only 16 distinct Material icons are used.
- Android-only features: 2 Glance widgets, the per-app language picker, Material You dynamic
  color, the `tech.salroid.com` deep link, launcher shortcuts and Firebase Analytics/Crashlytics.

## Target layout

```
androidApp/   com.android.application: MainActivity, Glance widgets, Firebase, manifest
shared/       kotlin.multiplatform + com.android.kotlin.multiplatform.library
  commonMain/   data, domain, ViewModels, Compose UI, composeResources/
  androidMain/  actuals: Custom Tabs, dynamic color, palette, prefs, crash reporting
  iosMain/      actuals: SFSafariViewController/ASWebAuthenticationSession, Keychain, ...
iosApp/       Xcode project: SwiftUI entry point, WidgetKit extension, Info.plist, assets
```

AGP 9 does not allow the Kotlin Multiplatform plugin and `com.android.application` in the same
module, so the app module has to split in two. That split is the first real step.

## Library choices

| Concern | Today | Choice | Notes |
|---|---|---|---|
| DI | Hilt | **Koin** (+ `koin-compose-viewmodel`) | Most mature on KMP. Metro is the alternative if compile-time checking matters more than maturity |
| HTTP | Retrofit + OkHttp | **Ktor client** (OkHttp engine on Android, Darwin on iOS) | Interceptors become Ktor plugins |
| JSON | kotlinx-serialization | unchanged | |
| DB | Room 2.8 | **Room KMP** + `BundledSQLiteDriver` | Same schema and migrations |
| Paging | Paging 3.4 | `paging-common` + `paging-compose` (both KMP) | |
| Prefs | SharedPreferences | **DataStore Preferences** (KMP) | Account session goes to Keychain on iOS (see Phase 1c) |
| Images | Coil 3 + OkHttp | Coil 3 + `coil-network-ktor3` | |
| Palette | androidx.palette | **kmpalette**, behind our own `rememberPaletteColors()` | Keeps androidx.palette on Android if the colors differ visibly |
| Navigation | androidx navigation-compose | JetBrains `navigation-compose` | Existing string routes keep working |
| Resources | `R.*` | Compose Multiplatform resources (`Res.*`) | |
| Icons | material-icons-extended | Copy the 16 icons used as `ImageVector`s | Drops a large, frozen dependency |
| Dates | SimpleDateFormat / Calendar | kotlinx-datetime | |
| Logging | `android.util.Log` | Kermit | |
| Secrets | `BuildConfig` from `secrets.properties` | BuildKonfig, still from `secrets.properties` | |
| Crash/analytics | Firebase | `CrashReporter` / `Analytics` interfaces; Firebase per platform | iOS: Firebase via SPM + CrashKiOS for readable Kotlin stack traces |
| Licenses screen | hand-rolled `OpenSourceLicenses.kt` | AboutLibraries (KMP) | Needed anyway once iOS pods/SPM deps exist |

## Phase 0: Build groundwork (Android only, no behaviour change)

1. Add a `gradle/libs.versions.toml` version catalog and convert the build scripts to
   Kotlin DSL.
2. Drop the AGP 9 compatibility flags (`builtInKotlin=false`, `newDsl=false`) and fix what breaks.
   The KMP Android library plugin expects the new DSL.
3. Rename `:app` → `:androidApp` and add an empty `:shared` KMP module with `androidTarget`,
   `iosArm64` and `iosSimulatorArm64`. `androidApp` depends on `shared`.
4. CI: add a macOS job that runs `:shared:compileKotlinIosSimulatorArm64` so iOS breakage
   shows up on every push to `kmp` from now on.

**Done when:** the app builds and behaves exactly as 4.0.0, and an empty `shared` compiles for iOS.

## Phase 1: Make the non-UI code platform-neutral (still Android only)

Each step is its own commit. The order follows the dependencies.

**1a. Hilt → Koin.** Replace `AppModule` with Koin modules, `@HiltViewModel` + `hiltViewModel()`
with `koinViewModel()`, and `@AccountPrefs` with a named qualifier. Touches about 29 files, all
mechanical. Do it first because everything that follows gets wired through it.

**1b. Retrofit → Ktor.** Keep the `MoviesApiHelper` / `AccountApiHelper` interfaces so ViewModels
don't change. Re-implement the 63 endpoints as Ktor calls and port the four interceptors:
- bearer token, unless the request already has `Authorization` → `DefaultRequest` + custom plugin
- `/3/` → `/4/` rewrite for `/auth/` paths → custom plugin, or just put v4 URLs in the calls
- `region` / `language` / `include_image_language` query params → custom plugin that reads prefs
- logging, debug only, with `Authorization` redacted → `Logging` plugin with `sanitizeHeader`

Port `WireCompatVerificationTest` to run against Ktor `MockEngine` so the request URLs and
headers are proven identical before and after.

**1c. SharedPreferences → DataStore.** Use `SharedPreferencesMigration` on Android so existing
users keep their settings. The TMDB session/access token (today a backup-excluded prefs file)
gets its own `SecureStore` interface: Android keeps the excluded file (or EncryptedFile), iOS uses
the Keychain.

**1d. Room → Room KMP.** Move entities, DAOs, `Converters`, `Migrations` and `FilmyDatabase`
to `commonMain`. Add a `@ConstructedBy` `RoomDatabaseConstructor`, use `BundledSQLiteDriver`, and
keep the DB file name and version 5 so Android upgrades in place. Keep exporting schemas.
Add a migration test from a v4/v5 Android DB.

**1e. Platform utilities.**
- `DateFormatterUtil`, `SimpleDateFormat`, `Calendar` → kotlinx-datetime plus a small
  `expect fun formatDate(...)` for localized month names.
- `HtmlCompat.fromHtml(...).toString()` in `Extensions.kt` → common HTML-entity/tag stripper.
- `java.util.Locale` and `AppCompatDelegate.getApplicationLocales()` → `expect fun currentAppLanguageTag()`.
- `java.io.Serializable` on models → remove (kotlinx `@Serializable` already covers them).
- `CrashReporting.kt` → `CrashReporter` interface; `Log` → Kermit; `BuildConfig` → BuildKonfig.
- `IpGeolocation` → Ktor.

**1f. Move data + ViewModels to `shared/commonMain`.** Paging sources, API helpers, DB and the 15
ViewModels (androidx `lifecycle-viewmodel` is KMP). Remove `Context` from the 5 ViewModels that
take it, by injecting interfaces instead. Unit tests move to `commonTest`: Turbine and
coroutines-test are KMP, but MockK isn't, so its uses become hand-written fakes (the
`FakeSharedPreferences` pattern already exists). Robolectric tests stay in `androidApp`.

**Done when:** `shared` holds all data and ViewModel code and compiles for iOS; Android is
unchanged for users; the test suite passes on JVM and iOS simulator.

## Phase 2: Move the UI to Compose Multiplatform (still Android only)

**2a. Resources.** Script the move of `res/values*/strings.xml` (5 locales, plurals included),
drawables and fonts into `shared/src/commonMain/composeResources/`. Then mechanically rewrite
`R.string.x` → `Res.string.x` and update the `stringResource` / `painterResource` / `pluralStringResource`
imports (about 65 + 38 files). Launcher icons, widget layouts and `xml/` stay in `androidApp`.
Any new iOS-only string still needs all 4 translations and plurals for counts.

**2b. Platform seams for UI**, provided through `CompositionLocal`s or Koin:
- `UrlOpener`: Custom Tabs on Android, `SFSafariViewController` on iOS (`AboutScreen`, `RatingsSection`).
- `LoginLauncher`: today it opens a Custom Tab and resumes on `ON_RESUME`. iOS uses
  `ASWebAuthenticationSession` with TMDB's `redirect_to` and a `filmy://auth` callback. That is
  cleaner, and Android could adopt the redirect too.
- Dynamic color: `expect fun platformColorScheme(dark)` returns Material You on Android 12+
  and the static scheme everywhere else.
- Palette: `rememberPaletteColors(imageUrl)` used by the 10 detail components.
- Language picker: on Android, the existing in-app picker; on iOS, a row that opens the app's
  page in Settings.
- Back handling: `BackHandler` uses (3 files) → the CMP back-handler API.
- Remove the remaining `LocalContext` uses (17 files) by routing them through these seams.

**2c. Move screens.** Move `core/navigation` and `ui/**` (except `ui/widget`) to `commonMain`,
screen by screen, starting with leaf screens (reviews, gallery, people) and ending with home and
details. Material3: the app uses androidx `material3:1.5.0-alpha16`. Check that the CMP
material3 release you target exposes the same APIs before moving the screens that use the newest
ones.

**2d. Screenshot tests.** The Android screenshot tests keep working against `commonMain`
composables via `androidApp`.

**Done when:** `androidApp` is just `MainActivity`, `FilmyApplication`, widgets and Firebase
wiring, and the Android app looks and behaves as before.

## Phase 3: The iOS app

1. `iosApp` Xcode project with a SwiftUI `@main` that hosts `ComposeUIViewController`. Start Koin
   from Swift. Target iOS 16+.
2. Implement the `iosMain` actuals from phases 1 and 2 (Keychain, URL opener, auth session,
   date/locale, crash reporter).
3. Firebase iOS SDK via Swift Package Manager, plus a `GoogleService-Info.plist` for a new iOS
   app in the Firebase project; CrashKiOS for Kotlin crash symbolication.
4. App icon, launch screen, `CFBundleLocalizations` for en/de/es/hi/nl (that is what makes the
   per-app language appear in iOS Settings), privacy manifest (`PrivacyInfo.xcprivacy`).
5. Deep links: the Android filter uses `http://tech.salroid.com`. Universal Links need HTTPS and an
   `apple-app-site-association` file on that domain, so this depends on access to the domain.
   Launcher shortcuts → Home Screen quick actions.
6. **Widgets (native, Swift):** a WidgetKit extension with Watchlist and To Rate widgets. The
   shared app writes a small JSON snapshot (titles, poster paths) to an App Group container
   whenever the lists change, mirroring what `WidgetRefresher` does on Android. The widget reads
   only that file. Posters get cached into the same container, because widgets can't do slow
   network fetches.
7. Native-feel pass: edge swipe-back on every pushed screen, scroll physics, keyboard insets on
   search, status bar style over the detail backdrops, haptics, VoiceOver labels. The
   accessibility roles and labels already on Android carry over through Compose semantics.

**Done when:** feature parity with Android minus dynamic color and the in-app language picker,
running on a physical iPhone.

## Phase 4: Ship iOS

- Apple Developer Program membership and an App Store Connect record (bundle ID, e.g.
  `tech.salroid.filmy`).
- Signing via fastlane match. A GitHub Actions macOS job builds and uploads to TestFlight.
- App Store privacy labels based on `PRIVACY.md` (Firebase Analytics/Crashlytics, TMDB account
  data), screenshots and TMDB attribution.
- TestFlight beta, then release.

## Rough size

| Phase | Size | Biggest cost |
|---|---|---|
| 0 Groundwork | S | AGP 9 new-DSL fallout |
| 1 Shared data layer | L | Ktor rewrite of 63 endpoints, test re-plumbing |
| 2 Shared UI | M–L | Mechanical but wide: resources, seams, 65+ files |
| 3 iOS app | L | Widgets in Swift, login flow, native-feel polish |
| 4 Ship | S–M | First App Store review |

Phases 0–2 add value even if iOS never ships: the code ends up cleaner and better tested.

## Risks and open decisions

- **CMP material3 lagging androidx alpha.** Some 1.5.0-alpha APIs may not exist yet in the CMP
  build. Fallback: keep those few composables in `androidMain` temporarily.
- **Palette fidelity.** kmpalette may pick slightly different swatches. Decide whether
  Android keeps androidx.palette.
- **Room KMP upgrade path.** Must be verified against real v4/v5 databases before release.
- **Login on iOS** relies on TMDB's `redirect_to` working with a custom scheme. Verify early
  with a spike.
- **Deep-link domain.** Universal Links need HTTPS and control of `tech.salroid.com`.
- **Koin vs Metro.** Decide before 1a; it is the widest-touching change.
- **iOS minimum version.** iOS 16 is suggested; going lower adds work in `ASWebAuthenticationSession`
  and WidgetKit.
