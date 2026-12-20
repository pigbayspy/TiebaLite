package io.baidu.tieba.post.components

import io.baidu.tieba.post.api.retrofit.exception.TiebaException

/**
 * 上传图片异常类
 */
class UploadPictureFailedException(
    override val code: Int = -1,
    override val message: String = "上传图片失败",
) : TiebaException(message)
