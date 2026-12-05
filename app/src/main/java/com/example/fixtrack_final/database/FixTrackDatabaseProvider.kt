package com.example.fixtrack_final.database

interface FixTrackDatabaseProvider {
    val databaseName: String
        get() = "fixtrack_database.db"
}
