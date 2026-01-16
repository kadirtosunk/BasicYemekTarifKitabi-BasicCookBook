package com.example.yeniyemekkitabi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.Navigation
import androidx.recyclerview.widget.RecyclerView
import com.example.yeniyemekkitabi.databinding.RecyclerRowBinding

class TarifAdapter(var tarifListesi : List<Tarif>) : RecyclerView.Adapter<TarifAdapter.TarifHolder>(){
    class TarifHolder(val binding : RecyclerRowBinding): RecyclerView.ViewHolder(binding.root)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TarifHolder {
        val binding = RecyclerRowBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return TarifHolder(binding )

    }

    override fun onBindViewHolder(holder: TarifHolder, position: Int) {
        holder.binding.tarifAd.text = tarifListesi[position].isim

        if(tarifListesi[position].aci=="aci"){
            holder.binding.tarifGorsel.setImageResource(R.drawable.pepperjalaepnoanroid)
        }else if(tarifListesi[position].aci=="aci degil"){
            holder.binding.tarifGorsel.setImageResource(R.drawable.saltanroid)

        }


        holder.itemView.setOnClickListener {
            val action = ListeFragmentDirections.actionListeFragmentToTarifFragment(bilgi = "eski",id=tarifListesi[position].id)
            Navigation.findNavController(it).navigate(action)
        }

    }

    override fun getItemCount(): Int {
        return tarifListesi.size

    }


}