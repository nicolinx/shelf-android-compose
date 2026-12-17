package com.nicodemus.shelf.testing

import com.nicodemus.shelf.core.data.network.AuthorDto
import com.nicodemus.shelf.core.data.network.OpenLibraryApi
import com.nicodemus.shelf.core.data.network.SearchResponseDto
import com.nicodemus.shelf.core.data.network.WorkDto

class FakeOpenLibraryApi : OpenLibraryApi {
    var response = SearchResponseDto()
    var pages = mutableMapOf<Int, SearchResponseDto>()
    var searchRequests = mutableListOf<Pair<Int, Int>>()
    var error: Throwable? = null

    var work = WorkDto(key = "/works/OL1W", title = "Title")
    var author = AuthorDto(name = "Author")
    var authorError: Throwable? = null

    override suspend fun search(query: String, page: Int, limit: Int, fields: String): SearchResponseDto {
        searchRequests += page to limit
        error?.let { throw it }
        return pages[page] ?: response
    }

    override suspend fun getWork(id: String): WorkDto {
        error?.let { throw it }
        return work
    }

    override suspend fun getAuthor(id: String): AuthorDto {
        authorError?.let { throw it }
        return author
    }
}
