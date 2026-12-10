package com.nicodemus.shelf.core.data.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class WorkDto(
    val key: String,
    val title: String,
    // Open Library sends either a plain string or {"type": ..., "value": ...}.
    val description: JsonElement? = null,
    val covers: List<Int>? = null,
    val authors: List<AuthorRoleDto>? = null

)

@Serializable
data class AuthorRoleDto(val author: AuthorKeyDto? = null)

@Serializable
data class AuthorKeyDto(val key: String)

@Serializable
data class AuthorDto(val name: String)
