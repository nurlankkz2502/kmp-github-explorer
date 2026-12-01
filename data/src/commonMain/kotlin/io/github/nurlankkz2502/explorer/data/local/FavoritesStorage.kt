package io.github.nurlankkz2502.explorer.data.local

import com.russhwolf.settings.Settings
import io.github.nurlankkz2502.explorer.domain.model.Repo
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Favorites are small, so a JSON list in key-value storage is enough (no database needed). */
internal class FavoritesStorage(private val settings: Settings, private val json: Json) {

    fun read(): List<Repo> {
        val raw = settings.getStringOrNull(KEY) ?: return emptyList()
        return runCatching { json.decodeFromString(ListSerializer(StoredRepo.serializer()), raw) }
            .getOrDefault(emptyList())
            .map { it.toDomain() }
    }

    fun write(items: List<Repo>) {
        settings.putString(KEY, json.encodeToString(ListSerializer(StoredRepo.serializer()), items.map { it.toStored() }))
    }

    @Serializable
    private data class StoredRepo(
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
        fun toDomain() = Repo(id, owner, name, description, stars, forks, language, topics, htmlUrl)
    }

    private fun Repo.toStored() = StoredRepo(id, owner, name, description, stars, forks, language, topics, htmlUrl)

    private companion object {
        const val KEY = "favorites_v1"
    }
}
