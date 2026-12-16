package io.baidu.tieba.post.models

import io.baidu.tieba.post.toJson

open class BaseBean {
    override fun toString(): String {
        return toJson()
    }
}