package io.github.nurlankkz2502.explorer.feature.favorites

import com.arkivanov.decompose.ComponentContext
import io.github.nurlankkz2502.explorer.core.mvi.retainedStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class FavoritesComponent(
    componentContext: ComponentContext,
    storeFactory: () -> FavoritesStore,
    val onOpenDetails: (owner: String, name: String) -> Unit,
) : ComponentContext by componentContext {

    private val store = retainedStore(factory = storeFactory)

    val state: StateFlow<FavoritesState> = store.state
    val effects: Flow<FavoritesEffect> = store.effects

    fun accept(intent: FavoritesIntent) = store.accept(intent)
}
