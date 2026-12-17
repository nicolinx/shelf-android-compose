package com.nicodemus.shelf.core.common

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import okio.IOException
import retrofit2.HttpException

sealed interface AppError {
    data object Network : AppError

    data class Server(val code: Int) : AppError

    data object Unknown : AppError
}

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>

    data class Failure(val error: AppError) : AppResult<Nothing>
}

class AppException(val error: AppError) : Exception()

fun Throwable.toAppError(): AppError = (this as? AppException)?.error ?: AppError.Unknown

suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (ignored: IOException) {
    AppResult.Failure(AppError.Network)
} catch (e: HttpException) {
    AppResult.Failure(AppError.Server(e.code()))
} catch (ignored: SerializationException) {
    AppResult.Failure(AppError.Unknown)
}
