package io.github.nurlankkz2502.explorer.data.remote

import io.github.nurlankkz2502.explorer.domain.model.Repo
import io.github.nurlankkz2502.explorer.domain.model.RepoPage

internal fun RepoDto.toDomain() = Repo(
    id = id,
    owner = owner.login,
    name = name,
    description = description,
    stars = stars,
    forks = forks,
    language = language,
    topics = topics,
    htmlUrl = htmlUrl,
)

internal fun SearchResponseDto.toDomain() = RepoPage(items = items.map { it.toDomain() }, totalCount = totalCount)
