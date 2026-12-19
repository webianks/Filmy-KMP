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
        if #available(iOS 26.0, *) {
            NativeTabsView()
        } else {
            // Compose handles insets itself, so let it draw edge to edge.
            ComposeView()
                .ignoresSafeArea()
        }
    }
}

// iOS 26: a native tab bar, which the system draws with Liquid Glass, and a Compose view per tab
// that keeps its own navigation. Compose hides the bar on screens past a tab's first.
@available(iOS 26.0, *)
struct NativeTabsView: View {
    @State private var showOnboarding = MainViewControllerKt.shouldShowOnboarding()
    @State private var tabBarVisible = [true, true, true, true]
    @State private var colorScheme: ColorScheme?

    private let titles = MainViewControllerKt.tabTitles()
    // Movies, Shows, Collection and Account, as in TopLevelDestinations.
    private let icons = ["film", "tv", "books.vertical", "person.crop.circle"]

    var body: some View {
        if showOnboarding {
            OnboardingComposeView { showOnboarding = false }
                .ignoresSafeArea()
        } else {
            TabView {
                ForEach(titles.indices, id: \.self) { index in
                    Tab(titles[index], systemImage: icons[index]) {
                        TabComposeView(
                            tabIndex: index,
                            onTabBarVisibleChange: { tabBarVisible[index] = $0 },
                            onColorSchemeChange: { colorScheme = $0 }
                        )
                        .ignoresSafeArea()
                        .toolbar(tabBarVisible[index] ? .visible : .hidden, for: .tabBar)
                    }
                }
            }
            .tint(Color.accentColor)
            .preferredColorScheme(colorScheme)
        }
    }
}

@available(iOS 26.0, *)
private struct TabComposeView: UIViewControllerRepresentable {
    let tabIndex: Int
    let onTabBarVisibleChange: (Bool) -> Void
    let onColorSchemeChange: (ColorScheme?) -> Void

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.TabViewController(
            tabIndex: Int32(tabIndex),
            onTabBarVisibleChange: { onTabBarVisibleChange($0.boolValue) },
            onColorSchemeChange: { isDark in
                onColorSchemeChange(isDark.map { $0.boolValue ? .dark : .light })
            }
        )
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

@available(iOS 26.0, *)
private struct OnboardingComposeView: UIViewControllerRepresentable {
    let onDone: () -> Void

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.OnboardingViewController(onDone: onDone)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
