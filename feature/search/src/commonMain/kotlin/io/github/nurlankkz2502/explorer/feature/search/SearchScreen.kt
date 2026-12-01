package io.github.nurlankkz2502.explorer.feature.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nurlankkz2502.explorer.core.ui.ErrorView
import io.github.nurlankkz2502.explorer.core.ui.LoadingView
import io.github.nurlankkz2502.explorer.core.ui.MessageView
import io.github.nurlankkz2502.explorer.core.ui.RepoItem
import io.github.nurlankkz2502.explorer.core.ui.toMessage
import io.github.nurlankkz2502.explorer.domain.usecase.SearchReposUseCase

@Composable
fun SearchScreen(component: SearchComponent, modifier: Modifier = Modifier) {
    val state by component.state.collectAsState()

    LaunchedEffect(component) {
        component.effects.collect { effect ->
            when (effect) {
                is SearchEffect.NavigateToDetails -> component.onOpenDetails(effect.owner, effect.name)
            }
        }
    }

    Column(modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.query,
            onValueChange = { component.accept(SearchIntent.QueryChanged(it)) },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            placeholder = { Text("Search repositories") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
        )
        when {
            state.isLoading -> LoadingView()
            state.error != null && state.items.isEmpty() -> ErrorView(state.error!!, onRetry = { component.accept(SearchIntent.Retry) })
            state.query.trim().length < SearchReposUseCase.MIN_QUERY_LENGTH -> MessageView("Type at least two characters, e.g. \"kotlin multiplatform\".")
            state.items.isEmpty() -> MessageView("Nothing found.")
            else -> ResultsList(state, component::accept)
        }
    }
}

@Composable
private fun ResultsList(state: SearchState, accept: (SearchIntent) -> Unit) {
    val listState = rememberLazyListState()
    // Request the next page when the user is 5 items away from the end.
    val shouldLoadMore by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= listState.layoutInfo.totalItemsCount - 5
        }
    }
    LaunchedEffect(listState) {
        snapshotFlow { shouldLoadMore }.collect { if (it) accept(SearchIntent.LoadNextPage) }
    }

    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
        items(state.items, key = { it.id }) { repo ->
            RepoItem(
                repo = repo,
                isFavorite = repo.id in state.favoriteIds,
                onClick = { accept(SearchIntent.OpenRepo(repo)) },
                onToggleFavorite = { accept(SearchIntent.ToggleFavorite(repo)) },
            )
            HorizontalDivider()
        }
        if (state.isLoadingMore || state.error != null) {
            item(key = "footer") {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    if (state.isLoadingMore) {
                        CircularProgressIndicator()
                    } else {
                        TextButton(onClick = { accept(SearchIntent.Retry) }) { Text("${state.error?.toMessage()} Retry") }
                    }
                }
            }
        }
    }
}
