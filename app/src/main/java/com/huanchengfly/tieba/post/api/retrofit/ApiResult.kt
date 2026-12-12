package com.huanchengfly.tieba.post.api.retrofit

import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface ApiResult<Data> {
    data class Success<Data>(val data: Data) : ApiResult<Data>

    data class Failure<Data>(val error: Throwable) : ApiResult<Data>
}

suspend fun <Data> ApiResult<Data>.doIfFailure(action: (Throwable) -> Unit): ApiResult<Data> {
    if (this is ApiResult.Failure) {
        withContext(Dispatchers.Main) {
            action(error)
        }
    }
    return this
}

suspend fun <Data> Deferred<ApiResult<Data>>.doIfSuccess(action: suspend (Data) -> Unit): ApiResult<Data> {
    val apiResult = await()
    if (apiResult is ApiResult.Success) {
        withContext(Dispatchers.Main) {
            action(apiResult.data)
        }
    }
    return apiResult
}

suspend fun <Data> Deferred<ApiResult<Data>>.doIfFailure(action: (Throwable) -> Unit): ApiResult<Data> {
    val apiResult = await()
    if (apiResult is ApiResult.Failure) {
        withContext(Dispatchers.Main) {
            action(apiResult.error)
        }
    }
    return apiResult
}
