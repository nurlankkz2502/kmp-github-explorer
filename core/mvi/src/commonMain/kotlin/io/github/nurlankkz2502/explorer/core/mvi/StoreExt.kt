package io.github.nurlankkz2502.explorer.core.mvi

import com.arkivanov.essenty.instancekeeper.InstanceKeeperOwner
import com.arkivanov.essenty.instancekeeper.getOrCreate

/** Returns the store retained across configuration changes, creating it on first access. */
fun <S : BaseMviStore<*, *, *>> InstanceKeeperOwner.retainedStore(key: String = "store", factory: () -> S): S =
    instanceKeeper.getOrCreate(key, factory)
