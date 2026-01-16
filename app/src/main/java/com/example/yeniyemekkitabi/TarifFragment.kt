package com.example.yeniyemekkitabi

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.Navigation
import androidx.room.Room
import com.example.yeniyemekkitabi.databinding.FragmentListeBinding
import com.example.yeniyemekkitabi.databinding.FragmentTarifBinding
import com.google.android.material.snackbar.Snackbar
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.text.insert
import androidx.core.widget.doOnTextChanged
import java.util.Locale


class TarifFragment : Fragment() {
    private var _binding: FragmentTarifBinding? = null


    private val binding get() = _binding!!

    private var secilenAci: String? = null
    private var secilenGorsel: Uri? = null
    private var secilenBitMap: Bitmap? = null
    private lateinit var db: TarifDatabase
    private lateinit var tarifDao: TarifDao
    private val mDisposable = CompositeDisposable()
    private var secilenTarif: Tarif? = null
    private lateinit var permissionLauncher: ActivityResultLauncher<String>
    private lateinit var activityResultLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = Room.databaseBuilder(requireContext(), TarifDatabase::class.java, "Tarifler").build()
        tarifDao = db.tarifDao()

        registerLauncher()

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentTarifBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.imageView.setOnClickListener { gorselSec(it) }
        binding.kaydet.setOnClickListener { kaydet(it) }
        binding.sil.setOnClickListener { sil(it) }

