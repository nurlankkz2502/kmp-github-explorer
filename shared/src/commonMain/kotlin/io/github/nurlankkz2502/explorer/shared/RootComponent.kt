package io.github.nurlankkz2502.explorer.shared

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.value.Value
import io.github.nurlankkz2502.explorer.feature.details.DetailsComponent
import io.github.nurlankkz2502.explorer.feature.favorites.FavoritesComponent
import io.github.nurlankkz2502.explorer.feature.search.SearchComponent
import kotlinx.serialization.Serializable
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.parameter.parametersOf

/**
 * Root navigation. Feature components know nothing about each other: they expose callbacks,
 * and only the root decides where navigation leads.
 */
class RootComponent(componentContext: ComponentContext) : ComponentContext by componentContext, KoinComponent {

    private val navigation = StackNavigation<Config>()

    val stack: Value<ChildStack<Config, Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.Search,
        handleBackButton = true,
        childFactory = ::createChild,
    )

    fun selectTab(tab: Tab) = navigation.bringToFront(if (tab == Tab.Search) Config.Search else Config.Favorites)

    fun onBack() = navigation.pop()

    private fun openDetails(owner: String, name: String) = navigation.pushNew(Config.Details(owner, name))

    private fun createChild(config: Config, context: ComponentContext): Child = when (config) {
        Config.Search -> Child.Search(SearchComponent(context, storeFactory = { get() }, onOpenDetails = ::openDetails))
        Config.Favorites -> Child.Favorites(FavoritesComponent(context, storeFactory = { get() }, onOpenDetails = ::openDetails))
        is Config.Details -> Child.Details(
            DetailsComponent(context, storeFactory = { get { parametersOf(config.owner, config.name) } }, onBack = ::onBack),
        )
    }

    enum class Tab { Search, Favorites }

    sealed interface Child {
        class Search(val component: SearchComponent) : Child
        class Favorites(val component: FavoritesComponent) : Child
        class Details(val component: DetailsComponent) : Child
    }

    @Serializable
    sealed interface Config {
        @Serializable data object Search : Config
        @Serializable data object Favorites : Config
        @Serializable data class Details(val owner: String, val name: String) : Config
    }
}
