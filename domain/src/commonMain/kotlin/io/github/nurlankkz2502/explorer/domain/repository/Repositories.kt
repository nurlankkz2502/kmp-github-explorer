package io.github.nurlankkz2502.explorer.domain.repository

import io.github.nurlankkz2502.explorer.core.common.AppResult
import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.github.nurlankkz2502.explorer.domain.model.RepoPage
import kotlinx.coroutines.flow.Flow

interface RepoRepository {
    suspend fun search(query: String, page: Int, perPage: Int): AppResult<RepoPage>
    suspend fun details(owner: String, name: String): AppResult<Repo>
}

interface FavoritesRepository {
    fun observe(): Flow<List<Repo>>
    suspend fun toggle(repo: Repo)
}
