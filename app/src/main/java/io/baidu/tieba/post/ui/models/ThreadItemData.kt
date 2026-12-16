package io.baidu.tieba.post.ui.models

import androidx.compose.runtime.Immutable
import io.baidu.tieba.post.App
import io.baidu.tieba.post.api.models.protos.ThreadInfo
import io.baidu.tieba.post.api.models.protos.personalized.ThreadPersonalized
import io.baidu.tieba.post.arch.ImmutableHolder
import io.baidu.tieba.post.utils.BlockManager.shouldBlock
import io.baidu.tieba.post.utils.appPreferences
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Immutable
data class ThreadItemData(
    val thread: ImmutableHolder<ThreadInfo>,
    val blocked: Boolean = thread.get { shouldBlock() },
    val personalized: ImmutableHolder<ThreadPersonalized>? = null,
    val hidden: Boolean = blocked && App.INSTANCE.appPreferences.hideBlockedContent,
)

fun List<ThreadItemData>.distinctById(): ImmutableList<ThreadItemData> {
    return distinctBy {
        it.thread.get {
            id
        }
    }.toImmutableList()
}