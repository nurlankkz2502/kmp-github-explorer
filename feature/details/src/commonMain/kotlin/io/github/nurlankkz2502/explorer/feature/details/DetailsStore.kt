package io.github.nurlankkz2502.explorer.feature.details

import io.github.nurlankkz2502.explorer.core.common.AppError
import io.github.nurlankkz2502.explorer.core.common.AppResult
import io.github.nurlankkz2502.explorer.core.mvi.BaseMviStore
import io.github.nurlankkz2502.explorer.core.mvi.MviEffect
import io.github.nurlankkz2502.explorer.core.mvi.MviIntent
import io.github.nurlankkz2502.explorer.core.mvi.MviState
import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.github.nurlankkz2502.explorer.domain.usecase.GetRepoDetailsUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.ObserveFavoritesUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch

sealed interface DetailsIntent : MviIntent {
    data object Retry : DetailsIntent
    data object ToggleFavorite : DetailsIntent
    data object Back : DetailsIntent
}

data class DetailsState(
    val owner: String,
    val name: String,
    val repo: Repo? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true,
    val error: AppError? = null,
) : MviState

sealed interface DetailsEffect : MviEffect {
    data object NavigateBack : DetailsEffect
}

class DetailsStore(
    owner: String,
    name: String,
    private val getDetails: GetRepoDetailsUseCase,
    observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    dispatcher: CoroutineDispatcher,
) : BaseMviStore<DetailsIntent, DetailsState, DetailsEffect>(DetailsState(owner, name), dispatcher) {

    init {
        scope.launch {
            observeFavorites().collect { list ->
                reduce { copy(isFavorite = list.any { it.owner == this.owner && it.name == this.name }) }
            }
        }
        scope.launch { load() }
    }

    override suspend fun handle(intent: DetailsIntent) {
        when (intent) {
            DetailsIntent.Retry -> load()
            DetailsIntent.ToggleFavorite -> currentState.repo?.let { toggleFavorite(it) }
            DetailsIntent.Back -> emit(DetailsEffect.NavigateBack)
        }
    }

    private suspend fun load() {
        reduce { copy(isLoading = true, error = null) }
        when (val result = getDetails(currentState.owner, currentState.name)) {
            is AppResult.Success -> reduce { copy(isLoading = false, repo = result.value) }
            is AppResult.Failure -> reduce { copy(isLoading = false, error = result.error) }
        }
    }
}
