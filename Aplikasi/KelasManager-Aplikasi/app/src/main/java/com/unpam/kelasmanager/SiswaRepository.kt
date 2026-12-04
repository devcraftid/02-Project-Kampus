package com.unpam.kelasmanager

import android.content.ContentValues
import android.content.Context

class SiswaRepository(context: Context) {
    private val dbHelper = KelasDbHelper(context)

    fun insert(siswa: Siswa): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put(KelasDbHelper.COL_NAMA, siswa.nama)
            put(KelasDbHelper.COL_NIM, siswa.nim)
            put(KelasDbHelper.COL_JURUSAN, siswa.jurusan)
            put(KelasDbHelper.COL_IPK, siswa.ipk)
            put(KelasDbHelper.COL_STATUS_AKTIF, siswa.statusAktif)
        }
        return db.insert(KelasDbHelper.TBL_SISWA, null, cv)
    }

    fun update(siswa: Siswa): Int {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put(KelasDbHelper.COL_NAMA, siswa.nama)
            put(KelasDbHelper.COL_NIM, siswa.nim)
            put(KelasDbHelper.COL_JURUSAN, siswa.jurusan)
            put(KelasDbHelper.COL_IPK, siswa.ipk)
            put(KelasDbHelper.COL_STATUS_AKTIF, siswa.statusAktif)
        }
        return db.update(
            KelasDbHelper.TBL_SISWA,
            cv,
            "${KelasDbHelper.COL_ID} = ?",
            arrayOf(siswa.id.toString())
        )
    }

    fun delete(id: Int): Int {
        val db = dbHelper.writableDatabase
        return db.delete(
            KelasDbHelper.TBL_SISWA,
            "${KelasDbHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
    }

    fun getAll(): List<Siswa> {
        val list = mutableListOf<Siswa>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            KelasDbHelper.TBL_SISWA, null, null, null, null, null,
            "${KelasDbHelper.COL_NAMA} ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    Siswa(
                        id = it.getInt(it.getColumnIndexOrThrow(KelasDbHelper.COL_ID)),
                        nama = it.getString(it.getColumnIndexOrThrow(KelasDbHelper.COL_NAMA)),
                        nim = it.getString(it.getColumnIndexOrThrow(KelasDbHelper.COL_NIM)),
                        jurusan = it.getString(it.getColumnIndexOrThrow(KelasDbHelper.COL_JURUSAN)),
                        ipk = it.getDouble(it.getColumnIndexOrThrow(KelasDbHelper.COL_IPK)),
                        statusAktif = it.getInt(it.getColumnIndexOrThrow(KelasDbHelper.COL_STATUS_AKTIF))
                    )
                )
            }
        }
        return list
    }

    fun search(query: String): List<Siswa> {
        val list = mutableListOf<Siswa>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            KelasDbHelper.TBL_SISWA, null,
            "${KelasDbHelper.COL_NAMA} LIKE ? OR ${KelasDbHelper.COL_NIM} LIKE ?",
            arrayOf("%$query%", "%$query%"),
            null, null,
            "${KelasDbHelper.COL_NAMA} ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    Siswa(
                        id = it.getInt(it.getColumnIndexOrThrow(KelasDbHelper.COL_ID)),
                        nama = it.getString(it.getColumnIndexOrThrow(KelasDbHelper.COL_NAMA)),
                        nim = it.getString(it.getColumnIndexOrThrow(KelasDbHelper.COL_NIM)),
                        jurusan = it.getString(it.getColumnIndexOrThrow(KelasDbHelper.COL_JURUSAN)),
                        ipk = it.getDouble(it.getColumnIndexOrThrow(KelasDbHelper.COL_IPK)),
                        statusAktif = it.getInt(it.getColumnIndexOrThrow(KelasDbHelper.COL_STATUS_AKTIF))
                    )
                )
            }
        }
        return list
    }

    fun getTotalSiswa(): Int {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM ${KelasDbHelper.TBL_SISWA}", null)
        return cursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }

    fun getAverageIpk(): Double {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT AVG(${KelasDbHelper.COL_IPK}) FROM ${KelasDbHelper.TBL_SISWA}", null)
        return cursor.use { if (it.moveToFirst()) it.getDouble(0) else 0.0 }
    }

    fun getActiveSiswaCount(): Int {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM ${KelasDbHelper.TBL_SISWA} WHERE ${KelasDbHelper.COL_STATUS_AKTIF} = 1", null)
        return cursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }
}
