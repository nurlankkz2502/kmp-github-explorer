package io.github.nurlankkz2502.explorer.data.repository

import io.github.nurlankkz2502.explorer.data.local.FavoritesStorage
import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.github.nurlankkz2502.explorer.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Single source of truth: in-memory StateFlow, written through to persistent storage. */
internal class FavoritesRepositoryImpl(private val storage: FavoritesStorage) : FavoritesRepository {

    private val favorites = MutableStateFlow(storage.read())

    override fun observe(): Flow<List<Repo>> = favorites.asStateFlow()

    override suspend fun toggle(repo: Repo) {
        favorites.update { current ->
            if (current.any { it.id == repo.id }) current.filterNot { it.id == repo.id } else listOf(repo) + current
        }
        storage.write(favorites.value)
    }
}
