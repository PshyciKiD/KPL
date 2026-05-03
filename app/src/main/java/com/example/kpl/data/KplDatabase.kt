package com.example.kpl.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Team::class, Match::class], version = 1, exportSchema = false)
abstract class KplDatabase : RoomDatabase() {
    abstract fun tournamentDao(): TournamentDao

    companion object {
        @Volatile
        private var INSTANCE: KplDatabase? = null

        fun getDatabase(context: Context): KplDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KplDatabase::class.java,
                    "kpl_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
