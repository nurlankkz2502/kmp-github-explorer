package io.github.nurlankkz2502.explorer.feature.details

import com.arkivanov.decompose.ComponentContext
import io.github.nurlankkz2502.explorer.core.mvi.retainedStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class DetailsComponent(
    componentContext: ComponentContext,
    storeFactory: () -> DetailsStore,
    val onBack: () -> Unit,
) : ComponentContext by componentContext {

    private val store = retainedStore(factory = storeFactory)

    val state: StateFlow<DetailsState> = store.state
    val effects: Flow<DetailsEffect> = store.effects

    fun accept(intent: DetailsIntent) = store.accept(intent)
}
