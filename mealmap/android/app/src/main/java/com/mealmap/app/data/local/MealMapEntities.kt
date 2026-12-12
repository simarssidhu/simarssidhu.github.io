package com.mealmap.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fridge_items")
data class FridgeItemEntity(
    @PrimaryKey val ingredientId: String,
    val id: String,
    val userId: String,
    val ingredientName: String,
    val category: String,
    val baseUnit: String,
    val defaultStep: Double,
    val quantity: Double,
    val updatedAt: String
)

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val cuisine: String,
    val prepMins: Int,
    val cookMins: Int,
    val totalMins: Int,
    val servings: Int,
    val defaultMealTag: String?,
    val imageUrl: String?,
    val sourceUrl: String?,
    val sourcePlatform: String,
    val genresCsv: String,
    val ingredientsJson: String,
    val missingCount: Int,
    val isSaved: Boolean,
    val createdAt: String
)

@Entity(tableName = "schedule_blocks")
data class ScheduleBlockEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val recipeId: String,
    val recipeTitle: String,
    val recipeImageUrl: String?,
    val scheduledDate: String,
    val startHour: Double,
    val durationMins: Int,
    val mealTag: String?,
    val isLeftover: Boolean,
    val isCooked: Boolean,
    val createdAt: String
)
