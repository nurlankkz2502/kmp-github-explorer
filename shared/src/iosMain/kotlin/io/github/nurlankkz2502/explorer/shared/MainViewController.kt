package io.github.nurlankkz2502.explorer.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.ApplicationLifecycle
import io.github.nurlankkz2502.explorer.shared.di.initKoin
import platform.UIKit.UIViewController

/** Entry point for the iOS app (called from SwiftUI). */
fun MainViewController(): UIViewController {
    initKoin()
    val root = RootComponent(DefaultComponentContext(lifecycle = ApplicationLifecycle()))
    return ComposeUIViewController { RootContent(root) }
}
