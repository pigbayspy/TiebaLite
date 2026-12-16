package io.baidu.tieba.post.utils.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import io.baidu.tieba.post.App
import io.baidu.tieba.post.utils.ColorUtils
import io.baidu.tieba.post.utils.ThemeUtil
import io.baidu.tieba.post.utils.appPreferences

fun Color.darken(i: Float = 0.1F): Color {
    return Color(ColorUtils.getDarkerColor(toArgb(), i))
}

fun Color.calcStatusBarColor(): Color {
    val context = App.INSTANCE
    var darkerStatusBar = true
    val isToolbarPrimaryColor =
        context.appPreferences.toolbarPrimaryColor
    val isDynamicColor = context.appPreferences.useDynamicColorTheme
    if (ThemeUtil.isTranslucentTheme() || !isToolbarPrimaryColor || isDynamicColor) {
        darkerStatusBar = false
    } else if (!context.appPreferences.statusBarDarker) {
        darkerStatusBar = false
    }
    return if (darkerStatusBar) darken() else this
}
