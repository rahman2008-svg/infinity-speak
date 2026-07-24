package com.example.data.local

import androidx.room.*
import com.example.data.model.MistakeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MistakeDao {
    @Query("SELECT * FROM mistakes WHERE languageCode = :langCode AND isResolved = 0 ORDER BY timestamp DESC")
    fun getUnresolvedMistakes(langCode: String): Flow<List<MistakeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeEntity)

    @Query("UPDATE mistakes SET isResolved = 1 WHERE id = :id")
    suspend fun resolveMistake(id: Int)

    @Query("SELECT COUNT(*) FROM mistakes WHERE languageCode = :langCode AND isResolved = 0")
    suspend fun getMistakeCount(langCode: String): Int
}
