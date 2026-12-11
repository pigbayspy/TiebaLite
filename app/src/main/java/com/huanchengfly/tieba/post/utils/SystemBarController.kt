package com.huanchengfly.tieba.post.utils

import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * 系统栏「外观 / 显隐」统一控制（基于 WindowInsetsControllerCompat）。
 *
 * 目标运行环境为 Android 15+（edge-to-edge 强制、系统栏透明），因此不再设置系统栏颜色，
 * 状态栏/导航栏的背景色由页面内容绘制（标题栏背景延伸到状态栏区域）。
 * 布局留白（inset）由 Compose WindowInsets / View 的 WindowInsetsCompat 负责，不在此处。
 */

/** 设置系统栏图标的明暗（true = 深色图标，适用于浅色背景）。 */
fun Activity.applySystemBarStyle(darkStatusIcons: Boolean, darkNavIcons: Boolean) {
    WindowCompat.getInsetsController(window, window.decorView).apply {
        isAppearanceLightStatusBars = darkStatusIcons
        isAppearanceLightNavigationBars = darkNavIcons
    }
}

/** 隐藏/显示系统栏（全屏看图、视频全屏等场景）。隐藏后支持从边缘滑动临时唤出。 */
fun Activity.setSystemBarsHidden(hidden: Boolean) {
    WindowCompat.getInsetsController(window, window.decorView).apply {
        if (hidden) {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
