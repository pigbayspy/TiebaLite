package com.huanchengfly.tieba.post.utils.extension

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.litepal.FluentQuery
import org.litepal.extension.find

inline fun <reified T> FluentQuery.findFlow(): Flow<List<T>> =
    flow {
        emit(
            find<T>()
        )
    }.flowOn(Dispatchers.IO)