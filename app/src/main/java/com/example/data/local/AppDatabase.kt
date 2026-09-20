package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChapterProgressEntity::class,
        FlashcardProgressEntity::class,
        MockExamEntity::class,
        AppSettingsEntity::class,
        TopicRevisitEntity::class,
        UnitTestRecordEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chapterProgressDao(): ChapterProgressDao
    abstract fun flashcardProgressDao(): FlashcardProgressDao
    abstract fun mockExamDao(): MockExamDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun topicRevisitDao(): TopicRevisitDao
    abstract fun unitTestRecordDao(): UnitTestRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "frm_masterprep_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
