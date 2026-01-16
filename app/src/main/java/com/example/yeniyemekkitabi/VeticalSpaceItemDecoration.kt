package com.example.yeniyemekkitabi

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.*

class VerticalSpaceItemDecoration(private val verticalSpaceHeight:Int):
    ItemDecoration() {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: State
    ) {
        val position = parent.getChildAdapterPosition(view)
        if (position != parent.adapter!!.itemCount - 1) {
            outRect.bottom = verticalSpaceHeight
        }
        outRect.left=verticalSpaceHeight
        outRect.right=verticalSpaceHeight
        outRect.top=verticalSpaceHeight

    }
}