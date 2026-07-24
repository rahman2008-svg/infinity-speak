package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.MistakeEntity
import com.example.data.model.ProgressEntity
import com.example.data.model.VocabularyEntity

@Database(
    entities = [VocabularyEntity::class, ProgressEntity::class, MistakeEntity::class],
    version = 1,
    exportSchema = false
)
abstract class InfinityDatabase : RoomDatabase() {
    abstract fun vocabularyDao(): VocabularyDao
    abstract fun progressDao(): ProgressDao
    abstract fun mistakeDao(): MistakeDao

    companion object {
        @Volatile
        private var INSTANCE: InfinityDatabase? = null

        fun getInstance(context: Context): InfinityDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InfinityDatabase::class.java,
                    "infinity_speak.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
