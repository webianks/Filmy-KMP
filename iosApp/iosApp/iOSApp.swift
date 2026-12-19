import SwiftUI
import Shared // the framework built from the :shared Gradle module

// The iOS app's entry point, the equivalent of androidApp's Application + launcher Activity.
@main
struct iOSApp: App {
    init() {
        // Starts Koin (shared/src/commonMain/.../di/InitKoin.kt) before any Kotlin code needs it.
        // Kotlin's initKoin: Swift sees "doInitKoin", and no default arguments.
        InitKoinKt.doInitKoin(config: nil)
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
