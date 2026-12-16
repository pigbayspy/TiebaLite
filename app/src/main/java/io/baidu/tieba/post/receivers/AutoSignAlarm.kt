package io.baidu.tieba.post.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.baidu.tieba.post.utils.TiebaUtil

class AutoSignAlarm : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        runCatching {
            TiebaUtil.startSign(context)
        }
        // Reschedule for next day since setExact works as one-shot
        TiebaUtil.initAutoSign(context)
    }

    companion object {
        const val TAG: String = "AutoSignAlarm"
    }
}
