package io.baidu.tieba.post.components.glide

import android.util.Log
import okhttp3.MediaType
import okhttp3.ResponseBody
import okio.Buffer
import okio.BufferedSource
import okio.ForwardingSource
import okio.Source
import okio.buffer

/**
 * @author pigbayspy
 */
class ProgressResponseBody(private val responseBody: ResponseBody) : ResponseBody() {
    private var bufferedSource: BufferedSource? = null

    override fun contentType(): MediaType? {
        return responseBody.contentType()
    }

    override fun contentLength(): Long {
        return responseBody.contentLength()
    }

    override fun source(): BufferedSource {
        val buffer = bufferedSource
        if (buffer != null) {
            return buffer
        } else {
            val sourceBuffer = ProgressSource(responseBody.source()).buffer()
            this.bufferedSource = sourceBuffer
            return sourceBuffer
        }
    }

    private inner class ProgressSource(source: Source) : ForwardingSource(source) {
        var totalBytesRead: Long = 0

        override fun read(sink: Buffer, byteCount: Long): Long {
            val bytesRead = super.read(sink, byteCount)
            val fullLength = responseBody.contentLength()
            if (bytesRead == -1L) {
                totalBytesRead = fullLength
            } else {
                totalBytesRead += bytesRead
            }
            val progress = (100f * totalBytesRead / fullLength).toInt()
            Log.d(TAG, "download progress is $progress")
            return bytesRead
        }
    }

    companion object {
        private const val TAG = "XGlide"
    }
}
