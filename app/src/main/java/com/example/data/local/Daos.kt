package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterProgressDao {
    @Query("SELECT * FROM chapter_progress")
    fun getAllProgress(): Flow<List<ChapterProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entity: ChapterProgressEntity)

    @Query("UPDATE chapter_progress SET isStarred = :isStarred WHERE chapterId = :chapterId")
    suspend fun updateStarred(chapterId: String, isStarred: Boolean)

    @Query("DELETE FROM chapter_progress")
    suspend fun clearAll()
}

@Dao
interface FlashcardProgressDao {
    @Query("SELECT * FROM flashcard_progress")
    fun getAllProgress(): Flow<List<FlashcardProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entity: FlashcardProgressEntity)

    @Query("UPDATE flashcard_progress SET isStarred = :isStarred WHERE cardId = :cardId")
    suspend fun updateStarred(cardId: String, isStarred: Boolean)

    @Query("DELETE FROM flashcard_progress")
    suspend fun clearAll()
}

@Dao
interface MockExamDao {
    @Query("SELECT * FROM mock_exams ORDER BY dateTakenMillis DESC")
    fun getAllMocks(): Flow<List<MockExamEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MockExamEntity): Long

    @Query("DELETE FROM mock_exams WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM mock_exams")
    suspend fun clearAll()
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<AppSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(settings: AppSettingsEntity)

    @Query("DELETE FROM app_settings")
    suspend fun clearAll()
}

@Dao
interface TopicRevisitDao {
    @Query("SELECT * FROM topics_to_revisit ORDER BY isPinned DESC, createdAtMillis DESC")
    fun getAllRevisitTopics(): Flow<List<TopicRevisitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TopicRevisitEntity): Long

    @Update
    suspend fun update(entity: TopicRevisitEntity)

    @Query("DELETE FROM topics_to_revisit WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM topics_to_revisit")
    suspend fun clearAll()
}

@Dao
interface UnitTestRecordDao {
    @Query("SELECT * FROM chapter_unit_tests ORDER BY dateMillis DESC")
    fun getAllUnitTestRecords(): Flow<List<UnitTestRecordEntity>>

    @Query("SELECT * FROM chapter_unit_tests WHERE chapterId = :chapterId ORDER BY dateMillis DESC")
    fun getTestRecordsForChapter(chapterId: String): Flow<List<UnitTestRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: UnitTestRecordEntity): Long

    @Query("DELETE FROM chapter_unit_tests WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM chapter_unit_tests WHERE chapterId = :chapterId")
    suspend fun deleteByChapterId(chapterId: String)

    @Query("DELETE FROM chapter_unit_tests")
    suspend fun clearAll()
}


