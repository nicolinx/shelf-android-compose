package com.nicodemus.shelf.core.data.network

import com.nicodemus.shelf.core.model.BookDetail
import com.nicodemus.shelf.core.model.BookSummary
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

private const val WORK_KEY_PREFIX = "/works/"
private const val UNKNOWN_AUTHOR = "Unknown author"

fun BookDto.toDomain(): BookSummary = BookSummary(
    id = key.removePrefix(WORK_KEY_PREFIX),
    title = title,
    author = authorNames?.firstOrNull() ?: UNKNOWN_AUTHOR,
    coverId = coverId
)

private const val AUTHOR_KEY_PREFIX = "/authors/"

fun WorkDto.toDomain(authorName: String?): BookDetail = BookDetail(
    id = key.removePrefix(WORK_KEY_PREFIX),
    title = title,
    author = authorName ?: UNKNOWN_AUTHOR,
    description = description.asText()?.trim()?.takeIf { it.isNotEmpty() },
    coverId = covers?.firstOrNull { it > 0 }
)

fun WorkDto.firstAuthorId(): String? = authors
    ?.firstNotNullOfOrNull { it.author?.key }
    ?.removePrefix(AUTHOR_KEY_PREFIX)

private fun JsonElement?.asText(): String? = when (this) {
    is JsonPrimitive -> contentOrNull
    is JsonObject -> get("value")?.jsonPrimitive?.contentOrNull
    else -> null
}
