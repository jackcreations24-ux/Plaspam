package com.zoutiw.plaspam.data.repository

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.zoutiw.plaspam.data.local.PlaspamDatabase

internal object PlaspamDatabaseHelper {
    private const val DB_NAME = "plaspam_database.db"

    fun buildDatabase(appContext: Context): PlaspamDatabase {
        return runCatching {
            Room.databaseBuilder(
                appContext,
                PlaspamDatabase::class.java,
                DB_NAME
            )
                .fallbackToDestructiveMigration(true)
                .fallbackToDestructiveMigrationOnDowngrade(true)
                .build()
        }.getOrElse { error ->
            Log.e("PlaspamDatabaseHelper", "Falling back to in-memory database after builder error", error)
            Room.inMemoryDatabaseBuilder(appContext, PlaspamDatabase::class.java)
                .fallbackToDestructiveMigration(true)
                .build()
        }
    }

    /**
     * Runs on a background IO dispatcher so SQLite integrity checks never block startup frames.
     * Deletes and resets a corrupted disk DB cleanly if opening fails.
     */
    fun validateIntegrityOnBackground(appContext: Context, db: PlaspamDatabase) {
        try {
            db.openHelper.writableDatabase
        } catch (firstError: Throwable) {
            Log.w("PlaspamDatabaseHelper", "Recovering corrupted local database in background", firstError)
            runCatching { db.close() }
            runCatching { appContext.deleteDatabase(DB_NAME) }
        }
    }
}
