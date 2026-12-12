package com.mealmap.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        FridgeItemEntity::class,
        RecipeEntity::class,
        ScheduleBlockEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MealMapDatabase : RoomDatabase() {
    abstract fun fridgeDao(): FridgeDao
    abstract fun recipeDao(): RecipeDao
    abstract fun scheduleDao(): ScheduleDao
}
