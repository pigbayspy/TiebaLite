package io.baidu.tieba.post.utils

import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.annotation.FloatRange

object ColorUtils {
    fun getDarkerColor(@ColorInt color: Int): Int {
        return getDarkerColor(color, 0.1f)
    }

    fun getDarkerColor(@ColorInt color: Int, i: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv) // convert to hsv
        // make darker
        hsv[1] = hsv[1] + i // more saturation
        hsv[2] = hsv[2] - i // less brightness
        return Color.HSVToColor(hsv)
    }

    /**
     * 灰化颜色
     */
    fun grayColor(@ColorInt color: Int, @FloatRange(from = 0.0, to = 1.0) sat: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[1] = hsv[1] - sat
        hsv[2] = hsv[2] - (sat / 3)
        return Color.HSVToColor(hsv)
    }
}
