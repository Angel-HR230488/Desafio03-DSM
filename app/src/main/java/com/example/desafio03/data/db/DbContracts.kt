package com.example.desafio03.data.db

object DbContracts {
    const val DB_NAME = "desafio03.db"
    const val DB_VERSION = 3


    const val TABLE_USERS = "usuarios"
    const val TABLE_APPLICATIONS = "solicitudes"


    const val CREATE_USERS = """
        CREATE TABLE IF NOT EXISTS $TABLE_USERS(
            uid TEXT PRIMARY KEY,
            name TEXT NOT NULL,
            email TEXT NOT NULL,
            type TEXT NOT NULL
        );
    """


    const val CREATE_APPLICATIONS = """
        CREATE TABLE IF NOT EXISTS $TABLE_APPLICATIONS(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            userId TEXT NOT NULL,
            offerId TEXT NOT NULL,
            status TEXT NOT NULL,
            date INTEGER NOT NULL,
            notes TEXT,
            offerTitle TEXT
        );
    """


    const val CREATE_UNIQUE_INDEX_APPLICATIONS = """
        CREATE UNIQUE INDEX IF NOT EXISTS idx_unique_application
        ON $TABLE_APPLICATIONS(userId, offerId);
    """
}
