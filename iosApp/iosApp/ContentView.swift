import SwiftUI
import UIKit
import Shared // the framework built from the :shared Gradle module

// Hosts the shared Compose UI inside SwiftUI. MainViewController() is the
// Kotlin function in shared/src/iosMain/.../MainViewController.kt.
struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        // Compose handles insets itself (safeDrawingPadding in App.kt), so let it draw edge to edge.
        ComposeView()
            .ignoresSafeArea()
    }
}
