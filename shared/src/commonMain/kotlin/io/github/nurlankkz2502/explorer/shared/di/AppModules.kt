package io.github.nurlankkz2502.explorer.shared.di

import io.github.nurlankkz2502.explorer.core.common.DispatchersProvider
import io.github.nurlankkz2502.explorer.data.di.dataModule
import io.github.nurlankkz2502.explorer.domain.usecase.GetRepoDetailsUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.ObserveFavoritesUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.SearchReposUseCase
import io.github.nurlankkz2502.explorer.domain.usecase.ToggleFavoriteUseCase
import io.github.nurlankkz2502.explorer.feature.details.DetailsStore
import io.github.nurlankkz2502.explorer.feature.favorites.FavoritesStore
import io.github.nurlankkz2502.explorer.feature.search.SearchStore
import org.koin.core.context.startKoin
import org.koin.dsl.module

private val domainModule = module {
    factory { SearchReposUseCase(get()) }
    factory { GetRepoDetailsUseCase(get()) }
    factory { ObserveFavoritesUseCase(get()) }
    factory { ToggleFavoriteUseCase(get()) }
}

// Stores are factories: each screen instance gets its own, retained by Decompose's InstanceKeeper.
private val storeModule = module {
    factory { SearchStore(get(), get(), get(), get<DispatchersProvider>().main) }
    factory { FavoritesStore(get(), get(), get<DispatchersProvider>().main) }
    factory { (owner: String, name: String) -> DetailsStore(owner, name, get(), get(), get(), get<DispatchersProvider>().main) }
}

fun initKoin() {
    startKoin { modules(dataModule, domainModule, storeModule) }
}
