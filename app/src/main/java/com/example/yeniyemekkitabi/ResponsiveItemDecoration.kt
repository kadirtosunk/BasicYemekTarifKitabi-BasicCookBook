package com.example.yeniyemekkitabi


import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class ResponsiveSpaceItemDecoration(private val parent: RecyclerView) : RecyclerView.ItemDecoration() {

    private val spacing: Int
        get() {
            // Örneğin ekran yüksekliğinin %2'si kadar boşluk
            return (parent.resources.displayMetrics.heightPixels * 0.02).toInt()
        }
//Ekran boyutuna göre otomatik hesaplanır.
//İlk ve son item’lar üst/alt boşluğu korur.
//Tüm item’lar için sol-sağ boşluk eşit.
//fragment'ta kullanımı:binding.listeRecyclerview.addItemDecoration(ResponsiveSpaceItemDecoration(binding.listeRecyclerview))
//get() ne alaka: Bu, Kotlin’de custom getter’dır. spacing değişkenine her erişildiğinde get() içindeki kod çalışır ve değeri döner. Yani spacing sabit bir değer değil, her seferinde ekran yüksekliğine göre hesaplanıyor.

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        val itemCount = parent.adapter?.itemCount ?: 0

        // Üst boşluk sadece ilk item için
        if (position == 0) {
            outRect.top = spacing
        } else {
            outRect.top = spacing / 2
        }

        // Alt boşluk sadece son item için
        if (position == itemCount - 1) {
            outRect.bottom = spacing
        } else {
            outRect.bottom = spacing / 2
        }

        // Sol ve sağ boşluk tüm itemler için
        outRect.left = spacing
        outRect.right = spacing
    }
}