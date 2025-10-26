package com.example.desafio03.data.repository

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.content.Context
import com.example.desafio03.data.db.AppDatabaseHelper
import com.example.desafio03.data.db.DbContracts
import com.example.desafio03.model.ApplicationRequest
import com.example.desafio03.model.User

class AppRepository(context: Context) {
    private val dbh = AppDatabaseHelper(context)


    fun saveUser(u: User) {
        val db = dbh.writableDatabase
        val cv = ContentValues().apply {
            put("uid", u.uid)
            put("name", u.name)
            put("email", u.email)
            put("type", u.type)
        }
        db.insertWithOnConflict(DbContracts.TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        db.close()
    }

    fun getUserByUid(uid: String): User? {
        val db = dbh.readableDatabase
        db.query(
            DbContracts.TABLE_USERS,
            arrayOf("uid", "name", "email", "type"),
            "uid=?",
            arrayOf(uid),
            null, null, null
        ).use { c ->
            if (c.moveToFirst()) {
                return User(
                    uid = c.getString(0),
                    name = c.getString(1),
                    email = c.getString(2),
                    type = c.getString(3)
                )
            }
        }
        return null
    }




    fun existsApplication(uid: String, offerId: String): Boolean =
        dbh.readableDatabase.rawQuery(
            "SELECT 1 FROM ${DbContracts.TABLE_APPLICATIONS} WHERE userId=? AND offerId=? LIMIT 1",
            arrayOf(uid, offerId)
        ).use { it.moveToFirst() }

    fun saveApplication(a: ApplicationRequest): Long {
        val db = dbh.writableDatabase
        val cv = ContentValues().apply {
            put("userId", a.userId)
            put("offerId", a.offerId)
            put("status", a.status)
            put("date", a.date)
            put("notes", a.notes)
            put("offerTitle", a.offerTitle)
        }

        val id = db.insert(DbContracts.TABLE_APPLICATIONS, null, cv)
        db.close()
        return id
    }

    fun listApplicationsByUser(uid: String): List<ApplicationRequest> =
        dbh.readableDatabase.rawQuery(
            "SELECT id,userId,offerId,status,date,IFNULL(notes,''),offerTitle " +
                    "FROM ${DbContracts.TABLE_APPLICATIONS} WHERE userId=? ORDER BY date DESC",
            arrayOf(uid)
        ).use { c ->
            val out = mutableListOf<ApplicationRequest>()
            while (c.moveToNext()) {
                out.add(
                    ApplicationRequest(
                        id = c.getLong(0),
                        userId = c.getString(1),
                        offerId = c.getString(2),
                        status = c.getString(3),
                        date = c.getLong(4),
                        notes = c.getString(5),
                        offerTitle = c.getString(6)
                    )
                )
            }
            out
        }

    fun listAllApplications(): List<ApplicationRequest> =
        dbh.readableDatabase.rawQuery(
            "SELECT id,userId,offerId,status,date,IFNULL(notes,''),offerTitle " +
                    "FROM ${DbContracts.TABLE_APPLICATIONS} ORDER BY date DESC",
            null
        ).use { c ->
            val out = mutableListOf<ApplicationRequest>()
            while (c.moveToNext()) {
                out.add(
                    ApplicationRequest(
                        id = c.getLong(0),
                        userId = c.getString(1),
                        offerId = c.getString(2),
                        status = c.getString(3),
                        date = c.getLong(4),
                        notes = c.getString(5),
                        offerTitle = c.getString(6)
                    )
                )
            }
            out
        }

    fun updateApplicationStatus(id: Long, status: String): Int {
        val db = dbh.writableDatabase
        val cv = ContentValues().apply { put("status", status) }
        val rows = db.update(DbContracts.TABLE_APPLICATIONS, cv, "id=?", arrayOf(id.toString()))
        db.close()
        return rows
    }
}
