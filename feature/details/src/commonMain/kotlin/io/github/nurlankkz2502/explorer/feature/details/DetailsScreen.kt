package io.github.nurlankkz2502.explorer.feature.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import io.github.nurlankkz2502.explorer.core.ui.ErrorView
import io.github.nurlankkz2502.explorer.core.ui.LoadingView
import io.github.nurlankkz2502.explorer.core.ui.compact
import io.github.nurlankkz2502.explorer.domain.model.Repo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(component: DetailsComponent, modifier: Modifier = Modifier) {
    val state by component.state.collectAsState()

    LaunchedEffect(component) {
        component.effects.collect { effect ->
            when (effect) {
                DetailsEffect.NavigateBack -> component.onBack()
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(state.name) },
                navigationIcon = {
                    IconButton(onClick = { component.accept(DetailsIntent.Back) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.repo != null) {
                        IconButton(onClick = { component.accept(DetailsIntent.ToggleFavorite) }) {
                            Icon(
                                if (state.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = if (state.isFavorite) "Remove from favorites" else "Add to favorites",
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        val repo = state.repo
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding))
            state.error != null -> ErrorView(state.error!!, onRetry = { component.accept(DetailsIntent.Retry) }, Modifier.padding(padding))
            repo != null -> RepoDetails(repo, Modifier.padding(padding))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepoDetails(repo: Repo, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(repo.fullName, style = MaterialTheme.typography.headlineSmall)
        repo.description?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Stat("Stars", repo.stars.compact())
            Stat("Forks", repo.forks.compact())
            repo.language?.let { Stat("Language", it) }
        }
        if (repo.topics.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repo.topics.forEach { AssistChip(onClick = {}, label = { Text(it) }) }
            }
        }
        Button(onClick = { uriHandler.openUri(repo.htmlUrl) }, modifier = Modifier.fillMaxWidth()) {
            Text("Open on GitHub")
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
