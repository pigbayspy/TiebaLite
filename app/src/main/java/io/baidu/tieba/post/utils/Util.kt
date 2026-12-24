package io.baidu.tieba.post.utils

import android.app.Activity
import android.content.Context
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes

import io.baidu.tieba.post.utils.ColorUtils.grayColor

import java.util.Calendar

object Util {
    const val TAG: String = "Util"

    @ColorInt
    fun getIconColorByLevel(levelStr: String?): Int {
        @ColorInt var color = -0x48434a
        if (levelStr == null) {
            return color
        }
        color = when (levelStr) {
            "1", "2", "3" -> -0xd04155
            "4", "5", "6", "7", "8", "9" -> -0xc55817
            "10", "11", "12", "13", "14", "15" -> -0x5eda
            "16", "17", "18" -> -0x63e7
            else -> color
        }
        return grayColor(color, 0.2f)
    }

    @ColorInt
    fun getColorByAttr(context: Context, @AttrRes attr: Int, @ColorRes defaultColor: Int): Int {
        val attrs = intArrayOf(attr)
        val typedArray = context.obtainStyledAttributes(attrs)
        val color = typedArray.getColor(0,
            context.resources.getColor(defaultColor))
        typedArray.recycle()
        return color
    }

    fun canLoadImage(context: Context?): Boolean {
        if (context is Activity) {
            return !context.isDestroyed
        }
        return context != null
    }

    fun getTimeInMillis(timeStr: String): Long {
        return time2Calendar(timeStr).getTimeInMillis()
    }

    fun time2Calendar(timeStr: String): Calendar {
        val time: Array<String> =
            timeStr.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        var hour = 0
        var minute = 0
        var second = 0
        if (time.size >= 2) {
            hour = time[0].toInt()
            minute = time[1].toInt()
            if (time.size >= 3) {
                second = time[2].toInt()
            }
        }
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        calendar.set(Calendar.SECOND, second)
        return calendar
    }
}
