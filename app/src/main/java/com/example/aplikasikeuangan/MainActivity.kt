package com.example.aplikasikeuangan

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var tvSaldo: TextView
    private lateinit var tvPemasukan: TextView
    private lateinit var tvPengeluaran: TextView
    private lateinit var tvKosong: TextView
    private lateinit var btnTambah: Button
    private lateinit var rvTransaksi: RecyclerView
    private lateinit var transaksiAdapter: TransaksiAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)
        tvSaldo = findViewById(R.id.tvSaldo)
        tvPemasukan = findViewById(R.id.tvPemasukan)
        tvPengeluaran = findViewById(R.id.tvPengeluaran)
        tvKosong = findViewById(R.id.tvKosong)
        btnTambah = findViewById(R.id.btnTambah)
        rvTransaksi = findViewById(R.id.rvTransaksi)

        transaksiAdapter = TransaksiAdapter(emptyList()) { transaksi ->
            konfirmasiHapus(transaksi)
        }

        rvTransaksi.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = transaksiAdapter
        }

        btnTambah.setOnClickListener {
            startActivity(Intent(this, TambahTransaksiActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkanData()
    }

    private fun tampilkanData() {
        val data = dbHelper.getSemuaTransaksi()
        var totalPemasukan = 0L
        var totalPengeluaran = 0L

        for (transaksi in data) {
            when (transaksi.tipe) {
                DatabaseHelper.TIPE_PEMASUKAN -> totalPemasukan += transaksi.jumlah
                DatabaseHelper.TIPE_PENGELUARAN -> totalPengeluaran += transaksi.jumlah
            }
        }

        val saldo = totalPemasukan - totalPengeluaran
        tvSaldo.text = formatRupiah(saldo)
        tvPemasukan.text = formatRupiah(totalPemasukan)
        tvPengeluaran.text = formatRupiah(totalPengeluaran)

        transaksiAdapter.setData(data)
        tvKosong.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
        rvTransaksi.visibility = if (data.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun konfirmasiHapus(transaksi: Transaksi) {
        AlertDialog.Builder(this)
            .setTitle("Hapus transaksi?")
            .setMessage("Transaksi '${transaksi.nama}' akan dihapus dari riwayat.")
            .setPositiveButton("Hapus") { _, _ ->
                val hasil = dbHelper.hapusTransaksi(transaksi.id)
                if (hasil > 0) {
                    Toast.makeText(this, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show()
                    tampilkanData()
                } else {
                    Toast.makeText(this, "Transaksi gagal dihapus", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun formatRupiah(nilai: Long): String {
        return NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            .format(nilai)
            .replace(",00", "")
    }
    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }

}
