package com.example.aplikasikeuangan

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "keuangan.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "transaksi"

        const val TIPE_PEMASUKAN = "pemasukan"
        const val TIPE_PENGELUARAN = "pengeluaran"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NAME (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL,
                jumlah INTEGER NOT NULL,
                tipe TEXT NOT NULL CHECK(tipe IN ('$TIPE_PEMASUKAN', '$TIPE_PENGELUARAN')),
                tanggal TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun tambahTransaksi(nama: String, jumlah: Long, tipe: String): Long {
        if (nama.isBlank() || jumlah <= 0L) return -1L
        if (tipe != TIPE_PEMASUKAN && tipe != TIPE_PENGELUARAN) return -1L

        val tanggalSekarang = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
        val values = ContentValues().apply {
            put("nama", nama.trim())
            put("jumlah", jumlah)
            put("tipe", tipe)
            put("tanggal", tanggalSekarang)
        }

        return writableDatabase.insert(TABLE_NAME, null, values)
    }

    fun getSemuaTransaksi(): MutableList<Transaksi> {
        val list = mutableListOf<Transaksi>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, nama, jumlah, tipe, tanggal FROM $TABLE_NAME ORDER BY id DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    Transaksi(
                        id = it.getInt(it.getColumnIndexOrThrow("id")),
                        nama = it.getString(it.getColumnIndexOrThrow("nama")),
                        jumlah = it.getLong(it.getColumnIndexOrThrow("jumlah")),
                        tipe = it.getString(it.getColumnIndexOrThrow("tipe")),
                        tanggal = it.getString(it.getColumnIndexOrThrow("tanggal"))
                    )
                )
            }
        }

        return list
    }

    fun hapusTransaksi(id: Int): Int {
        if (id <= 0) return 0
        return writableDatabase.delete(TABLE_NAME, "id = ?", arrayOf(id.toString()))
    }
}
