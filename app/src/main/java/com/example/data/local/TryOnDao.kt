package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TryOnDao {
    @Query("SELECT * FROM try_on_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<TryOnEntity>>

    @Query("SELECT * FROM try_on_history WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TryOnEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTryOn(entity: TryOnEntity)

    @Query("DELETE FROM try_on_history WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM try_on_history")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM try_on_history")
    fun getCount(): Flow<Int>
}
