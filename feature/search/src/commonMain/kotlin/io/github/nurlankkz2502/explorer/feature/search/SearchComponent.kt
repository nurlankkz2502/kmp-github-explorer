package io.github.nurlankkz2502.explorer.feature.search

import com.arkivanov.decompose.ComponentContext
import io.github.nurlankkz2502.explorer.core.mvi.retainedStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class SearchComponent(
    componentContext: ComponentContext,
    storeFactory: () -> SearchStore,
    val onOpenDetails: (owner: String, name: String) -> Unit,
) : ComponentContext by componentContext {

    private val store = retainedStore(factory = storeFactory)

    val state: StateFlow<SearchState> = store.state
    val effects: Flow<SearchEffect> = store.effects

    fun accept(intent: SearchIntent) = store.accept(intent)
}
