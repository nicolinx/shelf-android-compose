package com.nicodemus.shelf

import android.app.Application
import com.nicodemus.shelf.core.common.IoDispatcher
import com.nicodemus.shelf.data.BookRepository
import com.nicodemus.shelf.data.seedIfEmpty
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class ShelfApp : Application() {
    @Inject
    lateinit var bookRepository: BookRepository

    @Inject
    @IoDispatcher
    lateinit var ioDispatcher: CoroutineDispatcher

    override fun onCreate() {
        super.onCreate()

        CoroutineScope(SupervisorJob() + ioDispatcher).launch {
            bookRepository.seedIfEmpty()
        }
    }
}
