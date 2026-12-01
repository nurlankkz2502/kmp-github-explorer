package io.github.nurlankkz2502.explorer.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/** Injected instead of hard-coded dispatchers so tests can substitute a TestDispatcher. */
interface DispatchersProvider {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
}

object DefaultDispatchersProvider : DispatchersProvider {
    override val main: CoroutineDispatcher get() = Dispatchers.Main.immediate
    override val io: CoroutineDispatcher get() = Dispatchers.IO
}
