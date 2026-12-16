package io.baidu.tieba.post.api.retrofit.exception

import io.baidu.tieba.post.App
import io.baidu.tieba.post.R
import io.baidu.tieba.post.api.Error

fun Throwable.getErrorCode(): Int {
    return if (this is TiebaException) {
        code
    } else {
        Error.ERROR_UNKNOWN
    }
}

fun Throwable.getErrorMessage(): String {
    return if (message.isNullOrEmpty()) {
        App.INSTANCE.getString(R.string.error_unknown)
    } else {
        message!!
    }
}