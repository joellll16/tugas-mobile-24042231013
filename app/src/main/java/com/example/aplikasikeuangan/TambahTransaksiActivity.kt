package com.example.aplikasikeuangan

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast

class TambahTransaksiActivity : Activity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etNama: EditText
    private lateinit var etJumlah: EditText
    private lateinit var rbPemasukan: RadioButton
    private lateinit var rbPengeluaran: RadioButton
    private lateinit var btnSimpan: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_transaksi)

        dbHelper = DatabaseHelper(this)
        etNama = findViewById(R.id.etNama)
        etJumlah = findViewById(R.id.etJumlah)
        rbPemasukan = findViewById(R.id.rbPemasukan)
        rbPengeluaran = findViewById(R.id.rbPengeluaran)
        btnSimpan = findViewById(R.id.btnSimpan)

        btnSimpan.setOnClickListener {
            simpanTransaksi()
        }
    }

    private fun simpanTransaksi() {
        val nama = etNama.text.toString().trim()
        val jumlahText = etJumlah.text.toString().trim()

        if (nama.isEmpty()) {
            etNama.error = "Nama transaksi wajib diisi"
            etNama.requestFocus()
            return
        }

        if (jumlahText.isEmpty()) {
            etJumlah.error = "Jumlah wajib diisi"
            etJumlah.requestFocus()
            return
        }

        val jumlah = jumlahText.toLongOrNull()
        if (jumlah == null || jumlah <= 0L) {
            etJumlah.error = "Jumlah harus angka lebih dari 0"
            etJumlah.requestFocus()
            return
        }

        val tipe = if (rbPemasukan.isChecked) {
            DatabaseHelper.TIPE_PEMASUKAN
        } else {
            DatabaseHelper.TIPE_PENGELUARAN
        }

        btnSimpan.isEnabled = false
        val hasil = dbHelper.tambahTransaksi(nama, jumlah, tipe)
        btnSimpan.isEnabled = true

        if (hasil > 0L) {
            Toast.makeText(this, "Transaksi berhasil disimpan", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Transaksi gagal disimpan", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }

}
