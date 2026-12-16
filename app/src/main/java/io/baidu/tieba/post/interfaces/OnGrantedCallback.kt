package io.baidu.tieba.post.interfaces

fun interface OnGrantedCallback {
    fun onGranted(isForever: Boolean)
}
