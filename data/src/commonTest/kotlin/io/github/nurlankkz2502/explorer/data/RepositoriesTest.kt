package io.github.nurlankkz2502.explorer.data

import com.russhwolf.settings.MapSettings
import io.github.nurlankkz2502.explorer.core.common.AppError
import io.github.nurlankkz2502.explorer.core.common.AppResult
import io.github.nurlankkz2502.explorer.core.common.DispatchersProvider
import io.github.nurlankkz2502.explorer.core.network.HttpClientFactory
import io.github.nurlankkz2502.explorer.data.local.FavoritesStorage
import io.github.nurlankkz2502.explorer.data.remote.GitHubApi
import io.github.nurlankkz2502.explorer.data.repository.FavoritesRepositoryImpl
import io.github.nurlankkz2502.explorer.data.repository.RepoRepositoryImpl
import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RepositoriesTest {

    private val dispatchers = object : DispatchersProvider {
        override val main: CoroutineDispatcher = UnconfinedTestDispatcher()
        override val io: CoroutineDispatcher = UnconfinedTestDispatcher()
    }

    private fun repository(status: HttpStatusCode, body: String, onRequest: (String) -> Unit = {}): RepoRepositoryImpl {
        val engine = MockEngine { request ->
            onRequest(request.url.toString())
            respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        return RepoRepositoryImpl(GitHubApi(HttpClientFactory.create(GitHubApi.BASE_URL, engine)), dispatchers)
    }

    @Test
    fun `search maps response and sends query params`() = runTest {
        var url = ""
        val result = repository(HttpStatusCode.OK, SEARCH_JSON) { url = it }.search("kmp", page = 2, perPage = 30)

        val page = assertIs<AppResult.Success<*>>(result).value as io.github.nurlankkz2502.explorer.domain.model.RepoPage
        assertEquals(1, page.items.size)
        assertEquals("JetBrains/compose-multiplatform", page.items.first().fullName)
        assertEquals(15_000, page.items.first().stars)
        assertTrue("q=kmp" in url && "page=2" in url && "per_page=30" in url, url)
    }

    @Test
    fun `403 is mapped to rate limit`() = runTest {
        val result = repository(HttpStatusCode.Forbidden, """{"message":"API rate limit exceeded"}""").search("kmp", 1, 30)
        assertEquals(AppResult.Failure(AppError.RateLimited), result)
    }

    @Test
    fun `404 is mapped to not found`() = runTest {
        val result = repository(HttpStatusCode.NotFound, """{"message":"Not Found"}""").details("a", "b")
        assertEquals(AppResult.Failure(AppError.NotFound), result)
    }

    @Test
    fun `favorites are persisted between instances`() = runTest {
        val settings = MapSettings()
        val repo = Repo(1, "JetBrains", "kotlin", null, 1, 1, "Kotlin", emptyList(), "https://github.com/JetBrains/kotlin")

        FavoritesRepositoryImpl(FavoritesStorage(settings, HttpClientFactory.json)).toggle(repo)
        val restored = FavoritesRepositoryImpl(FavoritesStorage(settings, HttpClientFactory.json))
        assertEquals(listOf(repo), restored.observe().first())

        restored.toggle(repo)
        assertTrue(restored.observe().first().isEmpty())
    }

    private companion object {
        const val SEARCH_JSON = """
            {
              "total_count": 1,
              "items": [{
                "id": 42,
                "name": "compose-multiplatform",
                "owner": {"login": "JetBrains"},
                "description": "Compose for every platform",
                "stargazers_count": 15000,
                "forks_count": 1100,
                "language": "Kotlin",
                "topics": ["compose", "kotlin"],
                "html_url": "https://github.com/JetBrains/compose-multiplatform",
                "unknown_field": true
              }]
            }
        """
    }
}
