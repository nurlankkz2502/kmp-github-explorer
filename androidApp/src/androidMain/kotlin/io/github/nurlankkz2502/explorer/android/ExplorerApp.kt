package io.github.nurlankkz2502.explorer.android

import android.app.Application
import io.github.nurlankkz2502.explorer.shared.di.initKoin

class ExplorerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
