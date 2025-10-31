package com.example.jiluben.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.jiluben.db.TransactionDao
import com.example.jiluben.model.Transaction

@Database(entities = [Transaction::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
}