        arguments?.let {
            val bilgi= TarifFragmentArgs.Companion.fromBundle(it).bilgi

            if(bilgi=="yeni"){
                secilenTarif = null
                binding.sil.isEnabled=false
                binding.kaydet.isEnabled = false



                binding.isimText.setText("")
                binding.malzemeText.setText("")

                binding.aciText.doOnTextChanged { text, _, _, _ ->  //Textwatcher anonymous classının bir extension functionudur. Yani bu sınıfa aciText'i eklemiş gibi davranır. ve kullanır
                    binding.kaydet.isEnabled = text.toString().trim().lowercase(Locale("tr", "TR")) in listOf(
                        "aci","acı","aci degil",  "acı degil", "aci degıl", "acı degıl"
                    )
                }




            }else{
                binding.kaydet.isEnabled=false
                binding.sil.isEnabled=true
                val id= TarifFragmentArgs.fromBundle(it).id
                mDisposable.add(
                    tarifDao.findById(id)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(this::handleResponse)
                )
            }
        }

    }


    fun kaydet(view: View) {
        val isim = binding.isimText.text.toString()
        val malzeme = binding.malzemeText.text.toString()

        //kaydedilen her Item için aciText'e büyük  harfle acı olup olmadığı kullanıcı tarafından girilirse otomatik olarak text'te "aci" veya "aci degil" haline dönüşüp o şekilde kalması için yazdım.
        val aciFirst = binding.aciText.text.toString()
        val aciSon= aciFirst.trim().lowercase(Locale.ROOT).replace('ı','i')
        val standartAci = when ( aciSon) {
            "aci", "acı" -> "aci"
            "aci degil" , "acı degil" ->"aci degil"
                else -> null

        }
        if(standartAci== null){
            Toast.makeText(requireContext(),"Lütfen 'Aci' veya 'Aci Degil' giriniz", Toast.LENGTH_LONG).show()

        }
        binding.aciText.setText(standartAci)
        secilenAci = standartAci


        if (secilenBitMap != null) {
            val kucukBitMap = kucukBitMapOlustur(secilenBitMap!!,300)
            val outPutStream = ByteArrayOutputStream()
            kucukBitMap.compress(Bitmap.CompressFormat.PNG,50,outPutStream)
            val byteDizisi = outPutStream.toByteArray()

            val tarif= Tarif(isim,malzeme,byteDizisi,secilenAci!!)

            mDisposable.add(tarifDao.insert(tarif)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(this :: handleResponseForInsert)
            )
        }else{
            Toast.makeText(requireContext(),"Lütfen görsel seç!",Toast.LENGTH_LONG).show()

        }
    }

    fun handleResponseForInsert(){
        val action = TarifFragmentDirections.actionTarifFragmentToListeFragment()
        Navigation.findNavController(requireView()).navigate(action)
    }

    fun sil(view: View){
        if(secilenTarif!=null){
            mDisposable.add(
                tarifDao.delete(tarif = secilenTarif!!) //tarif = yazmasak da çalışır. gösterim şekli bu.
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(this::handleResponseForInsert)
            )

        }
        //yukarıdaki eğer secilen tarif null değilse'nin temiz alternatifi. secilenTarif? --> null değilse , let--> çalıştır , {tarif-> ..} --> secilenTarif değerini bu değişkene ata.
        /*secilenTarif?.let { tarif ->
            mDisposable.add(
                tarifDao.delete(tarif)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(this::handleResponseForInsert)
            )
        }*/
    }

    fun handleResponse(tarif: Tarif){
        val bitmap = BitmapFactory.decodeByteArray(tarif.gorsel,0,tarif.gorsel.size)
        binding.imageView.setImageBitmap(bitmap)
        binding.isimText.setText(tarif.isim)
        binding.malzemeText.setText(tarif.malzeme)
        binding.aciText.setText(tarif.aci)
        secilenTarif = tarif

    }

    fun gorselSec(view: View) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.READ_MEDIA_IMAGES
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                //izin verilmemiş, izin istememiz gerekiyor.
                if (ActivityCompat.shouldShowRequestPermissionRationale(
                        requireActivity(),
                        Manifest.permission.READ_MEDIA_IMAGES
                    )
                ) {
                    //TRUE DÖNERSE. snackabr göstermemiz lazım, kullanıcıdan neden izin istediğimizi bir kez daha söyleyerek izin istememiz lazım
                    Snackbar.make(
                        view,
                        "Galeriye ulaşıp görsel seçmemiz lazım!",
                        Snackbar.LENGTH_INDEFINITE
                    ).setAction(
                        "İzin Ver",
                        View.OnClickListener {
                            //izin isteyeceğiz
                            permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                        }

                    ).show()
                } else {
                    permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
                }
            } else {
                val intentToGallery =
                    Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                activityResultLauncher.launch(intentToGallery)
            }

        } else {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(
                        requireActivity(),
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    )
                ) {
                    Snackbar.make(
                        view,
                        "Galeriye ulaşıp görsel seçmemiz lazım!",
                        Snackbar.LENGTH_INDEFINITE
                    ).setAction(
                        "İzin Ver",
                        View.OnClickListener {
                            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                        }

                    ).show()
                } else {
                    permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                }
            } else {
                val intentToGallery =
                    Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                activityResultLauncher.launch(intentToGallery)
            }

        }


    }

    private fun registerLauncher(){ //  İzin istemek için tanımladığımız launcherları burada ekleyelim.
        permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()){ result ->
            if(result){
                //izin verildi
                //galeriye gidebiliriz
                val intentToGallery = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                activityResultLauncher.launch(intentToGallery)
                //bu iki satır hem intenti yapıyo ve geri dönüşünde StartActivityForResult() ile aktiviteyi başlatıyo ancak geri dönüşünde gelen şeyi activityResultLauncher'daki yaptıklarımızla ele alıyo

            } else{
                //izin verilmedi
                Toast.makeText(requireContext(),"izin verilmedi!", Toast.LENGTH_LONG).show()
            }
            // virgüle basıp ikinci parametreye bastığımızda bize ActivityResultCallback diye bir interface parametresi kullanmamızı söylüyor ve bunun booelan döndüğünü
            //gösteriyor. ActivityResultCallbac'den sonra seçtiğimiz izne göre değişir ama şu anki için boolean dönecek yani ya true ya false döncek. Biz de Interfacelerden obje oluşturamadığımız için
            //object : ActivityResultCallback yapabiliyoduk ama bunun yerine şimdi direkt bir lambda açıcaz ve normalde it:Booelan! olarak içinde defaulttu. it yerine result atadık


        } //contract , izin istemek de olabilir galeriye gitmek de olabilir. callback: sonunda ne olacak. Mesela requestpermissionun sonucu ne olur ya izin verilir ya verilmez
        //contractı şimdi izin istemek için yapalım. ActivityResultContracts. dediğimizde izin için olan req perm.'i seçtik

        //galeriye gitme ve görsel seçme
        activityResultLauncher=registerForActivityResult(ActivityResultContracts.StartActivityForResult()){result->
            if(result.resultCode == AppCompatActivity.RESULT_OK){
                val intentFromResult= result.data //result.data intent verir bize Intent tipindedir. Bu yüzden böyle bi değişkene atayalım.
                if(intentFromResult != null){ //eğer gelen data boş değilse intentfromresult.data bize Uri diye bişey döner.
                    //uri bize kullanıcının seçtiği görselin nerede kayıtlı olduğunu gösterir. Bu uri'yi görseli başka yerlerde de kullanabileceğimizden en üstte tanımladık.
                    secilenGorsel = intentFromResult.data //5. Bu bizim uri miz bunu bitmape çeviricez ve imageview'in içine koycaz

                    try{ //8.1 eğer version hatalı olursa. hatayı ele alma yöntemi uyguladım.
                        if(Build.VERSION.SDK_INT >=28 ){
                            //7. Bu ise yeni olan yöntem
                            val source = ImageDecoder.createSource(requireActivity().contentResolver,secilenGorsel!!) //7.1 Bu yöntem diyelim API28 ve üstünde geçerli diyo olsun hata versin bunu if ile kontrol etmemiz lazım
                            secilenBitMap = ImageDecoder.decodeBitmap(source)
                            binding.imageView.setImageBitmap(secilenBitMap)
                        }else{
                            secilenBitMap= MediaStore.Images.Media.getBitmap(requireActivity().contentResolver,secilenGorsel) //6.getBitmapin üstü çizili bu belli versiyonlarda kullanılmayacak demek. Bu yeni versiyonlarda kullanılmıyor
                            //eski sürümler için getbitmap kullanımı yaptım.
                            binding.imageView.setImageBitmap(secilenBitMap) //artık uri'yi görsele çevirdik ve görsel elimizde bunu da imageview'imize verdik
                        }
                    }catch(e: IOException){
                        println(e.localizedMessage)
                    }










                }

            }

        }

    }

    private fun kucukBitMapOlustur(kullanicininSectigiBitmap: Bitmap, maximumBoyut : Int) : Bitmap {
        //12.3 yukarıdaki maximum boyut dediğimiz kısım mesela bitMapOrani >1 iken yatay uzunluk en uzun olcak ya işte onun alacağı maksimum boyut. Bu boyut 300-500 olduğunda
        //room bi sıkıntı çıkarmıyomuş boyutla ilgili
        // yani bitMapOrani >1 ise width'i maksimum boyuta eşitlicem ve yüksekliği ise widthe göre oranlı kısaltma olsun diye width / bitMapOrani
        // 300x100 lük bir resim 30x10 olcak gibi
        var width =  kullanicininSectigiBitmap.width
        var height = kullanicininSectigiBitmap.height
        val bitMapOrani : Double = width.toDouble() / height.toDouble() // eğer bu oran 1 den büyükse görsel yatay demek.

        if(bitMapOrani >1){
            //görsel yatay
            width = maximumBoyut
            val kisaltilmisYukseklik = width / bitMapOrani
            height = kisaltilmisYukseklik.toInt()

        }else{
            //görsel dikey
            height = maximumBoyut
            val kisaltilmisGenislik = height * bitMapOrani
            width = kisaltilmisGenislik.toInt()
        }
        return Bitmap.createScaledBitmap(kullanicininSectigiBitmap,width,height,true) // buradaki width ve height parametrelerini rastgele veremeyiz. kullanıcı dikey bir resim de seçmiş olabilir yatay da
        //en boy bozulmadan orantılı küçülteceğiz.

    }




    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        mDisposable.clear()
    }
}





