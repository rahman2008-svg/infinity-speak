package com.example.data.local

import androidx.room.*
import com.example.data.model.ProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun getProgress(): Flow<ProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getProgressSync(): ProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: ProgressEntity)

    @Query("UPDATE user_progress SET xp = xp + :addedXp, todayXp = todayXp + :addedXp WHERE id = 1")
    suspend fun addXp(addedXp: Int)

    @Query("UPDATE user_progress SET hearts = :hearts WHERE id = 1")
    suspend fun updateHearts(hearts: Int)

    @Query("UPDATE user_progress SET gems = gems + :addedGems WHERE id = 1")
    suspend fun addGems(addedGems: Int)

    @Query("UPDATE user_progress SET currentLanguageCode = :langCode WHERE id = 1")
    suspend fun setLanguage(langCode: String)

    @Query("UPDATE user_progress SET totalLessonsCompleted = totalLessonsCompleted + 1, totalWordsLearned = totalWordsLearned + :newWords WHERE id = 1")
    suspend fun incrementLessonStats(newWords: Int)
}
