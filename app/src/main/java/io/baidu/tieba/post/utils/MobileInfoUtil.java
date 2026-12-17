package io.baidu.tieba.post.utils;

import android.content.Context;

public class MobileInfoUtil {
    public static final String DEFAULT_IMEI = "000000000000000";

    /**
     * 系统自 Android 10 起禁止普通应用读取 IMEI，且项目未申请 READ_PHONE_STATE，
     * 该值在所有设备上恒为默认值，直接返回常量以删除 IMEI 死代码。
     */
    public static String getIMEI(Context context) {
        return DEFAULT_IMEI;
    }
}
