package com.mealmap.app.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class MealMapDatabase_Impl : MealMapDatabase() {
  private val _fridgeDao: Lazy<FridgeDao> = lazy {
    FridgeDao_Impl(this)
  }

  private val _recipeDao: Lazy<RecipeDao> = lazy {
    RecipeDao_Impl(this)
  }

  private val _scheduleDao: Lazy<ScheduleDao> = lazy {
    ScheduleDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "5d4c338d3716f08813ae999f5af2a590", "bf964ae8eccc815ea68701cf726a15be") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `fridge_items` (`ingredientId` TEXT NOT NULL, `id` TEXT NOT NULL, `userId` TEXT NOT NULL, `ingredientName` TEXT NOT NULL, `category` TEXT NOT NULL, `baseUnit` TEXT NOT NULL, `defaultStep` REAL NOT NULL, `quantity` REAL NOT NULL, `updatedAt` TEXT NOT NULL, PRIMARY KEY(`ingredientId`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `recipes` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `cuisine` TEXT NOT NULL, `prepMins` INTEGER NOT NULL, `cookMins` INTEGER NOT NULL, `totalMins` INTEGER NOT NULL, `servings` INTEGER NOT NULL, `defaultMealTag` TEXT, `imageUrl` TEXT, `sourceUrl` TEXT, `sourcePlatform` TEXT NOT NULL, `genresCsv` TEXT NOT NULL, `ingredientsJson` TEXT NOT NULL, `missingCount` INTEGER NOT NULL, `isSaved` INTEGER NOT NULL, `createdAt` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `schedule_blocks` (`id` TEXT NOT NULL, `userId` TEXT NOT NULL, `recipeId` TEXT NOT NULL, `recipeTitle` TEXT NOT NULL, `recipeImageUrl` TEXT, `scheduledDate` TEXT NOT NULL, `startHour` REAL NOT NULL, `durationMins` INTEGER NOT NULL, `mealTag` TEXT, `isLeftover` INTEGER NOT NULL, `isCooked` INTEGER NOT NULL, `createdAt` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '5d4c338d3716f08813ae999f5af2a590')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `fridge_items`")
        connection.execSQL("DROP TABLE IF EXISTS `recipes`")
        connection.execSQL("DROP TABLE IF EXISTS `schedule_blocks`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsFridgeItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsFridgeItems.put("ingredientId", TableInfo.Column("ingredientId", "TEXT", true, 1,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFridgeItems.put("id", TableInfo.Column("id", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsFridgeItems.put("userId", TableInfo.Column("userId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsFridgeItems.put("ingredientName", TableInfo.Column("ingredientName", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFridgeItems.put("category", TableInfo.Column("category", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsFridgeItems.put("baseUnit", TableInfo.Column("baseUnit", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsFridgeItems.put("defaultStep", TableInfo.Column("defaultStep", "REAL", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFridgeItems.put("quantity", TableInfo.Column("quantity", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsFridgeItems.put("updatedAt", TableInfo.Column("updatedAt", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysFridgeItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesFridgeItems: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoFridgeItems: TableInfo = TableInfo("fridge_items", _columnsFridgeItems,
            _foreignKeysFridgeItems, _indicesFridgeItems)
        val _existingFridgeItems: TableInfo = read(connection, "fridge_items")
        if (!_infoFridgeItems.equals(_existingFridgeItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |fridge_items(com.mealmap.app.data.local.FridgeItemEntity).
              | Expected:
              |""".trimMargin() + _infoFridgeItems + """
              |
              | Found:
              |""".trimMargin() + _existingFridgeItems)
        }
        val _columnsRecipes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRecipes.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("cuisine", TableInfo.Column("cuisine", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("prepMins", TableInfo.Column("prepMins", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("cookMins", TableInfo.Column("cookMins", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("totalMins", TableInfo.Column("totalMins", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("servings", TableInfo.Column("servings", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("defaultMealTag", TableInfo.Column("defaultMealTag", "TEXT", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("imageUrl", TableInfo.Column("imageUrl", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("sourceUrl", TableInfo.Column("sourceUrl", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("sourcePlatform", TableInfo.Column("sourcePlatform", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("genresCsv", TableInfo.Column("genresCsv", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("ingredientsJson", TableInfo.Column("ingredientsJson", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("missingCount", TableInfo.Column("missingCount", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("isSaved", TableInfo.Column("isSaved", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipes.put("createdAt", TableInfo.Column("createdAt", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRecipes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesRecipes: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoRecipes: TableInfo = TableInfo("recipes", _columnsRecipes, _foreignKeysRecipes,
            _indicesRecipes)
        val _existingRecipes: TableInfo = read(connection, "recipes")
        if (!_infoRecipes.equals(_existingRecipes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |recipes(com.mealmap.app.data.local.RecipeEntity).
              | Expected:
              |""".trimMargin() + _infoRecipes + """
              |
              | Found:
              |""".trimMargin() + _existingRecipes)
        }
        val _columnsScheduleBlocks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsScheduleBlocks.put("id", TableInfo.Column("id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("userId", TableInfo.Column("userId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("recipeId", TableInfo.Column("recipeId", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("recipeTitle", TableInfo.Column("recipeTitle", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("recipeImageUrl", TableInfo.Column("recipeImageUrl", "TEXT",
            false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("scheduledDate", TableInfo.Column("scheduledDate", "TEXT", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("startHour", TableInfo.Column("startHour", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("durationMins", TableInfo.Column("durationMins", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("mealTag", TableInfo.Column("mealTag", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("isLeftover", TableInfo.Column("isLeftover", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("isCooked", TableInfo.Column("isCooked", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsScheduleBlocks.put("createdAt", TableInfo.Column("createdAt", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysScheduleBlocks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesScheduleBlocks: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoScheduleBlocks: TableInfo = TableInfo("schedule_blocks", _columnsScheduleBlocks,
            _foreignKeysScheduleBlocks, _indicesScheduleBlocks)
        val _existingScheduleBlocks: TableInfo = read(connection, "schedule_blocks")
        if (!_infoScheduleBlocks.equals(_existingScheduleBlocks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |schedule_blocks(com.mealmap.app.data.local.ScheduleBlockEntity).
              | Expected:
              |""".trimMargin() + _infoScheduleBlocks + """
              |
              | Found:
              |""".trimMargin() + _existingScheduleBlocks)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "fridge_items", "recipes",
        "schedule_blocks")
  }

  public override fun clearAllTables() {
    super.performClear(false, "fridge_items", "recipes", "schedule_blocks")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(FridgeDao::class, FridgeDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(RecipeDao::class, RecipeDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ScheduleDao::class, ScheduleDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun fridgeDao(): FridgeDao = _fridgeDao.value

  public override fun recipeDao(): RecipeDao = _recipeDao.value

  public override fun scheduleDao(): ScheduleDao = _scheduleDao.value
}
