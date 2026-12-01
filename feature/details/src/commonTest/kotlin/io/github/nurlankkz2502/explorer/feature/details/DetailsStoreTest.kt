package io.github.nurlankkz2502.explorer.feature.details

import io.github.nurlankkz2502.explorer.core.common.AppError
import io.github.nurlankkz2502.explorer.core.common.AppResult
import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.github.nurlankkz2502.explorer.domain.model.RepoPage
import io.github.nurlankkz2502.explorer.domain.repository.FavoritesRepository
import io.github.nurlankkz2502.explorer.domain.repository.RepoRepository
import io.github.nurlankkz2502.explorer.domain.usecase.GetRepoDetailsUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.ObserveFavoritesUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DetailsStoreTest {

    private val sample = Repo(7, "JetBrains", "kotlin", "The Kotlin language", 50_000, 6_000, "Kotlin", listOf("compiler"), "https://github.com/JetBrains/kotlin")
    private var result: AppResult<Repo> = AppResult.Success(sample)
    private val favorites = MutableStateFlow<List<Repo>>(emptyList())

    private val repoRepository = object : RepoRepository {
        override suspend fun search(query: String, page: Int, perPage: Int): AppResult<RepoPage> = error("unused")
        override suspend fun details(owner: String, name: String): AppResult<Repo> = result
    }
    private val favoritesRepository = object : FavoritesRepository {
        override fun observe(): Flow<List<Repo>> = favorites
        override suspend fun toggle(repo: Repo) {
            favorites.value = if (repo in favorites.value) favorites.value - repo else favorites.value + repo
        }
    }

    private fun TestScope.store() = DetailsStore(
        owner = "JetBrains",
        name = "kotlin",
        getDetails = GetRepoDetailsUseCase(repoRepository),
        observeFavorites = ObserveFavoritesUseCase(favoritesRepository),
        toggleFavorite = ToggleFavoriteUseCase(favoritesRepository),
        dispatcher = StandardTestDispatcher(testScheduler),
    )

    @Test
    fun `loads details on start`() = runTest {
        val store = store()
        advanceUntilIdle()
        assertEquals(sample, store.state.value.repo)
        assertFalse(store.state.value.isLoading)
        store.onDestroy()
    }

    @Test
    fun `toggle favorite updates flag`() = runTest {
        val store = store()
        advanceUntilIdle()
        store.accept(DetailsIntent.ToggleFavorite)
        advanceUntilIdle()
        assertTrue(store.state.value.isFavorite)
        store.onDestroy()
    }

    @Test
    fun `not found error and retry`() = runTest {
        result = AppResult.Failure(AppError.NotFound)
        val store = store()
        advanceUntilIdle()
        assertEquals(AppError.NotFound, store.state.value.error)

        result = AppResult.Success(sample)
        store.accept(DetailsIntent.Retry)
        advanceUntilIdle()
        assertEquals(null, store.state.value.error)
        assertEquals(sample, store.state.value.repo)
        store.onDestroy()
    }
}
