package com.nicodemus.shelf.testing

import com.nicodemus.shelf.core.data.network.OpenLibraryApi
import com.nicodemus.shelf.core.data.network.SearchResponseDto

class FakeOpenLibraryApi : OpenLibraryApi {
    var response = SearchResponseDto()
    var error: Throwable? = null

    override suspend fun search(query: String, page: Int, limit: Int, fields: String): SearchResponseDto {
        error?.let { throw it }
        return response
    }
}
