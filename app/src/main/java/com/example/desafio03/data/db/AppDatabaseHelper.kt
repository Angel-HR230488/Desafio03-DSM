package com.example.desafio03.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabaseHelper(ctx: Context) :
    SQLiteOpenHelper(ctx, DbContracts.DB_NAME, null, DbContracts.DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(DbContracts.CREATE_USERS)
        db.execSQL(DbContracts.CREATE_APPLICATIONS)
        db.execSQL(DbContracts.CREATE_UNIQUE_INDEX_APPLICATIONS)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldV: Int, newV: Int) {

        if (oldV < 2) {
            db.execSQL(DbContracts.CREATE_APPLICATIONS)
        }

        if (oldV < 3) {
            try {
                db.execSQL("ALTER TABLE ${DbContracts.TABLE_APPLICATIONS} ADD COLUMN offerTitle TEXT")
            } catch (_: Exception) { /* ya existe */ }
            db.execSQL(DbContracts.CREATE_UNIQUE_INDEX_APPLICATIONS)
        }
    }
}
