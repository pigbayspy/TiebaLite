package io.baidu.tieba.post.utils

import android.content.ClipboardManager
import android.content.Context
import android.os.Build

val Context.clipBoardManager
    get() = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

fun Context.getClipBoardText(): String? {
    val data = clipBoardManager.primaryClip ?: return null
    val item = data.getItemAt(0)
    return item?.text?.toString()
}

fun Context.getClipBoardTimestamp(): Long {
    val clipDescription = clipBoardManager.primaryClipDescription ?: return 0
    // ClipDescription.timestamp 是 API 29 才引入，minSdk 26 下低版本需兜底
    val timestamp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        clipDescription.timestamp
    } else {
        0L
    }
    return timestamp
}
