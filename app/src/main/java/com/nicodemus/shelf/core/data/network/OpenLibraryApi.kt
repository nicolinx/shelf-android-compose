package com.nicodemus.shelf.core.data.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun search(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("fields") fields: String = "key,title,author_name,cover_i"
    ): SearchResponseDto

    @GET("works/{id}.json")
    suspend fun getWork(@Path("id") id: String): WorkDto

    @GET("authors/{id}.json")
    suspend fun getAuthor(@Path("id") id: String): AuthorDto
}
