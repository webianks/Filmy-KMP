package com.webianks.filmy.shared

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

/**
 * iOS entry point into the shared Compose UI. Swift sees this top-level function as
 * `MainViewControllerKt.MainViewController()` (file name + "Kt"), and iosApp's
 * ContentView.swift wraps the returned UIViewController for SwiftUI.
 */
fun MainViewController(): UIViewController = ComposeUIViewController { App() }
