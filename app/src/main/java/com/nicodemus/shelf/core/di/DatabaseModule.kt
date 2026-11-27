package com.nicodemus.shelf.core.di

import android.content.Context
import androidx.room.Room
import com.nicodemus.shelf.core.data.database.BookDao
import com.nicodemus.shelf.core.data.database.ShelfDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ShelfDatabase =
        Room.databaseBuilder(context, ShelfDatabase::class.java, "shelf.db").build()

    @Provides
    fun provideBookDao(database: ShelfDatabase): BookDao = database.bookDao()
}
