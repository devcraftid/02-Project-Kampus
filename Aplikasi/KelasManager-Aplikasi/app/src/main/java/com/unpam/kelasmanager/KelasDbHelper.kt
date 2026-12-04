package com.unpam.kelasmanager

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class KelasDbHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "kelasmanager.db"
        const val DB_VERSION = 1
        const val TBL_SISWA = "siswa"

        const val COL_ID = "id"
        const val COL_NAMA = "nama"
        const val COL_NIM = "nim"
        const val COL_JURUSAN = "jurusan"
        const val COL_IPK = "ipk"
        const val COL_STATUS_AKTIF = "status_aktif"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TBL_SISWA (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAMA TEXT NOT NULL,
                $COL_NIM TEXT NOT NULL,
                $COL_JURUSAN TEXT NOT NULL,
                $COL_IPK REAL NOT NULL DEFAULT 0.0,
                $COL_STATUS_AKTIF INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TBL_SISWA")
        onCreate(db)
    }
}
