package io.github.nurlankkz2502.explorer.feature.search

import io.github.nurlankkz2502.explorer.core.common.AppError
import io.github.nurlankkz2502.explorer.core.common.AppResult
import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.github.nurlankkz2502.explorer.domain.model.RepoPage
import io.github.nurlankkz2502.explorer.domain.repository.FavoritesRepository
import io.github.nurlankkz2502.explorer.domain.repository.RepoRepository
import io.github.nurlankkz2502.explorer.domain.usecase.ObserveFavoritesUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.SearchReposUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SearchStoreTest {

    private val repos = FakeRepoRepository()
    private val favorites = FakeFavorites()

    private fun TestScope.store() = SearchStore(
        searchRepos = SearchReposUseCase(repos),
        observeFavorites = ObserveFavoritesUseCase(favorites),
        toggleFavorite = ToggleFavoriteUseCase(favorites),
        dispatcher = StandardTestDispatcher(testScheduler),
        debounceMillis = 400,
    )

    @Test
    fun `typing is debounced into a single request`() = runTest {
        val store = store()
        store.accept(SearchIntent.QueryChanged("ko"))
        store.accept(SearchIntent.QueryChanged("kot"))
        store.accept(SearchIntent.QueryChanged("kotlin"))
        advanceTimeBy(399)
        runCurrent()
        assertEquals(emptyList(), repos.requests)

        advanceUntilIdle()
        assertEquals(listOf("kotlin" to 1), repos.requests)
        assertEquals(SearchReposUseCase.PAGE_SIZE, store.state.value.items.size)
        store.onDestroy()
    }

    @Test
    fun `short query does not hit the network`() = runTest {
        val store = store()
        store.accept(SearchIntent.QueryChanged("k"))
        advanceUntilIdle()
        assertTrue(repos.requests.isEmpty())
        assertTrue(store.state.value.items.isEmpty())
        store.onDestroy()
    }

    @Test
    fun `next page is appended and end is detected`() = runTest {
        repos.total = SearchReposUseCase.PAGE_SIZE + 5
        val store = store()
        store.accept(SearchIntent.QueryChanged("kotlin"))
        advanceUntilIdle()
        store.accept(SearchIntent.LoadNextPage)
        advanceUntilIdle()

        val state = store.state.value
        assertEquals(SearchReposUseCase.PAGE_SIZE + 5, state.items.size)
        assertTrue(state.endReached)
        assertEquals(listOf("kotlin" to 1, "kotlin" to 2), repos.requests)
        store.onDestroy()
    }

    @Test
    fun `error is shown and retry recovers`() = runTest {
        repos.error = AppError.RateLimited
        val store = store()
        store.accept(SearchIntent.QueryChanged("kotlin"))
        advanceUntilIdle()
        assertEquals(AppError.RateLimited, store.state.value.error)

        repos.error = null
        store.accept(SearchIntent.Retry)
        advanceUntilIdle()
        assertEquals(null, store.state.value.error)
        assertFalse(store.state.value.items.isEmpty())
        store.onDestroy()
    }

    @Test
    fun `favorite toggle is reflected in state`() = runTest {
        val store = store()
        store.accept(SearchIntent.QueryChanged("kotlin"))
        advanceUntilIdle()
        val repo = store.state.value.items.first()

        store.accept(SearchIntent.ToggleFavorite(repo))
        advanceUntilIdle()
        assertEquals(setOf(repo.id), store.state.value.favoriteIds)
        store.onDestroy()
    }

    @Test
    fun `opening a repo emits navigation effect`() = runTest {
        val store = store()
        store.accept(SearchIntent.QueryChanged("kotlin"))
        advanceUntilIdle()
        val repo = store.state.value.items.first()

        store.accept(SearchIntent.OpenRepo(repo))
        advanceUntilIdle()
        assertEquals(SearchEffect.NavigateToDetails(repo.owner, repo.name), store.effects.first())
        store.onDestroy()
    }
}

internal class FakeRepoRepository : RepoRepository {
    val requests = mutableListOf<Pair<String, Int>>()
    var total = 1_000
    var error: AppError? = null

    override suspend fun search(query: String, page: Int, perPage: Int): AppResult<RepoPage> {
        requests += query to page
        error?.let { return AppResult.Failure(it) }
        val from = (page - 1) * perPage
        val count = (total - from).coerceIn(0, perPage)
        return AppResult.Success(RepoPage(List(count) { repo(from + it.toLong()) }, total))
    }

    override suspend fun details(owner: String, name: String): AppResult<Repo> = AppResult.Success(repo(1))
}

internal class FakeFavorites : FavoritesRepository {
    private val items = MutableStateFlow<List<Repo>>(emptyList())
    override fun observe(): Flow<List<Repo>> = items
    override suspend fun toggle(repo: Repo) {
        items.value = if (items.value.any { it.id == repo.id }) items.value - repo else items.value + repo
    }
}

internal fun repo(id: Long) = Repo(id, "owner$id", "repo$id", null, 0, 0, "Kotlin", emptyList(), "https://github.com/owner$id/repo$id")
