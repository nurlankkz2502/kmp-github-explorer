package io.github.nurlankkz2502.explorer.feature.favorites

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import io.github.nurlankkz2502.explorer.core.ui.MessageView
import io.github.nurlankkz2502.explorer.core.ui.RepoItem

@Composable
fun FavoritesScreen(component: FavoritesComponent, modifier: Modifier = Modifier) {
    val state by component.state.collectAsState()

    LaunchedEffect(component) {
        component.effects.collect { effect ->
            when (effect) {
                is FavoritesEffect.NavigateToDetails -> component.onOpenDetails(effect.owner, effect.name)
            }
        }
    }

    if (state.items.isEmpty()) {
        MessageView("No favorites yet. Tap ☆ next to a repository to save it.", modifier)
    } else {
        LazyColumn(modifier.fillMaxSize()) {
            items(state.items, key = { it.id }) { repo ->
                RepoItem(
                    repo = repo,
                    isFavorite = true,
                    onClick = { component.accept(FavoritesIntent.OpenRepo(repo)) },
                    onToggleFavorite = { component.accept(FavoritesIntent.Remove(repo)) },
                )
                HorizontalDivider()
            }
        }
    }
}
