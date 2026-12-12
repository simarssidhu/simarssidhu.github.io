package com.mealmap.app.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class RecipeDao_Impl(
  __db: RoomDatabase,
) : RecipeDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfRecipeEntity: EntityInsertAdapter<RecipeEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfRecipeEntity = object : EntityInsertAdapter<RecipeEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `recipes` (`id`,`title`,`cuisine`,`prepMins`,`cookMins`,`totalMins`,`servings`,`defaultMealTag`,`imageUrl`,`sourceUrl`,`sourcePlatform`,`genresCsv`,`ingredientsJson`,`missingCount`,`isSaved`,`createdAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RecipeEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.cuisine)
        statement.bindLong(4, entity.prepMins.toLong())
        statement.bindLong(5, entity.cookMins.toLong())
        statement.bindLong(6, entity.totalMins.toLong())
        statement.bindLong(7, entity.servings.toLong())
        val _tmpDefaultMealTag: String? = entity.defaultMealTag
        if (_tmpDefaultMealTag == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpDefaultMealTag)
        }
        val _tmpImageUrl: String? = entity.imageUrl
        if (_tmpImageUrl == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpImageUrl)
        }
        val _tmpSourceUrl: String? = entity.sourceUrl
        if (_tmpSourceUrl == null) {
          statement.bindNull(10)
        } else {
          statement.bindText(10, _tmpSourceUrl)
        }
        statement.bindText(11, entity.sourcePlatform)
        statement.bindText(12, entity.genresCsv)
        statement.bindText(13, entity.ingredientsJson)
        statement.bindLong(14, entity.missingCount.toLong())
        val _tmp: Int = if (entity.isSaved) 1 else 0
        statement.bindLong(15, _tmp.toLong())
        statement.bindText(16, entity.createdAt)
      }
    }
  }

  public override suspend fun upsertAll(recipes: List<RecipeEntity>): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfRecipeEntity.insert(_connection, recipes)
  }

  public override suspend fun upsert(recipe: RecipeEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfRecipeEntity.insert(_connection, recipe)
  }

  public override fun observeAll(): Flow<List<RecipeEntity>> {
    val _sql: String = "SELECT * FROM recipes ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("recipes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCuisine: Int = getColumnIndexOrThrow(_stmt, "cuisine")
        val _columnIndexOfPrepMins: Int = getColumnIndexOrThrow(_stmt, "prepMins")
        val _columnIndexOfCookMins: Int = getColumnIndexOrThrow(_stmt, "cookMins")
        val _columnIndexOfTotalMins: Int = getColumnIndexOrThrow(_stmt, "totalMins")
        val _columnIndexOfServings: Int = getColumnIndexOrThrow(_stmt, "servings")
        val _columnIndexOfDefaultMealTag: Int = getColumnIndexOrThrow(_stmt, "defaultMealTag")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfSourceUrl: Int = getColumnIndexOrThrow(_stmt, "sourceUrl")
        val _columnIndexOfSourcePlatform: Int = getColumnIndexOrThrow(_stmt, "sourcePlatform")
        val _columnIndexOfGenresCsv: Int = getColumnIndexOrThrow(_stmt, "genresCsv")
        val _columnIndexOfIngredientsJson: Int = getColumnIndexOrThrow(_stmt, "ingredientsJson")
        val _columnIndexOfMissingCount: Int = getColumnIndexOrThrow(_stmt, "missingCount")
        val _columnIndexOfIsSaved: Int = getColumnIndexOrThrow(_stmt, "isSaved")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<RecipeEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RecipeEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCuisine: String
          _tmpCuisine = _stmt.getText(_columnIndexOfCuisine)
          val _tmpPrepMins: Int
          _tmpPrepMins = _stmt.getLong(_columnIndexOfPrepMins).toInt()
          val _tmpCookMins: Int
          _tmpCookMins = _stmt.getLong(_columnIndexOfCookMins).toInt()
          val _tmpTotalMins: Int
          _tmpTotalMins = _stmt.getLong(_columnIndexOfTotalMins).toInt()
          val _tmpServings: Int
          _tmpServings = _stmt.getLong(_columnIndexOfServings).toInt()
          val _tmpDefaultMealTag: String?
          if (_stmt.isNull(_columnIndexOfDefaultMealTag)) {
            _tmpDefaultMealTag = null
          } else {
            _tmpDefaultMealTag = _stmt.getText(_columnIndexOfDefaultMealTag)
          }
          val _tmpImageUrl: String?
          if (_stmt.isNull(_columnIndexOfImageUrl)) {
            _tmpImageUrl = null
          } else {
            _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          }
          val _tmpSourceUrl: String?
          if (_stmt.isNull(_columnIndexOfSourceUrl)) {
            _tmpSourceUrl = null
          } else {
            _tmpSourceUrl = _stmt.getText(_columnIndexOfSourceUrl)
          }
          val _tmpSourcePlatform: String
          _tmpSourcePlatform = _stmt.getText(_columnIndexOfSourcePlatform)
          val _tmpGenresCsv: String
          _tmpGenresCsv = _stmt.getText(_columnIndexOfGenresCsv)
          val _tmpIngredientsJson: String
          _tmpIngredientsJson = _stmt.getText(_columnIndexOfIngredientsJson)
          val _tmpMissingCount: Int
          _tmpMissingCount = _stmt.getLong(_columnIndexOfMissingCount).toInt()
          val _tmpIsSaved: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsSaved).toInt()
          _tmpIsSaved = _tmp != 0
          val _tmpCreatedAt: String
          _tmpCreatedAt = _stmt.getText(_columnIndexOfCreatedAt)
          _item =
              RecipeEntity(_tmpId,_tmpTitle,_tmpCuisine,_tmpPrepMins,_tmpCookMins,_tmpTotalMins,_tmpServings,_tmpDefaultMealTag,_tmpImageUrl,_tmpSourceUrl,_tmpSourcePlatform,_tmpGenresCsv,_tmpIngredientsJson,_tmpMissingCount,_tmpIsSaved,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSaved(): Flow<List<RecipeEntity>> {
    val _sql: String = "SELECT * FROM recipes WHERE isSaved = 1 ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("recipes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfCuisine: Int = getColumnIndexOrThrow(_stmt, "cuisine")
        val _columnIndexOfPrepMins: Int = getColumnIndexOrThrow(_stmt, "prepMins")
        val _columnIndexOfCookMins: Int = getColumnIndexOrThrow(_stmt, "cookMins")
        val _columnIndexOfTotalMins: Int = getColumnIndexOrThrow(_stmt, "totalMins")
        val _columnIndexOfServings: Int = getColumnIndexOrThrow(_stmt, "servings")
        val _columnIndexOfDefaultMealTag: Int = getColumnIndexOrThrow(_stmt, "defaultMealTag")
        val _columnIndexOfImageUrl: Int = getColumnIndexOrThrow(_stmt, "imageUrl")
        val _columnIndexOfSourceUrl: Int = getColumnIndexOrThrow(_stmt, "sourceUrl")
        val _columnIndexOfSourcePlatform: Int = getColumnIndexOrThrow(_stmt, "sourcePlatform")
        val _columnIndexOfGenresCsv: Int = getColumnIndexOrThrow(_stmt, "genresCsv")
        val _columnIndexOfIngredientsJson: Int = getColumnIndexOrThrow(_stmt, "ingredientsJson")
        val _columnIndexOfMissingCount: Int = getColumnIndexOrThrow(_stmt, "missingCount")
        val _columnIndexOfIsSaved: Int = getColumnIndexOrThrow(_stmt, "isSaved")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<RecipeEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RecipeEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpCuisine: String
          _tmpCuisine = _stmt.getText(_columnIndexOfCuisine)
          val _tmpPrepMins: Int
          _tmpPrepMins = _stmt.getLong(_columnIndexOfPrepMins).toInt()
          val _tmpCookMins: Int
          _tmpCookMins = _stmt.getLong(_columnIndexOfCookMins).toInt()
          val _tmpTotalMins: Int
          _tmpTotalMins = _stmt.getLong(_columnIndexOfTotalMins).toInt()
          val _tmpServings: Int
          _tmpServings = _stmt.getLong(_columnIndexOfServings).toInt()
          val _tmpDefaultMealTag: String?
          if (_stmt.isNull(_columnIndexOfDefaultMealTag)) {
            _tmpDefaultMealTag = null
          } else {
            _tmpDefaultMealTag = _stmt.getText(_columnIndexOfDefaultMealTag)
          }
          val _tmpImageUrl: String?
          if (_stmt.isNull(_columnIndexOfImageUrl)) {
            _tmpImageUrl = null
          } else {
            _tmpImageUrl = _stmt.getText(_columnIndexOfImageUrl)
          }
          val _tmpSourceUrl: String?
          if (_stmt.isNull(_columnIndexOfSourceUrl)) {
            _tmpSourceUrl = null
          } else {
            _tmpSourceUrl = _stmt.getText(_columnIndexOfSourceUrl)
          }
          val _tmpSourcePlatform: String
          _tmpSourcePlatform = _stmt.getText(_columnIndexOfSourcePlatform)
          val _tmpGenresCsv: String
          _tmpGenresCsv = _stmt.getText(_columnIndexOfGenresCsv)
          val _tmpIngredientsJson: String
          _tmpIngredientsJson = _stmt.getText(_columnIndexOfIngredientsJson)
          val _tmpMissingCount: Int
          _tmpMissingCount = _stmt.getLong(_columnIndexOfMissingCount).toInt()
          val _tmpIsSaved: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsSaved).toInt()
          _tmpIsSaved = _tmp != 0
          val _tmpCreatedAt: String
          _tmpCreatedAt = _stmt.getText(_columnIndexOfCreatedAt)
          _item =
              RecipeEntity(_tmpId,_tmpTitle,_tmpCuisine,_tmpPrepMins,_tmpCookMins,_tmpTotalMins,_tmpServings,_tmpDefaultMealTag,_tmpImageUrl,_tmpSourceUrl,_tmpSourcePlatform,_tmpGenresCsv,_tmpIngredientsJson,_tmpMissingCount,_tmpIsSaved,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
