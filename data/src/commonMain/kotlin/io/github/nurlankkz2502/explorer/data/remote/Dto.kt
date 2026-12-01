package io.github.nurlankkz2502.explorer.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// @SerialName pins JSON field names at compile time, so R8 can freely obfuscate Kotlin names.

@Serializable
internal data class SearchResponseDto(
    @SerialName("total_count") val totalCount: Int,
    @SerialName("items") val items: List<RepoDto>,
)

@Serializable
internal data class RepoDto(
    @SerialName("id") val id: Long,
    @SerialName("name") val name: String,
    @SerialName("owner") val owner: OwnerDto,
    @SerialName("description") val description: String? = null,
    @SerialName("stargazers_count") val stars: Int = 0,
    @SerialName("forks_count") val forks: Int = 0,
    @SerialName("language") val language: String? = null,
    @SerialName("topics") val topics: List<String> = emptyList(),
    @SerialName("html_url") val htmlUrl: String,
)

@Serializable
internal data class OwnerDto(
    @SerialName("login") val login: String,
)
