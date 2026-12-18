package com.nicodemus.shelf.core.di

import com.nicodemus.shelf.data.BookRepository
import com.nicodemus.shelf.data.DataStoreSettingsRepository
import com.nicodemus.shelf.data.OfflineFirstBookRepository
import com.nicodemus.shelf.data.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun bindBookRepository(impl: OfflineFirstBookRepository): BookRepository

    @Binds
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository
}
