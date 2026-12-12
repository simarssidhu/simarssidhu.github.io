package com.mealmap.app.di

import android.content.Context
import androidx.room.Room
import com.mealmap.app.data.local.FridgeDao
import com.mealmap.app.data.local.MealMapDatabase
import com.mealmap.app.data.local.RecipeDao
import com.mealmap.app.data.local.ScheduleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MealMapDatabase {
        return Room.databaseBuilder(
            context,
            MealMapDatabase::class.java,
            "mealmap_cache.db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    @Provides
    fun provideFridgeDao(db: MealMapDatabase): FridgeDao = db.fridgeDao()

    @Provides
    fun provideRecipeDao(db: MealMapDatabase): RecipeDao = db.recipeDao()

    @Provides
    fun provideScheduleDao(db: MealMapDatabase): ScheduleDao = db.scheduleDao()
}
