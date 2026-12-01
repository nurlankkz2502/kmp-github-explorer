package io.github.nurlankkz2502.explorer.feature.search

import io.github.nurlankkz2502.explorer.core.common.AppError
import io.github.nurlankkz2502.explorer.core.common.AppResult
import io.github.nurlankkz2502.explorer.core.mvi.BaseMviStore
import io.github.nurlankkz2502.explorer.core.mvi.MviEffect
import io.github.nurlankkz2502.explorer.core.mvi.MviIntent
import io.github.nurlankkz2502.explorer.core.mvi.MviState
import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.github.nurlankkz2502.explorer.domain.usecase.ObserveFavoritesUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.SearchReposUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

sealed interface SearchIntent : MviIntent {
    data class QueryChanged(val query: String) : SearchIntent
    data object LoadNextPage : SearchIntent
    data object Retry : SearchIntent
    data class ToggleFavorite(val repo: Repo) : SearchIntent
    data class OpenRepo(val repo: Repo) : SearchIntent
}

data class SearchState(
    val query: String = "",
    val items: List<Repo> = emptyList(),
    val favoriteIds: Set<Long> = emptySet(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: AppError? = null,
    val nextPage: Int = 1,
    val endReached: Boolean = false,
) : MviState

sealed interface SearchEffect : MviEffect {
    data class NavigateToDetails(val owner: String, val name: String) : SearchEffect
}

@OptIn(FlowPreview::class)
class SearchStore(
    private val searchRepos: SearchReposUseCase,
    observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    dispatcher: CoroutineDispatcher,
    debounceMillis: Long = 400,
) : BaseMviStore<SearchIntent, SearchState, SearchEffect>(SearchState(), dispatcher) {

    private val queries = MutableStateFlow("")
    private var pageJob: Job? = null

    init {
        scope.launch { observeFavorites.ids().collect { ids -> reduce { copy(favoriteIds = ids) } } }
        // debounce: no request per keystroke; collectLatest cancels an in-flight first page
        // as soon as the user types something new.
        scope.launch {
            queries.debounce(debounceMillis).distinctUntilChanged().collectLatest { query -> loadFirstPage(query) }
        }
    }

    override suspend fun handle(intent: SearchIntent) {
        when (intent) {
            is SearchIntent.QueryChanged -> {
                reduce { copy(query = intent.query) }
                queries.value = intent.query.trim()
            }
            SearchIntent.LoadNextPage -> loadNextPage()
            SearchIntent.Retry -> if (currentState.items.isEmpty()) loadFirstPage(queries.value) else loadNextPage()
            is SearchIntent.ToggleFavorite -> toggleFavorite(intent.repo)
            is SearchIntent.OpenRepo -> emit(SearchEffect.NavigateToDetails(intent.repo.owner, intent.repo.name))
        }
    }

    private suspend fun loadFirstPage(query: String) {
        pageJob?.cancel()
        if (query.length < SearchReposUseCase.MIN_QUERY_LENGTH) {
            reduce { copy(items = emptyList(), isLoading = false, error = null, nextPage = 1, endReached = false) }
            return
        }
        reduce { copy(isLoading = true, error = null, items = emptyList(), nextPage = 1, endReached = false) }
        when (val result = searchRepos(query, page = 1)) {
            is AppResult.Success -> reduce {
                copy(
                    isLoading = false,
                    items = result.value.items,
                    nextPage = 2,
                    endReached = result.value.items.size >= result.value.totalCount ||
                        result.value.items.size < SearchReposUseCase.PAGE_SIZE,
                )
            }
            is AppResult.Failure -> reduce { copy(isLoading = false, error = result.error) }
        }
    }

    private fun loadNextPage() {
        val s = currentState
        if (s.isLoading || s.isLoadingMore || s.endReached || s.items.isEmpty()) return
        pageJob = scope.launch {
            reduce { copy(isLoadingMore = true, error = null) }
            when (val result = searchRepos(queries.value, s.nextPage)) {
                is AppResult.Success -> reduce {
                    val merged = (items + result.value.items).distinctBy { it.id }
                    copy(
                        isLoadingMore = false,
                        items = merged,
                        nextPage = nextPage + 1,
                        endReached = result.value.items.size < SearchReposUseCase.PAGE_SIZE || merged.size >= result.value.totalCount,
                    )
                }
                is AppResult.Failure -> reduce { copy(isLoadingMore = false, error = result.error) }
            }
        }
    }
}
