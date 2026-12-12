package com.mealmap.app.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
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
public class ScheduleDao_Impl(
  __db: RoomDatabase,
) : ScheduleDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfScheduleBlockEntity: EntityInsertAdapter<ScheduleBlockEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfScheduleBlockEntity = object : EntityInsertAdapter<ScheduleBlockEntity>()
        {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `schedule_blocks` (`id`,`userId`,`recipeId`,`recipeTitle`,`recipeImageUrl`,`scheduledDate`,`startHour`,`durationMins`,`mealTag`,`isLeftover`,`isCooked`,`createdAt`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ScheduleBlockEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.userId)
        statement.bindText(3, entity.recipeId)
        statement.bindText(4, entity.recipeTitle)
        val _tmpRecipeImageUrl: String? = entity.recipeImageUrl
        if (_tmpRecipeImageUrl == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpRecipeImageUrl)
        }
        statement.bindText(6, entity.scheduledDate)
        statement.bindDouble(7, entity.startHour)
        statement.bindLong(8, entity.durationMins.toLong())
        val _tmpMealTag: String? = entity.mealTag
        if (_tmpMealTag == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpMealTag)
        }
        val _tmp: Int = if (entity.isLeftover) 1 else 0
        statement.bindLong(10, _tmp.toLong())
        val _tmp_1: Int = if (entity.isCooked) 1 else 0
        statement.bindLong(11, _tmp_1.toLong())
        statement.bindText(12, entity.createdAt)
      }
    }
  }

  public override suspend fun upsertAll(blocks: List<ScheduleBlockEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfScheduleBlockEntity.insert(_connection, blocks)
  }

  public override suspend fun replaceRange(
    startDate: String,
    endDate: String,
    blocks: List<ScheduleBlockEntity>,
  ): Unit = performInTransactionSuspending(__db) {
    super@ScheduleDao_Impl.replaceRange(startDate, endDate, blocks)
  }

  public override fun observeRange(startDate: String, endDate: String):
      Flow<List<ScheduleBlockEntity>> {
    val _sql: String =
        "SELECT * FROM schedule_blocks WHERE scheduledDate BETWEEN ? AND ? ORDER BY scheduledDate, startHour"
    return createFlow(__db, false, arrayOf("schedule_blocks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, startDate)
        _argIndex = 2
        _stmt.bindText(_argIndex, endDate)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfUserId: Int = getColumnIndexOrThrow(_stmt, "userId")
        val _columnIndexOfRecipeId: Int = getColumnIndexOrThrow(_stmt, "recipeId")
        val _columnIndexOfRecipeTitle: Int = getColumnIndexOrThrow(_stmt, "recipeTitle")
        val _columnIndexOfRecipeImageUrl: Int = getColumnIndexOrThrow(_stmt, "recipeImageUrl")
        val _columnIndexOfScheduledDate: Int = getColumnIndexOrThrow(_stmt, "scheduledDate")
        val _columnIndexOfStartHour: Int = getColumnIndexOrThrow(_stmt, "startHour")
        val _columnIndexOfDurationMins: Int = getColumnIndexOrThrow(_stmt, "durationMins")
        val _columnIndexOfMealTag: Int = getColumnIndexOrThrow(_stmt, "mealTag")
        val _columnIndexOfIsLeftover: Int = getColumnIndexOrThrow(_stmt, "isLeftover")
        val _columnIndexOfIsCooked: Int = getColumnIndexOrThrow(_stmt, "isCooked")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<ScheduleBlockEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ScheduleBlockEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpUserId: String
          _tmpUserId = _stmt.getText(_columnIndexOfUserId)
          val _tmpRecipeId: String
          _tmpRecipeId = _stmt.getText(_columnIndexOfRecipeId)
          val _tmpRecipeTitle: String
          _tmpRecipeTitle = _stmt.getText(_columnIndexOfRecipeTitle)
          val _tmpRecipeImageUrl: String?
          if (_stmt.isNull(_columnIndexOfRecipeImageUrl)) {
            _tmpRecipeImageUrl = null
          } else {
            _tmpRecipeImageUrl = _stmt.getText(_columnIndexOfRecipeImageUrl)
          }
          val _tmpScheduledDate: String
          _tmpScheduledDate = _stmt.getText(_columnIndexOfScheduledDate)
          val _tmpStartHour: Double
          _tmpStartHour = _stmt.getDouble(_columnIndexOfStartHour)
          val _tmpDurationMins: Int
          _tmpDurationMins = _stmt.getLong(_columnIndexOfDurationMins).toInt()
          val _tmpMealTag: String?
          if (_stmt.isNull(_columnIndexOfMealTag)) {
            _tmpMealTag = null
          } else {
            _tmpMealTag = _stmt.getText(_columnIndexOfMealTag)
          }
          val _tmpIsLeftover: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsLeftover).toInt()
          _tmpIsLeftover = _tmp != 0
          val _tmpIsCooked: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsCooked).toInt()
          _tmpIsCooked = _tmp_1 != 0
          val _tmpCreatedAt: String
          _tmpCreatedAt = _stmt.getText(_columnIndexOfCreatedAt)
          _item =
              ScheduleBlockEntity(_tmpId,_tmpUserId,_tmpRecipeId,_tmpRecipeTitle,_tmpRecipeImageUrl,_tmpScheduledDate,_tmpStartHour,_tmpDurationMins,_tmpMealTag,_tmpIsLeftover,_tmpIsCooked,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearRange(startDate: String, endDate: String) {
    val _sql: String = "DELETE FROM schedule_blocks WHERE scheduledDate BETWEEN ? AND ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, startDate)
        _argIndex = 2
        _stmt.bindText(_argIndex, endDate)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: String) {
    val _sql: String = "DELETE FROM schedule_blocks WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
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
