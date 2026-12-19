package com.zoutiw.plaspam.data.repository

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.zoutiw.plaspam.data.local.PlaspamDatabase
import java.io.File
import java.io.FileInputStream

internal object PlaspamDatabaseHelper {
    private const val DB_NAME = "plaspam_database.db"
    private val SQLITE_MAGIC = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
    internal val recoveryLock = Any()

    private fun deleteDatabaseFiles(appContext: Context) {
        runCatching { appContext.deleteDatabase(DB_NAME) }
        val dbFile = runCatching { appContext.getDatabasePath(DB_NAME) }.getOrNull() ?: return
        listOf("", "-wal", "-shm", "-journal").forEach { suffix ->
            runCatching {
                val target = File(dbFile.path + suffix)
                if (target.exists()) target.delete()
            }
        }
    }

    private fun isCorruptDatabaseHeader(appContext: Context): Boolean {
        val dbFile = runCatching { appContext.getDatabasePath(DB_NAME) }.getOrNull() ?: return false
        if (!dbFile.exists() || dbFile.length() == 0L) return false
        return runCatching {
            val header = ByteArray(SQLITE_MAGIC.size)
            val bytesRead = FileInputStream(dbFile).use { it.read(header) }
            bytesRead < SQLITE_MAGIC.size || !header.contentEquals(SQLITE_MAGIC)
        }.getOrDefault(false)
    }

    fun buildDatabase(appContext: Context): PlaspamDatabase {
        synchronized(recoveryLock) {
            if (isCorruptDatabaseHeader(appContext)) {
                Log.w("PlaspamDatabaseHelper", "Removing database with invalid SQLite header before Room init")
                deleteDatabaseFiles(appContext)
            }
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
    }

    /**
     * Runs on a background IO dispatcher so SQLite integrity checks never block startup frames.
     * Deletes and resets a corrupted disk DB cleanly if opening fails.
     */
    fun validateIntegrityOnBackground(
        appContext: Context,
        db: PlaspamDatabase,
        isClosing: () -> Boolean = { false }
    ) {
        synchronized(recoveryLock) {
            if (isClosing()) return
            try {
                db.openHelper.writableDatabase
            } catch (firstError: Throwable) {
                if (isClosing()) return
                Log.w("PlaspamDatabaseHelper", "Recovering corrupted local database in background", firstError)
                runCatching { db.openHelper.close() }
                deleteDatabaseFiles(appContext)
                if (isClosing()) return
                runCatching { db.openHelper.writableDatabase }
                    .onFailure { secondError ->
                        Log.e("PlaspamDatabaseHelper", "Failed to reopen database after recovery", secondError)
                    }
            }
        }
    }
}
