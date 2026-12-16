package io.baidu.tieba.post.api.models

import io.baidu.tieba.post.utils.GsonUtil

data class CollectDataBean(
    val pid: String,
    val tid: String,
    val status: String,
    val type: String? = null
) {
    override fun toString(): String {
        return GsonUtil.getGson().toJson(this)
    }
}