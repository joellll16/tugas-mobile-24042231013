package com.example.aplikasikeuangan

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class TransaksiAdapter(
    dataAwal: List<Transaksi>,
    private val onItemLongClick: (Transaksi) -> Unit
) : RecyclerView.Adapter<TransaksiAdapter.ViewHolder>() {

    private val list = mutableListOf<Transaksi>()

    init {
        list.addAll(dataAwal)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        val tvJumlah: TextView = itemView.findViewById(R.id.tvJumlah)
        val tvTanggal: TextView = itemView.findViewById(R.id.tvTanggal)
        val tvTipe: TextView = itemView.findViewById(R.id.tvTipe)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaksi, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        val jumlahText = formatRupiah(item.jumlah)

        holder.tvNama.text = item.nama
        holder.tvTanggal.text = item.tanggal

        if (item.tipe == DatabaseHelper.TIPE_PEMASUKAN) {
            holder.tvTipe.text = "Pemasukan"
            holder.tvJumlah.text = "+ $jumlahText"
            holder.tvJumlah.setTextColor(Color.rgb(46, 125, 50))
        } else {
            holder.tvTipe.text = "Pengeluaran"
            holder.tvJumlah.text = "- $jumlahText"
            holder.tvJumlah.setTextColor(Color.rgb(198, 40, 40))
        }

        holder.itemView.setOnLongClickListener {
            onItemLongClick(item)
            true
        }
    }

    override fun getItemCount(): Int = list.size

    fun setData(dataBaru: List<Transaksi>) {
        list.clear()
        list.addAll(dataBaru)
        notifyDataSetChanged()
    }

    private fun formatRupiah(nilai: Long): String {
        return NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            .format(nilai)
            .replace(",00", "")
    }
}
