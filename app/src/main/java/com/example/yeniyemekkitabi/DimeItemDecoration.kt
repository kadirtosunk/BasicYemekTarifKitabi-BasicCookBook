package com.example.yeniyemekkitabi

import android.content.res.Resources
import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

//Burası da dp'ye göre boşluk vermek için kullanılabilir.

class DimeItemDecoration(private val spaceDp: Int) : RecyclerView.ItemDecoration() {


    private val spacePx = spaceDp
    //val spacingPx = resources.getDimensionPixelSize(
    //    R.dimen.recycler_item_space
    //)
    //binding.listeRecyclerview.addItemDecoration(
    //    VerticalSpaceItemDecoration(spacingPx)
    //)

    //RecyclerView.ItemDecoration px ister, dp veremezsin. bu yüzden piksele eçvrdik

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)

        outRect.left = spacePx
        outRect.right = spacePx
        outRect.top = spacePx

        if (position != parent.adapter!!.itemCount - 1) {
            outRect.bottom = spacePx
        }
    }
}
