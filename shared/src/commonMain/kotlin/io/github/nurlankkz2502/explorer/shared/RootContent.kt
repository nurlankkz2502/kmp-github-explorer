package io.github.nurlankkz2502.explorer.shared

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import io.github.nurlankkz2502.explorer.core.ui.AppTheme
import io.github.nurlankkz2502.explorer.feature.details.DetailsScreen
import io.github.nurlankkz2502.explorer.feature.favorites.FavoritesScreen
import io.github.nurlankkz2502.explorer.feature.search.SearchScreen
import io.github.nurlankkz2502.explorer.shared.RootComponent.Child
import io.github.nurlankkz2502.explorer.shared.RootComponent.Tab

@Composable
fun RootContent(component: RootComponent, modifier: Modifier = Modifier) {
    AppTheme {
        val stack by component.stack.subscribeAsState()
        val active = stack.active.instance
        Scaffold(
            modifier = modifier,
            bottomBar = {
                if (active !is Child.Details) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = active is Child.Search,
                            onClick = { component.selectTab(Tab.Search) },
                            icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            label = { Text("Search") },
                        )
                        NavigationBarItem(
                            selected = active is Child.Favorites,
                            onClick = { component.selectTab(Tab.Favorites) },
                            icon = { Icon(Icons.Filled.Star, contentDescription = null) },
                            label = { Text("Favorites") },
                        )
                    }
                }
            },
        ) { padding ->
            Children(stack = component.stack, modifier = Modifier.padding(padding), animation = stackAnimation(slide())) {
                when (val child = it.instance) {
                    is Child.Search -> SearchScreen(child.component)
                    is Child.Favorites -> FavoritesScreen(child.component)
                    is Child.Details -> DetailsScreen(child.component)
                }
            }
        }
    }
}
