package com.mealmap.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FridgeDao {
    @Query("SELECT * FROM fridge_items ORDER BY category, ingredientName")
    fun observeAll(): Flow<List<FridgeItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FridgeItemEntity>)

    @Query("DELETE FROM fridge_items")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<FridgeItemEntity>) {
        clearAll()
        insertAll(items)
    }
}

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE isSaved = 1 ORDER BY createdAt DESC")
    fun observeSaved(): Flow<List<RecipeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(recipes: List<RecipeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(recipe: RecipeEntity)
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedule_blocks WHERE scheduledDate BETWEEN :startDate AND :endDate ORDER BY scheduledDate, startHour")
    fun observeRange(startDate: String, endDate: String): Flow<List<ScheduleBlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(blocks: List<ScheduleBlockEntity>)

    @Query("DELETE FROM schedule_blocks WHERE scheduledDate BETWEEN :startDate AND :endDate")
    suspend fun clearRange(startDate: String, endDate: String)

    @Query("DELETE FROM schedule_blocks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Transaction
    suspend fun replaceRange(startDate: String, endDate: String, blocks: List<ScheduleBlockEntity>) {
        clearRange(startDate, endDate)
        upsertAll(blocks)
    }
}
