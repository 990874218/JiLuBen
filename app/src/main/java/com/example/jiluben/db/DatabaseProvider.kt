package com.example.jiluben.db

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var instance: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase =
        instance ?: synchronized(this) {
            Room
                .databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "transaction_database",
                ).build()
                .also { instance = it }
        }
}
