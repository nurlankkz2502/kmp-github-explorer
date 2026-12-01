package io.github.nurlankkz2502.explorer.domain.model

data class Repo(
    val id: Long,
    val owner: String,
    val name: String,
    val description: String?,
    val stars: Int,
    val forks: Int,
    val language: String?,
    val topics: List<String>,
    val htmlUrl: String,
) {
    val fullName: String get() = "$owner/$name"
}

data class RepoPage(
    val items: List<Repo>,
    val totalCount: Int,
)
