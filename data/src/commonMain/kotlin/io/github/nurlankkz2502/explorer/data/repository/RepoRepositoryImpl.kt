package io.github.nurlankkz2502.explorer.data.repository

import io.github.nurlankkz2502.explorer.core.common.AppResult
import io.github.nurlankkz2502.explorer.core.common.DispatchersProvider
import io.github.nurlankkz2502.explorer.core.common.resultOf
import io.github.nurlankkz2502.explorer.core.network.toAppError
import io.github.nurlankkz2502.explorer.data.remote.GitHubApi
import io.github.nurlankkz2502.explorer.data.remote.toDomain
import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.github.nurlankkz2502.explorer.domain.model.RepoPage
import io.github.nurlankkz2502.explorer.domain.repository.RepoRepository
import kotlinx.coroutines.withContext

internal class RepoRepositoryImpl(
    private val api: GitHubApi,
    private val dispatchers: DispatchersProvider,
) : RepoRepository {

    override suspend fun search(query: String, page: Int, perPage: Int): AppResult<RepoPage> =
        withContext(dispatchers.io) {
            resultOf(Throwable::toAppError) { api.searchRepositories(query, page, perPage).toDomain() }
        }

    override suspend fun details(owner: String, name: String): AppResult<Repo> =
        withContext(dispatchers.io) {
            resultOf(Throwable::toAppError) { api.repository(owner, name).toDomain() }
        }
}
