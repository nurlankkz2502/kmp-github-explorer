package io.github.nurlankkz2502.explorer.data.di

import com.russhwolf.settings.Settings
import io.github.nurlankkz2502.explorer.core.common.DefaultDispatchersProvider
import io.github.nurlankkz2502.explorer.core.common.DispatchersProvider
import io.github.nurlankkz2502.explorer.core.network.HttpClientFactory
import io.github.nurlankkz2502.explorer.data.local.FavoritesStorage
import io.github.nurlankkz2502.explorer.data.remote.GitHubApi
import io.github.nurlankkz2502.explorer.data.repository.FavoritesRepositoryImpl
import io.github.nurlankkz2502.explorer.data.repository.RepoRepositoryImpl
import io.github.nurlankkz2502.explorer.domain.repository.FavoritesRepository
import io.github.nurlankkz2502.explorer.domain.repository.RepoRepository
import org.koin.dsl.module

val dataModule = module {
    single<DispatchersProvider> { DefaultDispatchersProvider }
    single { HttpClientFactory.create(GitHubApi.BASE_URL) }
    single { GitHubApi(get()) }
    single<RepoRepository> { RepoRepositoryImpl(get(), get()) }
    single { FavoritesStorage(Settings(), HttpClientFactory.json) }
    single<FavoritesRepository> { FavoritesRepositoryImpl(get()) }
}
