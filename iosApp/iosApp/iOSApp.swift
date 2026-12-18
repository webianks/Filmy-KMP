import SwiftUI
import Shared // the framework built from the :shared Gradle module

// The iOS app's entry point, the equivalent of androidApp's Application + launcher Activity.
@main
struct iOSApp: App {
    init() {
        // Starts Koin (shared/src/iosMain/.../KoinIos.kt) before any Kotlin code needs it.
        KoinIosKt.setUpKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
