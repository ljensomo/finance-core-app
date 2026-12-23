package com.financecore.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.financecore.app.data.local.entity.TransactionEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TransactionDao_Impl implements TransactionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TransactionEntity> __insertionAdapterOfTransactionEntity;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  public TransactionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTransactionEntity = new EntityInsertionAdapter<TransactionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `transactions` (`uuid`,`type`,`amount`,`date`,`description`,`category_uuid`,`budget_uuid`,`budget_item_uuid`,`version`,`updated_at`,`deleted_at`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionEntity entity) {
        statement.bindString(1, entity.getUuid());
        statement.bindLong(2, entity.getType());
        statement.bindDouble(3, entity.getAmount());
        statement.bindString(4, entity.getDate());
        if (entity.getDescription() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getDescription());
        }
        if (entity.getCategoryUuid() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getCategoryUuid());
        }
        if (entity.getBudgetUuid() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getBudgetUuid());
        }
        if (entity.getBudgetItemUuid() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getBudgetItemUuid());
        }
        statement.bindLong(9, entity.getVersion());
        statement.bindString(10, entity.getUpdatedAt());
        if (entity.getDeletedAt() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getDeletedAt());
        }
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE transactions SET deleted_at = ?, updated_at = ? WHERE uuid = ?";
        return _query;
      }
    };
  }

  @Override
  public Object upsert(final TransactionEntity transaction,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTransactionEntity.insert(transaction);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object softDelete(final String uuid, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSoftDelete.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, deletedAt);
        _argIndex = 2;
        _stmt.bindString(_argIndex, deletedAt);
        _argIndex = 3;
        _stmt.bindString(_argIndex, uuid);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSoftDelete.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TransactionEntity>> observeAll() {
    final String _sql = "SELECT * FROM transactions WHERE deleted_at IS NULL ORDER BY date DESC, updated_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"transactions"}, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfCategoryUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "category_uuid");
          final int _cursorIndexOfBudgetUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_uuid");
          final int _cursorIndexOfBudgetItemUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_item_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final int _tmpType;
            _tmpType = _cursor.getInt(_cursorIndexOfType);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpCategoryUuid;
            if (_cursor.isNull(_cursorIndexOfCategoryUuid)) {
              _tmpCategoryUuid = null;
            } else {
              _tmpCategoryUuid = _cursor.getString(_cursorIndexOfCategoryUuid);
            }
            final String _tmpBudgetUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetUuid)) {
              _tmpBudgetUuid = null;
            } else {
              _tmpBudgetUuid = _cursor.getString(_cursorIndexOfBudgetUuid);
            }
            final String _tmpBudgetItemUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetItemUuid)) {
              _tmpBudgetItemUuid = null;
            } else {
              _tmpBudgetItemUuid = _cursor.getString(_cursorIndexOfBudgetItemUuid);
            }
            final long _tmpVersion;
            _tmpVersion = _cursor.getLong(_cursorIndexOfVersion);
            final String _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            final String _tmpDeletedAt;
            if (_cursor.isNull(_cursorIndexOfDeletedAt)) {
              _tmpDeletedAt = null;
            } else {
              _tmpDeletedAt = _cursor.getString(_cursorIndexOfDeletedAt);
            }
            _item = new TransactionEntity(_tmpUuid,_tmpType,_tmpAmount,_tmpDate,_tmpDescription,_tmpCategoryUuid,_tmpBudgetUuid,_tmpBudgetItemUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getByUuid(final String uuid,
      final Continuation<? super TransactionEntity> $completion) {
    final String _sql = "SELECT * FROM transactions WHERE uuid = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, uuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<TransactionEntity>() {
      @Override
      @Nullable
      public TransactionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfCategoryUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "category_uuid");
          final int _cursorIndexOfBudgetUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_uuid");
          final int _cursorIndexOfBudgetItemUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_item_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final TransactionEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final int _tmpType;
            _tmpType = _cursor.getInt(_cursorIndexOfType);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpCategoryUuid;
            if (_cursor.isNull(_cursorIndexOfCategoryUuid)) {
              _tmpCategoryUuid = null;
            } else {
              _tmpCategoryUuid = _cursor.getString(_cursorIndexOfCategoryUuid);
            }
            final String _tmpBudgetUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetUuid)) {
              _tmpBudgetUuid = null;
            } else {
              _tmpBudgetUuid = _cursor.getString(_cursorIndexOfBudgetUuid);
            }
            final String _tmpBudgetItemUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetItemUuid)) {
              _tmpBudgetItemUuid = null;
            } else {
              _tmpBudgetItemUuid = _cursor.getString(_cursorIndexOfBudgetItemUuid);
            }
            final long _tmpVersion;
            _tmpVersion = _cursor.getLong(_cursorIndexOfVersion);
            final String _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            final String _tmpDeletedAt;
            if (_cursor.isNull(_cursorIndexOfDeletedAt)) {
              _tmpDeletedAt = null;
            } else {
              _tmpDeletedAt = _cursor.getString(_cursorIndexOfDeletedAt);
            }
            _result = new TransactionEntity(_tmpUuid,_tmpType,_tmpAmount,_tmpDate,_tmpDescription,_tmpCategoryUuid,_tmpBudgetUuid,_tmpBudgetItemUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getActiveByCategory(final String categoryUuid,
      final Continuation<? super List<TransactionEntity>> $completion) {
    final String _sql = "SELECT * FROM transactions WHERE deleted_at IS NULL AND category_uuid = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, categoryUuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfCategoryUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "category_uuid");
          final int _cursorIndexOfBudgetUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_uuid");
          final int _cursorIndexOfBudgetItemUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_item_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final int _tmpType;
            _tmpType = _cursor.getInt(_cursorIndexOfType);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpCategoryUuid;
            if (_cursor.isNull(_cursorIndexOfCategoryUuid)) {
              _tmpCategoryUuid = null;
            } else {
              _tmpCategoryUuid = _cursor.getString(_cursorIndexOfCategoryUuid);
            }
            final String _tmpBudgetUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetUuid)) {
              _tmpBudgetUuid = null;
            } else {
              _tmpBudgetUuid = _cursor.getString(_cursorIndexOfBudgetUuid);
            }
            final String _tmpBudgetItemUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetItemUuid)) {
              _tmpBudgetItemUuid = null;
            } else {
              _tmpBudgetItemUuid = _cursor.getString(_cursorIndexOfBudgetItemUuid);
            }
            final long _tmpVersion;
            _tmpVersion = _cursor.getLong(_cursorIndexOfVersion);
            final String _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            final String _tmpDeletedAt;
            if (_cursor.isNull(_cursorIndexOfDeletedAt)) {
              _tmpDeletedAt = null;
            } else {
              _tmpDeletedAt = _cursor.getString(_cursorIndexOfDeletedAt);
            }
            _item = new TransactionEntity(_tmpUuid,_tmpType,_tmpAmount,_tmpDate,_tmpDescription,_tmpCategoryUuid,_tmpBudgetUuid,_tmpBudgetItemUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getActiveByBudget(final String budgetUuid,
      final Continuation<? super List<TransactionEntity>> $completion) {
    final String _sql = "SELECT * FROM transactions WHERE deleted_at IS NULL AND budget_uuid = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, budgetUuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfCategoryUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "category_uuid");
          final int _cursorIndexOfBudgetUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_uuid");
          final int _cursorIndexOfBudgetItemUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_item_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final int _tmpType;
            _tmpType = _cursor.getInt(_cursorIndexOfType);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpCategoryUuid;
            if (_cursor.isNull(_cursorIndexOfCategoryUuid)) {
              _tmpCategoryUuid = null;
            } else {
              _tmpCategoryUuid = _cursor.getString(_cursorIndexOfCategoryUuid);
            }
            final String _tmpBudgetUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetUuid)) {
              _tmpBudgetUuid = null;
            } else {
              _tmpBudgetUuid = _cursor.getString(_cursorIndexOfBudgetUuid);
            }
            final String _tmpBudgetItemUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetItemUuid)) {
              _tmpBudgetItemUuid = null;
            } else {
              _tmpBudgetItemUuid = _cursor.getString(_cursorIndexOfBudgetItemUuid);
            }
            final long _tmpVersion;
            _tmpVersion = _cursor.getLong(_cursorIndexOfVersion);
            final String _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            final String _tmpDeletedAt;
            if (_cursor.isNull(_cursorIndexOfDeletedAt)) {
              _tmpDeletedAt = null;
            } else {
              _tmpDeletedAt = _cursor.getString(_cursorIndexOfDeletedAt);
            }
            _item = new TransactionEntity(_tmpUuid,_tmpType,_tmpAmount,_tmpDate,_tmpDescription,_tmpCategoryUuid,_tmpBudgetUuid,_tmpBudgetItemUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getActiveByBudgetItem(final String budgetItemUuid,
      final Continuation<? super List<TransactionEntity>> $completion) {
    final String _sql = "SELECT * FROM transactions WHERE deleted_at IS NULL AND budget_item_uuid = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, budgetItemUuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TransactionEntity>>() {
      @Override
      @NonNull
      public List<TransactionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfCategoryUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "category_uuid");
          final int _cursorIndexOfBudgetUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_uuid");
          final int _cursorIndexOfBudgetItemUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_item_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<TransactionEntity> _result = new ArrayList<TransactionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final int _tmpType;
            _tmpType = _cursor.getInt(_cursorIndexOfType);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpDate;
            _tmpDate = _cursor.getString(_cursorIndexOfDate);
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpCategoryUuid;
            if (_cursor.isNull(_cursorIndexOfCategoryUuid)) {
              _tmpCategoryUuid = null;
            } else {
              _tmpCategoryUuid = _cursor.getString(_cursorIndexOfCategoryUuid);
            }
            final String _tmpBudgetUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetUuid)) {
              _tmpBudgetUuid = null;
            } else {
              _tmpBudgetUuid = _cursor.getString(_cursorIndexOfBudgetUuid);
            }
            final String _tmpBudgetItemUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetItemUuid)) {
              _tmpBudgetItemUuid = null;
            } else {
              _tmpBudgetItemUuid = _cursor.getString(_cursorIndexOfBudgetItemUuid);
            }
            final long _tmpVersion;
            _tmpVersion = _cursor.getLong(_cursorIndexOfVersion);
            final String _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            final String _tmpDeletedAt;
            if (_cursor.isNull(_cursorIndexOfDeletedAt)) {
              _tmpDeletedAt = null;
            } else {
              _tmpDeletedAt = _cursor.getString(_cursorIndexOfDeletedAt);
            }
            _item = new TransactionEntity(_tmpUuid,_tmpType,_tmpAmount,_tmpDate,_tmpDescription,_tmpCategoryUuid,_tmpBudgetUuid,_tmpBudgetItemUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
