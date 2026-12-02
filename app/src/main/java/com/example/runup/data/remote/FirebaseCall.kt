package com.example.runup.data.remote

import com.example.runup.domain.model.AppError
import com.example.runup.domain.model.DataResult
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.cancellation.CancellationException

object FirebaseCall {
    const val DEFAULT_TIMEOUT_MILLIS = 15_000L

    suspend fun <T : Any> execute(
        timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS,
        block: suspend () -> T
    ): DataResult<T> = try {
        val value = withTimeoutOrNull(timeoutMillis) { block() }
        if (value == null) DataResult.Failure(AppError.Timeout) else DataResult.Success(value)
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        DataResult.Failure(FirebaseErrorMapper.map(exception))
    }
}
