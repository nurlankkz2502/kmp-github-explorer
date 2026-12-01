package io.github.nurlankkz2502.explorer.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.arkivanov.decompose.defaultComponentContext
import io.github.nurlankkz2502.explorer.shared.RootComponent
import io.github.nurlankkz2502.explorer.shared.RootContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Created outside of setContent so it survives recomposition; Decompose restores
        // the navigation stack and retained stores across configuration changes.
        val root = RootComponent(defaultComponentContext())
        setContent { RootContent(root) }
    }
}
