package com.huanchengfly.tieba.post.utils.extension

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

fun Color.toHexString(): String {
    return "#${Integer.toHexString(toArgb()).substring(2)}"
}

/** Format an ARGB color int as "#aarrggbb". */
fun Int.toArgbHexString(): String {
    return "#%08x".format(this)
}

/** Format a Compose [Color] as "#aarrggbb". */
fun Color.toArgbHexString(): String {
    return toArgb().toArgbHexString()
}