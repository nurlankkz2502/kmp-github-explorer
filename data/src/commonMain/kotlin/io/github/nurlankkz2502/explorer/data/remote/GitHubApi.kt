package io.github.nurlankkz2502.explorer.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class GitHubApi(private val client: HttpClient) {

    suspend fun searchRepositories(query: String, page: Int, perPage: Int): SearchResponseDto =
        client.get("search/repositories") {
            parameter("q", query)
            parameter("sort", "stars")
            parameter("page", page)
            parameter("per_page", perPage)
        }.body()

    suspend fun repository(owner: String, name: String): RepoDto =
        client.get("repos/$owner/$name").body()

    companion object {
        const val BASE_URL = "https://api.github.com/"
    }
}
