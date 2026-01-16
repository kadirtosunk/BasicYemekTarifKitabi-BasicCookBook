package com.example.yeniyemekkitabi

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class EkranOlcekliVerticalSpaceItemDecoration(parent: RecyclerView) : RecyclerView.ItemDecoration() {

    private val verticalSpaceHeight: Int

    init { //Kotlin’de init bloğu, bir sınıfın constructor çalıştıktan hemen sonra otomatik olarak çalışan koddur. Yani sınıfın nesnesi oluşturulduğunda yapılmasını istediğin başlatma işlemlerini buraya koyarsın.
        // Ekran yüksekliğinin %2'si kadar boşluk
        verticalSpaceHeight = (parent.resources.displayMetrics.heightPixels * 0.02).toInt() //0.02:ekranın %2'si kadar boşluk
        //parent.resources.displayMetrics.heightPixels: telefon ekranının piksel cinsinden yüksekliği
        //piksel değerini tam sayı yapıyor
    }

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        if (position != parent.adapter!!.itemCount - 1) {
            outRect.bottom = verticalSpaceHeight
        }
        outRect.left = verticalSpaceHeight
        outRect.right = verticalSpaceHeight
        outRect.top = verticalSpaceHeight
    }
}