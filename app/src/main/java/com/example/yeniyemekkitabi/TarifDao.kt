package com.example.yeniyemekkitabi

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable


    @Dao
    interface TarifDao {

        @Query("SELECT * FROM Tarif")
        fun getAll() : Flowable<List<Tarif>>
        //fun getAll ismini biz verdik. Bize Tarif Listesi döndürcek. List arraylist'in arayüzüdür yani normal liste.


        //alttaki asıl olay biz navgraphda argüman eklemiştik. id'yi de yollica diye. onu yapabilmek için id'ye göre de query(filtreleme kodu) yapıyoruz.
        //id = :id burdaki :id ne verilirse demek. bize bi id verilcek bu da ona göre filtreleyip bize vercek.
        //Bu id'yi de aşağıdaki fonk vercek. o fonk'da bu sefer tarif listesi değil bir adet Tarif dödürür. yani köfte tarifi, patatesli yumurta tarifi vs arasından id'sine göre bi tarifi döndürcek. mesela id=4 aldıysa fonk bize köfte tarifini döndürek gibi
        //üstteki tarif listesi de bize bütün tarifleri döndürüyo. patatesli yumurta, köfte, barbunya, pilav vs. Bunları liste yapıyo
        @Query("SELECT * FROM Tarif WHERE id = :id") //1-yz.cevap--> :id deömek alttaki fonksiyondaki id parametresini sorguya koy
        fun findById(id: Int) : Flowable<Tarif>
        //:id -> fonksiyondaki id parametresine karşılık gelen yer. id(veritabanındaki kolon adı)= :id(fonk'dan gelen parametre)
        //Veritabanındaki id kolonunu, fonk'dan gelen id değere eşitle. Ve böylece seçtiğin bir id değerini alır. : -> SQL'de paramtre bağlama işareti  :parametreAdi -> yanına ise parametre adı verilir


        @Insert
        fun insert(tarif: Tarif): Completable //bir tarif objesi verilcek ve bunu insert edicem eklicem demek.

        @Delete
        fun delete(tarif: Tarif) : Completable //bana bir tarif objesi verilcek ve bunu silicem
}