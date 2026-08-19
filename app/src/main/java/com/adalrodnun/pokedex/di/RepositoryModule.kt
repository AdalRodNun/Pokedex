package com.adalrodnun.pokedex.di

import com.adalrodnun.pokedex.domain.repository.PokemonRepository
import com.adalrodnun.pokedex.domain.repository.PokemonRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun bindPokemonRepository(impl: PokemonRepositoryImpl): PokemonRepository
}
