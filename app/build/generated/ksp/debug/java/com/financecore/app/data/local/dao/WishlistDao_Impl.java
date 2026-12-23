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
import com.financecore.app.data.local.entity.WishlistCategoryEntity;
import com.financecore.app.data.local.entity.WishlistEntity;
import com.financecore.app.data.local.entity.WishlistGroupEntity;
import com.financecore.app.data.local.entity.WishlistSavingEntity;
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Integer;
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
public final class WishlistDao_Impl implements WishlistDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<WishlistGroupEntity> __insertionAdapterOfWishlistGroupEntity;

  private final EntityInsertionAdapter<WishlistEntity> __insertionAdapterOfWishlistEntity;

  private final EntityInsertionAdapter<WishlistSavingEntity> __insertionAdapterOfWishlistSavingEntity;

  private final SharedSQLiteStatement __preparedStmtOfSoftDeleteGroup;

  private final SharedSQLiteStatement __preparedStmtOfSoftDeleteWishlist;

  private final SharedSQLiteStatement __preparedStmtOfSoftDeleteSaving;

  public WishlistDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfWishlistGroupEntity = new EntityInsertionAdapter<WishlistGroupEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `wishlist_groups` (`uuid`,`name`,`type`,`target_date`,`notes`,`is_active`,`budget_uuid`,`category_uuid`,`budget_item_uuid`,`version`,`updated_at`,`deleted_at`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WishlistGroupEntity entity) {
        statement.bindString(1, entity.getUuid());
        statement.bindString(2, entity.getName());
        if (entity.getType() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getType());
        }
        if (entity.getTargetDate() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getTargetDate());
        }
        if (entity.getNotes() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getNotes());
        }
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(6, _tmp);
        if (entity.getBudgetUuid() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getBudgetUuid());
        }
        if (entity.getCategoryUuid() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getCategoryUuid());
        }
        if (entity.getBudgetItemUuid() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getBudgetItemUuid());
        }
        statement.bindLong(10, entity.getVersion());
        statement.bindString(11, entity.getUpdatedAt());
        if (entity.getDeletedAt() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getDeletedAt());
        }
      }
    };
    this.__insertionAdapterOfWishlistEntity = new EntityInsertionAdapter<WishlistEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `wishlists` (`uuid`,`type`,`item`,`category`,`wishlist_category_id`,`priority`,`status`,`estimated_cost`,`saved_amount`,`actual_cost`,`target_date`,`end_date`,`completed_at`,`notes`,`wishlist_group_uuid`,`expense_uuid`,`version`,`updated_at`,`deleted_at`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WishlistEntity entity) {
        statement.bindString(1, entity.getUuid());
        statement.bindLong(2, entity.getType());
        statement.bindString(3, entity.getItem());
        statement.bindLong(4, entity.getCategory());
        if (entity.getWishlistCategoryId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getWishlistCategoryId());
        }
        statement.bindLong(6, entity.getPriority());
        statement.bindLong(7, entity.getStatus());
        statement.bindDouble(8, entity.getEstimatedCost());
        statement.bindDouble(9, entity.getSavedAmount());
        if (entity.getActualCost() == null) {
          statement.bindNull(10);
        } else {
          statement.bindDouble(10, entity.getActualCost());
        }
        if (entity.getTargetDate() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getTargetDate());
        }
        if (entity.getEndDate() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getEndDate());
        }
        if (entity.getCompletedAt() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getCompletedAt());
        }
        if (entity.getNotes() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getNotes());
        }
        if (entity.getWishlistGroupUuid() == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.getWishlistGroupUuid());
        }
        if (entity.getExpenseUuid() == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.getExpenseUuid());
        }
        statement.bindLong(17, entity.getVersion());
        statement.bindString(18, entity.getUpdatedAt());
        if (entity.getDeletedAt() == null) {
          statement.bindNull(19);
        } else {
          statement.bindString(19, entity.getDeletedAt());
        }
      }
    };
    this.__insertionAdapterOfWishlistSavingEntity = new EntityInsertionAdapter<WishlistSavingEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `wishlist_savings` (`uuid`,`wishlist_uuid`,`amount`,`remarks`,`created_at`,`version`,`updated_at`,`deleted_at`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WishlistSavingEntity entity) {
        statement.bindString(1, entity.getUuid());
        statement.bindString(2, entity.getWishlistUuid());
        statement.bindDouble(3, entity.getAmount());
        if (entity.getRemarks() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getRemarks());
        }
        statement.bindString(5, entity.getCreatedAt());
        statement.bindLong(6, entity.getVersion());
        statement.bindString(7, entity.getUpdatedAt());
        if (entity.getDeletedAt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getDeletedAt());
        }
      }
    };
    this.__preparedStmtOfSoftDeleteGroup = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE wishlist_groups SET deleted_at = ?, updated_at = ? WHERE uuid = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSoftDeleteWishlist = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE wishlists SET deleted_at = ?, updated_at = ? WHERE uuid = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSoftDeleteSaving = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE wishlist_savings SET deleted_at = ?, updated_at = ? WHERE uuid = ?";
        return _query;
      }
    };
  }

  @Override
  public Object upsertGroup(final WishlistGroupEntity group,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWishlistGroupEntity.insert(group);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertWishlist(final WishlistEntity wishlist,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWishlistEntity.insert(wishlist);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertSaving(final WishlistSavingEntity saving,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWishlistSavingEntity.insert(saving);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object softDeleteGroup(final String uuid, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSoftDeleteGroup.acquire();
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
          __preparedStmtOfSoftDeleteGroup.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object softDeleteWishlist(final String uuid, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSoftDeleteWishlist.acquire();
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
          __preparedStmtOfSoftDeleteWishlist.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object softDeleteSaving(final String uuid, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSoftDeleteSaving.acquire();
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
          __preparedStmtOfSoftDeleteSaving.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<WishlistCategoryEntity>> observeCategories() {
    final String _sql = "SELECT * FROM wishlist_categories WHERE deleted_at IS NULL AND status = 1 ORDER BY type ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"wishlist_categories"}, new Callable<List<WishlistCategoryEntity>>() {
      @Override
      @NonNull
      public List<WishlistCategoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfIcon = CursorUtil.getColumnIndexOrThrow(_cursor, "icon");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<WishlistCategoryEntity> _result = new ArrayList<WishlistCategoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WishlistCategoryEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final int _tmpType;
            _tmpType = _cursor.getInt(_cursorIndexOfType);
            final String _tmpIcon;
            if (_cursor.isNull(_cursorIndexOfIcon)) {
              _tmpIcon = null;
            } else {
              _tmpIcon = _cursor.getString(_cursorIndexOfIcon);
            }
            final int _tmpStatus;
            _tmpStatus = _cursor.getInt(_cursorIndexOfStatus);
            final String _tmpUpdatedAt;
            if (_cursor.isNull(_cursorIndexOfUpdatedAt)) {
              _tmpUpdatedAt = null;
            } else {
              _tmpUpdatedAt = _cursor.getString(_cursorIndexOfUpdatedAt);
            }
            final String _tmpDeletedAt;
            if (_cursor.isNull(_cursorIndexOfDeletedAt)) {
              _tmpDeletedAt = null;
            } else {
              _tmpDeletedAt = _cursor.getString(_cursorIndexOfDeletedAt);
            }
            _item = new WishlistCategoryEntity(_tmpId,_tmpName,_tmpType,_tmpIcon,_tmpStatus,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Flow<List<WishlistGroupEntity>> observeGroups() {
    final String _sql = "SELECT * FROM wishlist_groups WHERE deleted_at IS NULL ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"wishlist_groups"}, new Callable<List<WishlistGroupEntity>>() {
      @Override
      @NonNull
      public List<WishlistGroupEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfTargetDate = CursorUtil.getColumnIndexOrThrow(_cursor, "target_date");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_active");
          final int _cursorIndexOfBudgetUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_uuid");
          final int _cursorIndexOfCategoryUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "category_uuid");
          final int _cursorIndexOfBudgetItemUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_item_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<WishlistGroupEntity> _result = new ArrayList<WishlistGroupEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WishlistGroupEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Integer _tmpType;
            if (_cursor.isNull(_cursorIndexOfType)) {
              _tmpType = null;
            } else {
              _tmpType = _cursor.getInt(_cursorIndexOfType);
            }
            final String _tmpTargetDate;
            if (_cursor.isNull(_cursorIndexOfTargetDate)) {
              _tmpTargetDate = null;
            } else {
              _tmpTargetDate = _cursor.getString(_cursorIndexOfTargetDate);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final String _tmpBudgetUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetUuid)) {
              _tmpBudgetUuid = null;
            } else {
              _tmpBudgetUuid = _cursor.getString(_cursorIndexOfBudgetUuid);
            }
            final String _tmpCategoryUuid;
            if (_cursor.isNull(_cursorIndexOfCategoryUuid)) {
              _tmpCategoryUuid = null;
            } else {
              _tmpCategoryUuid = _cursor.getString(_cursorIndexOfCategoryUuid);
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
            _item = new WishlistGroupEntity(_tmpUuid,_tmpName,_tmpType,_tmpTargetDate,_tmpNotes,_tmpIsActive,_tmpBudgetUuid,_tmpCategoryUuid,_tmpBudgetItemUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Object getGroupByUuid(final String uuid,
      final Continuation<? super WishlistGroupEntity> $completion) {
    final String _sql = "SELECT * FROM wishlist_groups WHERE uuid = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, uuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<WishlistGroupEntity>() {
      @Override
      @Nullable
      public WishlistGroupEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfTargetDate = CursorUtil.getColumnIndexOrThrow(_cursor, "target_date");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_active");
          final int _cursorIndexOfBudgetUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_uuid");
          final int _cursorIndexOfCategoryUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "category_uuid");
          final int _cursorIndexOfBudgetItemUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_item_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final WishlistGroupEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Integer _tmpType;
            if (_cursor.isNull(_cursorIndexOfType)) {
              _tmpType = null;
            } else {
              _tmpType = _cursor.getInt(_cursorIndexOfType);
            }
            final String _tmpTargetDate;
            if (_cursor.isNull(_cursorIndexOfTargetDate)) {
              _tmpTargetDate = null;
            } else {
              _tmpTargetDate = _cursor.getString(_cursorIndexOfTargetDate);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final String _tmpBudgetUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetUuid)) {
              _tmpBudgetUuid = null;
            } else {
              _tmpBudgetUuid = _cursor.getString(_cursorIndexOfBudgetUuid);
            }
            final String _tmpCategoryUuid;
            if (_cursor.isNull(_cursorIndexOfCategoryUuid)) {
              _tmpCategoryUuid = null;
            } else {
              _tmpCategoryUuid = _cursor.getString(_cursorIndexOfCategoryUuid);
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
            _result = new WishlistGroupEntity(_tmpUuid,_tmpName,_tmpType,_tmpTargetDate,_tmpNotes,_tmpIsActive,_tmpBudgetUuid,_tmpCategoryUuid,_tmpBudgetItemUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Object findGroupByName(final String name,
      final Continuation<? super WishlistGroupEntity> $completion) {
    final String _sql = "SELECT * FROM wishlist_groups WHERE deleted_at IS NULL AND LOWER(name) = LOWER(?) LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, name);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<WishlistGroupEntity>() {
      @Override
      @Nullable
      public WishlistGroupEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfTargetDate = CursorUtil.getColumnIndexOrThrow(_cursor, "target_date");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_active");
          final int _cursorIndexOfBudgetUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_uuid");
          final int _cursorIndexOfCategoryUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "category_uuid");
          final int _cursorIndexOfBudgetItemUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_item_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final WishlistGroupEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Integer _tmpType;
            if (_cursor.isNull(_cursorIndexOfType)) {
              _tmpType = null;
            } else {
              _tmpType = _cursor.getInt(_cursorIndexOfType);
            }
            final String _tmpTargetDate;
            if (_cursor.isNull(_cursorIndexOfTargetDate)) {
              _tmpTargetDate = null;
            } else {
              _tmpTargetDate = _cursor.getString(_cursorIndexOfTargetDate);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final String _tmpBudgetUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetUuid)) {
              _tmpBudgetUuid = null;
            } else {
              _tmpBudgetUuid = _cursor.getString(_cursorIndexOfBudgetUuid);
            }
            final String _tmpCategoryUuid;
            if (_cursor.isNull(_cursorIndexOfCategoryUuid)) {
              _tmpCategoryUuid = null;
            } else {
              _tmpCategoryUuid = _cursor.getString(_cursorIndexOfCategoryUuid);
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
            _result = new WishlistGroupEntity(_tmpUuid,_tmpName,_tmpType,_tmpTargetDate,_tmpNotes,_tmpIsActive,_tmpBudgetUuid,_tmpCategoryUuid,_tmpBudgetItemUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Object getGroupsByBudget(final String budgetUuid,
      final Continuation<? super List<WishlistGroupEntity>> $completion) {
    final String _sql = "SELECT * FROM wishlist_groups WHERE deleted_at IS NULL AND budget_uuid = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, budgetUuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WishlistGroupEntity>>() {
      @Override
      @NonNull
      public List<WishlistGroupEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfTargetDate = CursorUtil.getColumnIndexOrThrow(_cursor, "target_date");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_active");
          final int _cursorIndexOfBudgetUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_uuid");
          final int _cursorIndexOfCategoryUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "category_uuid");
          final int _cursorIndexOfBudgetItemUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_item_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<WishlistGroupEntity> _result = new ArrayList<WishlistGroupEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WishlistGroupEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Integer _tmpType;
            if (_cursor.isNull(_cursorIndexOfType)) {
              _tmpType = null;
            } else {
              _tmpType = _cursor.getInt(_cursorIndexOfType);
            }
            final String _tmpTargetDate;
            if (_cursor.isNull(_cursorIndexOfTargetDate)) {
              _tmpTargetDate = null;
            } else {
              _tmpTargetDate = _cursor.getString(_cursorIndexOfTargetDate);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final String _tmpBudgetUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetUuid)) {
              _tmpBudgetUuid = null;
            } else {
              _tmpBudgetUuid = _cursor.getString(_cursorIndexOfBudgetUuid);
            }
            final String _tmpCategoryUuid;
            if (_cursor.isNull(_cursorIndexOfCategoryUuid)) {
              _tmpCategoryUuid = null;
            } else {
              _tmpCategoryUuid = _cursor.getString(_cursorIndexOfCategoryUuid);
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
            _item = new WishlistGroupEntity(_tmpUuid,_tmpName,_tmpType,_tmpTargetDate,_tmpNotes,_tmpIsActive,_tmpBudgetUuid,_tmpCategoryUuid,_tmpBudgetItemUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Object getGroupsByBudgetItem(final String budgetItemUuid,
      final Continuation<? super List<WishlistGroupEntity>> $completion) {
    final String _sql = "SELECT * FROM wishlist_groups WHERE deleted_at IS NULL AND budget_item_uuid = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, budgetItemUuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WishlistGroupEntity>>() {
      @Override
      @NonNull
      public List<WishlistGroupEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfTargetDate = CursorUtil.getColumnIndexOrThrow(_cursor, "target_date");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_active");
          final int _cursorIndexOfBudgetUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_uuid");
          final int _cursorIndexOfCategoryUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "category_uuid");
          final int _cursorIndexOfBudgetItemUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "budget_item_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<WishlistGroupEntity> _result = new ArrayList<WishlistGroupEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WishlistGroupEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final Integer _tmpType;
            if (_cursor.isNull(_cursorIndexOfType)) {
              _tmpType = null;
            } else {
              _tmpType = _cursor.getInt(_cursorIndexOfType);
            }
            final String _tmpTargetDate;
            if (_cursor.isNull(_cursorIndexOfTargetDate)) {
              _tmpTargetDate = null;
            } else {
              _tmpTargetDate = _cursor.getString(_cursorIndexOfTargetDate);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final String _tmpBudgetUuid;
            if (_cursor.isNull(_cursorIndexOfBudgetUuid)) {
              _tmpBudgetUuid = null;
            } else {
              _tmpBudgetUuid = _cursor.getString(_cursorIndexOfBudgetUuid);
            }
            final String _tmpCategoryUuid;
            if (_cursor.isNull(_cursorIndexOfCategoryUuid)) {
              _tmpCategoryUuid = null;
            } else {
              _tmpCategoryUuid = _cursor.getString(_cursorIndexOfCategoryUuid);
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
            _item = new WishlistGroupEntity(_tmpUuid,_tmpName,_tmpType,_tmpTargetDate,_tmpNotes,_tmpIsActive,_tmpBudgetUuid,_tmpCategoryUuid,_tmpBudgetItemUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Flow<List<WishlistEntity>> observeWishlists() {
    final String _sql = "\n"
            + "        SELECT * FROM wishlists\n"
            + "        WHERE deleted_at IS NULL\n"
            + "        ORDER BY CASE WHEN status = 3 THEN 1 ELSE 0 END ASC, priority ASC, updated_at DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"wishlists"}, new Callable<List<WishlistEntity>>() {
      @Override
      @NonNull
      public List<WishlistEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfItem = CursorUtil.getColumnIndexOrThrow(_cursor, "item");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfWishlistCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_category_id");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfEstimatedCost = CursorUtil.getColumnIndexOrThrow(_cursor, "estimated_cost");
          final int _cursorIndexOfSavedAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "saved_amount");
          final int _cursorIndexOfActualCost = CursorUtil.getColumnIndexOrThrow(_cursor, "actual_cost");
          final int _cursorIndexOfTargetDate = CursorUtil.getColumnIndexOrThrow(_cursor, "target_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completed_at");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfWishlistGroupUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_group_uuid");
          final int _cursorIndexOfExpenseUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "expense_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<WishlistEntity> _result = new ArrayList<WishlistEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WishlistEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final int _tmpType;
            _tmpType = _cursor.getInt(_cursorIndexOfType);
            final String _tmpItem;
            _tmpItem = _cursor.getString(_cursorIndexOfItem);
            final int _tmpCategory;
            _tmpCategory = _cursor.getInt(_cursorIndexOfCategory);
            final Integer _tmpWishlistCategoryId;
            if (_cursor.isNull(_cursorIndexOfWishlistCategoryId)) {
              _tmpWishlistCategoryId = null;
            } else {
              _tmpWishlistCategoryId = _cursor.getInt(_cursorIndexOfWishlistCategoryId);
            }
            final int _tmpPriority;
            _tmpPriority = _cursor.getInt(_cursorIndexOfPriority);
            final int _tmpStatus;
            _tmpStatus = _cursor.getInt(_cursorIndexOfStatus);
            final double _tmpEstimatedCost;
            _tmpEstimatedCost = _cursor.getDouble(_cursorIndexOfEstimatedCost);
            final double _tmpSavedAmount;
            _tmpSavedAmount = _cursor.getDouble(_cursorIndexOfSavedAmount);
            final Double _tmpActualCost;
            if (_cursor.isNull(_cursorIndexOfActualCost)) {
              _tmpActualCost = null;
            } else {
              _tmpActualCost = _cursor.getDouble(_cursorIndexOfActualCost);
            }
            final String _tmpTargetDate;
            if (_cursor.isNull(_cursorIndexOfTargetDate)) {
              _tmpTargetDate = null;
            } else {
              _tmpTargetDate = _cursor.getString(_cursorIndexOfTargetDate);
            }
            final String _tmpEndDate;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmpEndDate = null;
            } else {
              _tmpEndDate = _cursor.getString(_cursorIndexOfEndDate);
            }
            final String _tmpCompletedAt;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmpCompletedAt = null;
            } else {
              _tmpCompletedAt = _cursor.getString(_cursorIndexOfCompletedAt);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final String _tmpWishlistGroupUuid;
            if (_cursor.isNull(_cursorIndexOfWishlistGroupUuid)) {
              _tmpWishlistGroupUuid = null;
            } else {
              _tmpWishlistGroupUuid = _cursor.getString(_cursorIndexOfWishlistGroupUuid);
            }
            final String _tmpExpenseUuid;
            if (_cursor.isNull(_cursorIndexOfExpenseUuid)) {
              _tmpExpenseUuid = null;
            } else {
              _tmpExpenseUuid = _cursor.getString(_cursorIndexOfExpenseUuid);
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
            _item = new WishlistEntity(_tmpUuid,_tmpType,_tmpItem,_tmpCategory,_tmpWishlistCategoryId,_tmpPriority,_tmpStatus,_tmpEstimatedCost,_tmpSavedAmount,_tmpActualCost,_tmpTargetDate,_tmpEndDate,_tmpCompletedAt,_tmpNotes,_tmpWishlistGroupUuid,_tmpExpenseUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Object getWishlistByUuid(final String uuid,
      final Continuation<? super WishlistEntity> $completion) {
    final String _sql = "SELECT * FROM wishlists WHERE uuid = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, uuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<WishlistEntity>() {
      @Override
      @Nullable
      public WishlistEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfItem = CursorUtil.getColumnIndexOrThrow(_cursor, "item");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfWishlistCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_category_id");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfEstimatedCost = CursorUtil.getColumnIndexOrThrow(_cursor, "estimated_cost");
          final int _cursorIndexOfSavedAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "saved_amount");
          final int _cursorIndexOfActualCost = CursorUtil.getColumnIndexOrThrow(_cursor, "actual_cost");
          final int _cursorIndexOfTargetDate = CursorUtil.getColumnIndexOrThrow(_cursor, "target_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completed_at");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfWishlistGroupUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_group_uuid");
          final int _cursorIndexOfExpenseUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "expense_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final WishlistEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final int _tmpType;
            _tmpType = _cursor.getInt(_cursorIndexOfType);
            final String _tmpItem;
            _tmpItem = _cursor.getString(_cursorIndexOfItem);
            final int _tmpCategory;
            _tmpCategory = _cursor.getInt(_cursorIndexOfCategory);
            final Integer _tmpWishlistCategoryId;
            if (_cursor.isNull(_cursorIndexOfWishlistCategoryId)) {
              _tmpWishlistCategoryId = null;
            } else {
              _tmpWishlistCategoryId = _cursor.getInt(_cursorIndexOfWishlistCategoryId);
            }
            final int _tmpPriority;
            _tmpPriority = _cursor.getInt(_cursorIndexOfPriority);
            final int _tmpStatus;
            _tmpStatus = _cursor.getInt(_cursorIndexOfStatus);
            final double _tmpEstimatedCost;
            _tmpEstimatedCost = _cursor.getDouble(_cursorIndexOfEstimatedCost);
            final double _tmpSavedAmount;
            _tmpSavedAmount = _cursor.getDouble(_cursorIndexOfSavedAmount);
            final Double _tmpActualCost;
            if (_cursor.isNull(_cursorIndexOfActualCost)) {
              _tmpActualCost = null;
            } else {
              _tmpActualCost = _cursor.getDouble(_cursorIndexOfActualCost);
            }
            final String _tmpTargetDate;
            if (_cursor.isNull(_cursorIndexOfTargetDate)) {
              _tmpTargetDate = null;
            } else {
              _tmpTargetDate = _cursor.getString(_cursorIndexOfTargetDate);
            }
            final String _tmpEndDate;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmpEndDate = null;
            } else {
              _tmpEndDate = _cursor.getString(_cursorIndexOfEndDate);
            }
            final String _tmpCompletedAt;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmpCompletedAt = null;
            } else {
              _tmpCompletedAt = _cursor.getString(_cursorIndexOfCompletedAt);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final String _tmpWishlistGroupUuid;
            if (_cursor.isNull(_cursorIndexOfWishlistGroupUuid)) {
              _tmpWishlistGroupUuid = null;
            } else {
              _tmpWishlistGroupUuid = _cursor.getString(_cursorIndexOfWishlistGroupUuid);
            }
            final String _tmpExpenseUuid;
            if (_cursor.isNull(_cursorIndexOfExpenseUuid)) {
              _tmpExpenseUuid = null;
            } else {
              _tmpExpenseUuid = _cursor.getString(_cursorIndexOfExpenseUuid);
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
            _result = new WishlistEntity(_tmpUuid,_tmpType,_tmpItem,_tmpCategory,_tmpWishlistCategoryId,_tmpPriority,_tmpStatus,_tmpEstimatedCost,_tmpSavedAmount,_tmpActualCost,_tmpTargetDate,_tmpEndDate,_tmpCompletedAt,_tmpNotes,_tmpWishlistGroupUuid,_tmpExpenseUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Object getActiveByGroup(final String groupUuid,
      final Continuation<? super List<WishlistEntity>> $completion) {
    final String _sql = "SELECT * FROM wishlists WHERE deleted_at IS NULL AND wishlist_group_uuid = ? ORDER BY priority ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, groupUuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WishlistEntity>>() {
      @Override
      @NonNull
      public List<WishlistEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfItem = CursorUtil.getColumnIndexOrThrow(_cursor, "item");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfWishlistCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_category_id");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfEstimatedCost = CursorUtil.getColumnIndexOrThrow(_cursor, "estimated_cost");
          final int _cursorIndexOfSavedAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "saved_amount");
          final int _cursorIndexOfActualCost = CursorUtil.getColumnIndexOrThrow(_cursor, "actual_cost");
          final int _cursorIndexOfTargetDate = CursorUtil.getColumnIndexOrThrow(_cursor, "target_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completed_at");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfWishlistGroupUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_group_uuid");
          final int _cursorIndexOfExpenseUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "expense_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<WishlistEntity> _result = new ArrayList<WishlistEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WishlistEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final int _tmpType;
            _tmpType = _cursor.getInt(_cursorIndexOfType);
            final String _tmpItem;
            _tmpItem = _cursor.getString(_cursorIndexOfItem);
            final int _tmpCategory;
            _tmpCategory = _cursor.getInt(_cursorIndexOfCategory);
            final Integer _tmpWishlistCategoryId;
            if (_cursor.isNull(_cursorIndexOfWishlistCategoryId)) {
              _tmpWishlistCategoryId = null;
            } else {
              _tmpWishlistCategoryId = _cursor.getInt(_cursorIndexOfWishlistCategoryId);
            }
            final int _tmpPriority;
            _tmpPriority = _cursor.getInt(_cursorIndexOfPriority);
            final int _tmpStatus;
            _tmpStatus = _cursor.getInt(_cursorIndexOfStatus);
            final double _tmpEstimatedCost;
            _tmpEstimatedCost = _cursor.getDouble(_cursorIndexOfEstimatedCost);
            final double _tmpSavedAmount;
            _tmpSavedAmount = _cursor.getDouble(_cursorIndexOfSavedAmount);
            final Double _tmpActualCost;
            if (_cursor.isNull(_cursorIndexOfActualCost)) {
              _tmpActualCost = null;
            } else {
              _tmpActualCost = _cursor.getDouble(_cursorIndexOfActualCost);
            }
            final String _tmpTargetDate;
            if (_cursor.isNull(_cursorIndexOfTargetDate)) {
              _tmpTargetDate = null;
            } else {
              _tmpTargetDate = _cursor.getString(_cursorIndexOfTargetDate);
            }
            final String _tmpEndDate;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmpEndDate = null;
            } else {
              _tmpEndDate = _cursor.getString(_cursorIndexOfEndDate);
            }
            final String _tmpCompletedAt;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmpCompletedAt = null;
            } else {
              _tmpCompletedAt = _cursor.getString(_cursorIndexOfCompletedAt);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final String _tmpWishlistGroupUuid;
            if (_cursor.isNull(_cursorIndexOfWishlistGroupUuid)) {
              _tmpWishlistGroupUuid = null;
            } else {
              _tmpWishlistGroupUuid = _cursor.getString(_cursorIndexOfWishlistGroupUuid);
            }
            final String _tmpExpenseUuid;
            if (_cursor.isNull(_cursorIndexOfExpenseUuid)) {
              _tmpExpenseUuid = null;
            } else {
              _tmpExpenseUuid = _cursor.getString(_cursorIndexOfExpenseUuid);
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
            _item = new WishlistEntity(_tmpUuid,_tmpType,_tmpItem,_tmpCategory,_tmpWishlistCategoryId,_tmpPriority,_tmpStatus,_tmpEstimatedCost,_tmpSavedAmount,_tmpActualCost,_tmpTargetDate,_tmpEndDate,_tmpCompletedAt,_tmpNotes,_tmpWishlistGroupUuid,_tmpExpenseUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Object getActiveByExpense(final String expenseUuid,
      final Continuation<? super List<WishlistEntity>> $completion) {
    final String _sql = "SELECT * FROM wishlists WHERE deleted_at IS NULL AND expense_uuid = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, expenseUuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WishlistEntity>>() {
      @Override
      @NonNull
      public List<WishlistEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfItem = CursorUtil.getColumnIndexOrThrow(_cursor, "item");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfWishlistCategoryId = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_category_id");
          final int _cursorIndexOfPriority = CursorUtil.getColumnIndexOrThrow(_cursor, "priority");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfEstimatedCost = CursorUtil.getColumnIndexOrThrow(_cursor, "estimated_cost");
          final int _cursorIndexOfSavedAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "saved_amount");
          final int _cursorIndexOfActualCost = CursorUtil.getColumnIndexOrThrow(_cursor, "actual_cost");
          final int _cursorIndexOfTargetDate = CursorUtil.getColumnIndexOrThrow(_cursor, "target_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCompletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "completed_at");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfWishlistGroupUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_group_uuid");
          final int _cursorIndexOfExpenseUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "expense_uuid");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<WishlistEntity> _result = new ArrayList<WishlistEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WishlistEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final int _tmpType;
            _tmpType = _cursor.getInt(_cursorIndexOfType);
            final String _tmpItem;
            _tmpItem = _cursor.getString(_cursorIndexOfItem);
            final int _tmpCategory;
            _tmpCategory = _cursor.getInt(_cursorIndexOfCategory);
            final Integer _tmpWishlistCategoryId;
            if (_cursor.isNull(_cursorIndexOfWishlistCategoryId)) {
              _tmpWishlistCategoryId = null;
            } else {
              _tmpWishlistCategoryId = _cursor.getInt(_cursorIndexOfWishlistCategoryId);
            }
            final int _tmpPriority;
            _tmpPriority = _cursor.getInt(_cursorIndexOfPriority);
            final int _tmpStatus;
            _tmpStatus = _cursor.getInt(_cursorIndexOfStatus);
            final double _tmpEstimatedCost;
            _tmpEstimatedCost = _cursor.getDouble(_cursorIndexOfEstimatedCost);
            final double _tmpSavedAmount;
            _tmpSavedAmount = _cursor.getDouble(_cursorIndexOfSavedAmount);
            final Double _tmpActualCost;
            if (_cursor.isNull(_cursorIndexOfActualCost)) {
              _tmpActualCost = null;
            } else {
              _tmpActualCost = _cursor.getDouble(_cursorIndexOfActualCost);
            }
            final String _tmpTargetDate;
            if (_cursor.isNull(_cursorIndexOfTargetDate)) {
              _tmpTargetDate = null;
            } else {
              _tmpTargetDate = _cursor.getString(_cursorIndexOfTargetDate);
            }
            final String _tmpEndDate;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmpEndDate = null;
            } else {
              _tmpEndDate = _cursor.getString(_cursorIndexOfEndDate);
            }
            final String _tmpCompletedAt;
            if (_cursor.isNull(_cursorIndexOfCompletedAt)) {
              _tmpCompletedAt = null;
            } else {
              _tmpCompletedAt = _cursor.getString(_cursorIndexOfCompletedAt);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final String _tmpWishlistGroupUuid;
            if (_cursor.isNull(_cursorIndexOfWishlistGroupUuid)) {
              _tmpWishlistGroupUuid = null;
            } else {
              _tmpWishlistGroupUuid = _cursor.getString(_cursorIndexOfWishlistGroupUuid);
            }
            final String _tmpExpenseUuid;
            if (_cursor.isNull(_cursorIndexOfExpenseUuid)) {
              _tmpExpenseUuid = null;
            } else {
              _tmpExpenseUuid = _cursor.getString(_cursorIndexOfExpenseUuid);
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
            _item = new WishlistEntity(_tmpUuid,_tmpType,_tmpItem,_tmpCategory,_tmpWishlistCategoryId,_tmpPriority,_tmpStatus,_tmpEstimatedCost,_tmpSavedAmount,_tmpActualCost,_tmpTargetDate,_tmpEndDate,_tmpCompletedAt,_tmpNotes,_tmpWishlistGroupUuid,_tmpExpenseUuid,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Flow<List<WishlistSavingEntity>> observeSavingsForWishlist(final String wishlistUuid) {
    final String _sql = "SELECT * FROM wishlist_savings WHERE deleted_at IS NULL AND wishlist_uuid = ? ORDER BY created_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, wishlistUuid);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"wishlist_savings"}, new Callable<List<WishlistSavingEntity>>() {
      @Override
      @NonNull
      public List<WishlistSavingEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfWishlistUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_uuid");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfRemarks = CursorUtil.getColumnIndexOrThrow(_cursor, "remarks");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<WishlistSavingEntity> _result = new ArrayList<WishlistSavingEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WishlistSavingEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final String _tmpWishlistUuid;
            _tmpWishlistUuid = _cursor.getString(_cursorIndexOfWishlistUuid);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpRemarks;
            if (_cursor.isNull(_cursorIndexOfRemarks)) {
              _tmpRemarks = null;
            } else {
              _tmpRemarks = _cursor.getString(_cursorIndexOfRemarks);
            }
            final String _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getString(_cursorIndexOfCreatedAt);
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
            _item = new WishlistSavingEntity(_tmpUuid,_tmpWishlistUuid,_tmpAmount,_tmpRemarks,_tmpCreatedAt,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Object getActiveSavingsForWishlist(final String wishlistUuid,
      final Continuation<? super List<WishlistSavingEntity>> $completion) {
    final String _sql = "SELECT * FROM wishlist_savings WHERE deleted_at IS NULL AND wishlist_uuid = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, wishlistUuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WishlistSavingEntity>>() {
      @Override
      @NonNull
      public List<WishlistSavingEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfWishlistUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_uuid");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfRemarks = CursorUtil.getColumnIndexOrThrow(_cursor, "remarks");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final List<WishlistSavingEntity> _result = new ArrayList<WishlistSavingEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WishlistSavingEntity _item;
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final String _tmpWishlistUuid;
            _tmpWishlistUuid = _cursor.getString(_cursorIndexOfWishlistUuid);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpRemarks;
            if (_cursor.isNull(_cursorIndexOfRemarks)) {
              _tmpRemarks = null;
            } else {
              _tmpRemarks = _cursor.getString(_cursorIndexOfRemarks);
            }
            final String _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getString(_cursorIndexOfCreatedAt);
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
            _item = new WishlistSavingEntity(_tmpUuid,_tmpWishlistUuid,_tmpAmount,_tmpRemarks,_tmpCreatedAt,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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
  public Object getSavingByUuid(final String uuid,
      final Continuation<? super WishlistSavingEntity> $completion) {
    final String _sql = "SELECT * FROM wishlist_savings WHERE uuid = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, uuid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<WishlistSavingEntity>() {
      @Override
      @Nullable
      public WishlistSavingEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "uuid");
          final int _cursorIndexOfWishlistUuid = CursorUtil.getColumnIndexOrThrow(_cursor, "wishlist_uuid");
          final int _cursorIndexOfAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "amount");
          final int _cursorIndexOfRemarks = CursorUtil.getColumnIndexOrThrow(_cursor, "remarks");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "version");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final int _cursorIndexOfDeletedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "deleted_at");
          final WishlistSavingEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpUuid;
            _tmpUuid = _cursor.getString(_cursorIndexOfUuid);
            final String _tmpWishlistUuid;
            _tmpWishlistUuid = _cursor.getString(_cursorIndexOfWishlistUuid);
            final double _tmpAmount;
            _tmpAmount = _cursor.getDouble(_cursorIndexOfAmount);
            final String _tmpRemarks;
            if (_cursor.isNull(_cursorIndexOfRemarks)) {
              _tmpRemarks = null;
            } else {
              _tmpRemarks = _cursor.getString(_cursorIndexOfRemarks);
            }
            final String _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getString(_cursorIndexOfCreatedAt);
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
            _result = new WishlistSavingEntity(_tmpUuid,_tmpWishlistUuid,_tmpAmount,_tmpRemarks,_tmpCreatedAt,_tmpVersion,_tmpUpdatedAt,_tmpDeletedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
