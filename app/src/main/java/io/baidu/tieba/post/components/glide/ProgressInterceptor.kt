package io.baidu.tieba.post.components.glide

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

/**
 * 描述:
 *
 * 拦截器
 *
 * @author pigbayspy
 */
class ProgressInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        val body = response.body
        return response.newBuilder().body(ProgressResponseBody(body)).build()
    }
}
