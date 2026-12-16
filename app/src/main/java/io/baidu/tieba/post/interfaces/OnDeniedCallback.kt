package io.baidu.tieba.post.interfaces

fun interface OnDeniedCallback {
    fun onDenied(isForever: Boolean)
}
