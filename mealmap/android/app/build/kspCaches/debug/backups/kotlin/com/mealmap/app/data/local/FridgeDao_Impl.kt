package com.mealmap.app.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Double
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
public class FridgeDao_Impl(
  __db: RoomDatabase,
) : FridgeDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfFridgeItemEntity: EntityInsertAdapter<FridgeItemEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfFridgeItemEntity = object : EntityInsertAdapter<FridgeItemEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `fridge_items` (`ingredientId`,`id`,`userId`,`ingredientName`,`category`,`baseUnit`,`defaultStep`,`quantity`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: FridgeItemEntity) {
        statement.bindText(1, entity.ingredientId)
        statement.bindText(2, entity.id)
        statement.bindText(3, entity.userId)
        statement.bindText(4, entity.ingredientName)
        statement.bindText(5, entity.category)
        statement.bindText(6, entity.baseUnit)
        statement.bindDouble(7, entity.defaultStep)
        statement.bindDouble(8, entity.quantity)
        statement.bindText(9, entity.updatedAt)
      }
    }
  }

  public override suspend fun insertAll(items: List<FridgeItemEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfFridgeItemEntity.insert(_connection, items)
  }

  public override suspend fun replaceAll(items: List<FridgeItemEntity>): Unit =
      performInTransactionSuspending(__db) {
    super@FridgeDao_Impl.replaceAll(items)
  }

  public override fun observeAll(): Flow<List<FridgeItemEntity>> {
    val _sql: String = "SELECT * FROM fridge_items ORDER BY category, ingredientName"
    return createFlow(__db, false, arrayOf("fridge_items")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfIngredientId: Int = getColumnIndexOrThrow(_stmt, "ingredientId")
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUserId: Int = getColumnIndexOrThrow(_stmt, "userId")
        val _columnIndexOfIngredientName: Int = getColumnIndexOrThrow(_stmt, "ingredientName")
        val _columnIndexOfCategory: Int = getColumnIndexOrThrow(_stmt, "category")
        val _columnIndexOfBaseUnit: Int = getColumnIndexOrThrow(_stmt, "baseUnit")
        val _columnIndexOfDefaultStep: Int = getColumnIndexOrThrow(_stmt, "defaultStep")
        val _columnIndexOfQuantity: Int = getColumnIndexOrThrow(_stmt, "quantity")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<FridgeItemEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FridgeItemEntity
          val _tmpIngredientId: String
          _tmpIngredientId = _stmt.getText(_columnIndexOfIngredientId)
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpUserId: String
          _tmpUserId = _stmt.getText(_columnIndexOfUserId)
          val _tmpIngredientName: String
          _tmpIngredientName = _stmt.getText(_columnIndexOfIngredientName)
          val _tmpCategory: String
          _tmpCategory = _stmt.getText(_columnIndexOfCategory)
          val _tmpBaseUnit: String
          _tmpBaseUnit = _stmt.getText(_columnIndexOfBaseUnit)
          val _tmpDefaultStep: Double
          _tmpDefaultStep = _stmt.getDouble(_columnIndexOfDefaultStep)
          val _tmpQuantity: Double
          _tmpQuantity = _stmt.getDouble(_columnIndexOfQuantity)
          val _tmpUpdatedAt: String
          _tmpUpdatedAt = _stmt.getText(_columnIndexOfUpdatedAt)
          _item =
              FridgeItemEntity(_tmpIngredientId,_tmpId,_tmpUserId,_tmpIngredientName,_tmpCategory,_tmpBaseUnit,_tmpDefaultStep,_tmpQuantity,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAll() {
    val _sql: String = "DELETE FROM fridge_items"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
