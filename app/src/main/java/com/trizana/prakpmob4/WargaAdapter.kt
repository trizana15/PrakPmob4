package com.trizana.prakpmob4


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WargaAdapter : RecyclerView.Adapter<WargaAdapter.WargaViewHolder>() {

    private var listWarga = emptyList<Warga>()

    inner class WargaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        val tvNik: TextView = itemView.findViewById(R.id.tvNik)
        val tvAlamat: TextView = itemView.findViewById(R.id.tvAlamat)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WargaViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_warga, parent, false)
        return WargaViewHolder(itemView)
    }

    override fun getItemCount(): Int {
        return listWarga.size
    }

    override fun onBindViewHolder(holder: WargaViewHolder, position: Int) {
        val currentWarga = listWarga[position]

        // Format string sesuai gambar
        holder.tvNama.text = "${position + 1}. ${currentWarga.nama} (${currentWarga.jenisKelamin}) - ${currentWarga.statusPernikahan}"
        holder.tvNik.text = "NIK: ${currentWarga.nik}"
        holder.tvAlamat.text = "Alamat: RT ${currentWarga.rt}/RW ${currentWarga.rw}, ${currentWarga.desa}, ${currentWarga.kecamatan}, ${currentWarga.kabupaten}"
    }

    fun setData(warga: List<Warga>) {
        this.listWarga = warga
        notifyDataSetChanged()
    }
}