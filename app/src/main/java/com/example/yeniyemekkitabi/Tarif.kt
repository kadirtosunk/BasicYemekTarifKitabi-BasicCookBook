package com.example.yeniyemekkitabi

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Tarif (
    @ColumnInfo(name="isim") //name yazan kısım kolonun ismi
    var isim: String,

    @ColumnInfo(name="malzeme")
    var malzeme: String,

    @ColumnInfo(name="gorsel")
    var gorsel: ByteArray,

    @ColumnInfo(name="aci")
    var aci: String

    ){          //2-id'yi default primary consturctora koymadı hoca çünkü. Tarif modelinden bir obje oluştururken id vermek istemiyorum, bana hazır oluşturulsun istiyorum. O yüzden
        //bir body oluşturup oraya koyalım. ve autogenerate ile de sen kendin oluştur dedik ve var id=0 ile default id'yi de 0 verdik
        @PrimaryKey(autoGenerate = true)
        var id=0



}