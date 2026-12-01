package com.example.appmastermartini_grupo5.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.appmastermartini_grupo5.data.model.RecetaPersonal

@Database(entities = [RecetaPersonal::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun recetaPersonalDao(): RecetaPersonalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "master_martini_db"
                ).build()
                INSTANCE = instancia
                instancia
            }
        }
    }
}
