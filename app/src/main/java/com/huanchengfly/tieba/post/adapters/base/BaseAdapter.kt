package com.huanchengfly.tieba.post.adapters.base

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.huanchengfly.tieba.post.components.MyViewHolder

abstract class BaseAdapter<Item>(
    val context: Context,
    items: List<Item>? = null
) : RecyclerView.Adapter<MyViewHolder>() {
    private var itemList: MutableList<Item> = (items ?: emptyList()).toMutableList()

    var onItemClickListener: OnItemClickListener<Item>? = null
        private set

    var onItemLongClickListener: OnItemLongClickListener<Item>? = null
        private set

    val onItemChildClickListeners: MutableMap<Int, OnItemChildClickListener<Item>?> = mutableMapOf()

    val headers: MutableList<Layout> = mutableListOf()

    val footers: MutableList<View> = mutableListOf()

    open fun setOnItemClickListener(listener: ((viewHolder: MyViewHolder, item: Item, position: Int) -> Unit)?) {
        onItemClickListener = object : OnItemClickListener<Item> {
            override fun onClick(viewHolder: MyViewHolder, item: Item, position: Int) {
                if (listener != null) {
                    listener(viewHolder, item, position)
                }
            }
        }
    }

    override fun getItemCount(): Int = headers.size + getDataSize() + footers.size

    protected fun isHeaderPosition(position: Int): Boolean = position < headers.size

    protected fun isItemPosition(position: Int): Boolean =
        position >= headers.size && position < headers.size + getDataSize()

    protected fun isFooterPosition(position: Int): Boolean =
        position >= headers.size + getDataSize()

    protected fun getHeaderPosition(position: Int): Int = position

    protected fun getItemPosition(position: Int): Int = position - headers.size

    protected fun getFooterPosition(position: Int): Int = position - headers.size - getDataSize()

    protected fun getAdapterPosition(itemPosition: Int): Int = itemPosition + headers.size

    final override fun getItemViewType(position: Int): Int {
        return when {
            isHeaderPosition(position) -> {
                ITEM_TYPE_HEADER - getHeaderPosition(position)
            }
            isFooterPosition(position) -> {
                ITEM_TYPE_FOOTER + getFooterPosition(position)
            }
            else -> {
                getViewType(getItemPosition(position), getItem(getItemPosition(position)))
            }
        }
    }

    final override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return if (viewType <= ITEM_TYPE_HEADER) {
            val headerLayout = headers[ITEM_TYPE_HEADER - viewType]
            if (headerLayout.layoutRes != -1) {
                MyViewHolder(context, headerLayout.layoutRes, parent).apply {
                    headerLayout.viewInitializer?.invoke(itemView)
                }
            } else if (headerLayout.view != null) {
                MyViewHolder(headerLayout.view)
            } else {
                throw IllegalArgumentException("Layout is empty!")
            }
        } else if (viewType >= ITEM_TYPE_FOOTER) {
            MyViewHolder(footers[viewType - ITEM_TYPE_FOOTER])
        } else {
            MyViewHolder(context, getItemLayoutId(viewType), parent)
        }
    }

    protected abstract fun getViewType(
        position: Int,
        item: Item
    ): Int

    protected abstract fun getItemLayoutId(
        itemType: Int
    ): Int

    fun getItem(position: Int): Item = itemList[position]

    fun getDataSize() = itemList.size

    fun setData(items: List<Item>?) {
        itemList.clear()
        itemList.addAll(items ?: emptyList())
        notifyDataSetChanged()
    }

    open fun remove(position: Int) {
        if (position < getDataSize() && position >= 0) {
            itemList.removeAt(position)
            notifyItemRemoved(getAdapterPosition(position))
            if (position != getDataSize()) {
                notifyItemRangeChanged(getAdapterPosition(position), getDataSize() - position)
            }
        }
    }

    open fun insert(items: List<Item>, position: Int) {
        if (position <= getDataSize() && position >= 0) {
            val oldDataSize = getDataSize()
            itemList.addAll(position, items)
            notifyItemRangeInserted(getAdapterPosition(position), items.size)
            notifyItemRangeChanged(getAdapterPosition(position), getDataSize() - position)
            notifyItemChanged(getAdapterPosition(oldDataSize - 1))
        }
    }

    open fun insert(items: List<Item>) {
        this.insert(items, getDataSize())
    }

    class Layout(
        val layoutRes: Int = -1,
        val view: View? = null,
        val viewInitializer: (View.() -> Unit)? = null
    )
}
