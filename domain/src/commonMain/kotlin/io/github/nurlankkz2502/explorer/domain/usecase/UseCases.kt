package io.github.nurlankkz2502.explorer.domain.usecase

import io.github.nurlankkz2502.explorer.core.common.AppResult
import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.github.nurlankkz2502.explorer.domain.model.RepoPage
import io.github.nurlankkz2502.explorer.domain.repository.FavoritesRepository
import io.github.nurlankkz2502.explorer.domain.repository.RepoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class SearchReposUseCase(private val repository: RepoRepository) {
    suspend operator fun invoke(query: String, page: Int): AppResult<RepoPage> =
        repository.search(query.trim(), page, PAGE_SIZE)

    companion object {
        const val PAGE_SIZE = 30
        const val MIN_QUERY_LENGTH = 2
    }
}

class GetRepoDetailsUseCase(private val repository: RepoRepository) {
    suspend operator fun invoke(owner: String, name: String): AppResult<Repo> = repository.details(owner, name)
}

class ObserveFavoritesUseCase(private val favorites: FavoritesRepository) {
    operator fun invoke(): Flow<List<Repo>> = favorites.observe()

    fun ids(): Flow<Set<Long>> = favorites.observe().map { list -> list.mapTo(HashSet()) { it.id } }.distinctUntilChanged()
}

class ToggleFavoriteUseCase(private val favorites: FavoritesRepository) {
    suspend operator fun invoke(repo: Repo) = favorites.toggle(repo)
}
