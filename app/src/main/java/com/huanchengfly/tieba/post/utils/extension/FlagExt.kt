package com.huanchengfly.tieba.post.utils.extension

/**
 * 添加flag
 */
fun Int.addFlag(flag: Int): Int {
    return this or flag
}
