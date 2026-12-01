package io.github.nurlankkz2502.explorer.feature.favorites

import io.github.nurlankkz2502.explorer.core.mvi.BaseMviStore
import io.github.nurlankkz2502.explorer.core.mvi.MviEffect
import io.github.nurlankkz2502.explorer.core.mvi.MviIntent
import io.github.nurlankkz2502.explorer.core.mvi.MviState
import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.github.nurlankkz2502.explorer.domain.usecase.ObserveFavoritesUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch

sealed interface FavoritesIntent : MviIntent {
    data class Remove(val repo: Repo) : FavoritesIntent
    data class OpenRepo(val repo: Repo) : FavoritesIntent
}

data class FavoritesState(val items: List<Repo> = emptyList()) : MviState

sealed interface FavoritesEffect : MviEffect {
    data class NavigateToDetails(val owner: String, val name: String) : FavoritesEffect
}

class FavoritesStore(
    observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    dispatcher: CoroutineDispatcher,
) : BaseMviStore<FavoritesIntent, FavoritesState, FavoritesEffect>(FavoritesState(), dispatcher) {

    init {
        scope.launch { observeFavorites().collect { reduce { copy(items = it) } } }
    }

    override suspend fun handle(intent: FavoritesIntent) {
        when (intent) {
            is FavoritesIntent.Remove -> toggleFavorite(intent.repo)
            is FavoritesIntent.OpenRepo -> emit(FavoritesEffect.NavigateToDetails(intent.repo.owner, intent.repo.name))
        }
    }
}
