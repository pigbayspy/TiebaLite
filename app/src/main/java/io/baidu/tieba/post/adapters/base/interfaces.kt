package io.baidu.tieba.post.adapters.base

import io.baidu.tieba.post.components.MyViewHolder

interface OnItemClickListener<Item> {
    fun onClick(viewHolder: MyViewHolder, item: Item, position: Int)
}

interface OnItemLongClickListener<Item> {
    fun onLongClick(viewHolder: MyViewHolder, item: Item, position: Int): Boolean
}

interface OnItemChildClickListener<Item> {
    fun onItemChildClick(viewHolder: MyViewHolder, item: Item, position: Int)
}