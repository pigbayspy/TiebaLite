package com.huanchengfly.tieba.post.utils

import android.content.Context
import android.content.pm.PackageInfo

val Context.packageInfo: PackageInfo
    get() = packageManager.getPackageInfo(packageName, 0)
