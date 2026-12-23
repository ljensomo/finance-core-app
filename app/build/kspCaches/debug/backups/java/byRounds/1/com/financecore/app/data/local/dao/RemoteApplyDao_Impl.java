package com.financecore.app.data.local.dao;

import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.SharedSQLiteStatement;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.financecore.app.data.local.entity.BudgetEntity;
import com.financecore.app.data.local.entity.BudgetItemEntity;
import com.financecore.app.data.local.entity.CategoryEntity;
import com.financecore.app.data.local.entity.SubCategoryEntity;
import com.financecore.app.data.local.entity.TransactionEntity;
import com.financecore.app.data.local.entity.WishlistCategoryEntity;
import com.financecore.app.data.local.entity.WishlistEntity;
import com.financecore.app.data.local.entity.WishlistGroupEntity;
import com.financecore.app.data.local.entity.WishlistSavingEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class RemoteApplyDao_Impl implements RemoteApplyDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CategoryEntity> __insertionAdapterOfCategoryEntity;

  private final EntityInsertionAdapter<SubCategoryEntity> __insertionAdapterOfSubCategoryEntity;

  private final EntityInsertionAdapter<BudgetEntity> __insertionAdapterOfBudgetEntity;

  private final EntityInsertionAdapter<BudgetItemEntity> __insertionAdapterOfBudgetItemEntity;

  private final EntityInsertionAdapter<WishlistGroupEntity> __insertionAdapterOfWishlistGroupEntity;

  private final EntityInsertionAdapter<TransactionEntity> __insertionAdapterOfTransactionEntity;

  private final EntityInsertionAdapter<WishlistEntity> __insertionAdapterOfWishlistEntity;

  private final EntityInsertionAdapter<WishlistSavingEntity> __insertionAdapterOfWishlistSavingEntity;

  private final EntityInsertionAdapter<WishlistCategoryEntity> __insertionAdapterOfWishlistCategoryEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateCategorySyncState;

  private final SharedSQLiteStatement __preparedStmtOfUpdateSubCategorySyncState;

  private final SharedSQLiteStatement __preparedStmtOfUpdateBudgetSyncState;

  private final SharedSQLiteStatement __preparedStmtOfUpdateBudgetItemSyncState;

  private final SharedSQLiteStatement __preparedStmtOfUpdateWishlistGroupSyncState;

  private final SharedSQLiteStatement __preparedStmtOfUpdateTransactionSyncState;

  private final SharedSQLiteStatement __preparedStmtOfUpdateWishlistSyncState;

  private final SharedSQLiteStatement __preparedStmtOfUpdateWishlistSavingSyncState;

  public RemoteApplyDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCategoryEntity = new EntityInsertionAdapter<CategoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `categories` (`uuid`,`type`,`name`,`color`,`icon`,`description`,`version`,`updated_at`,`deleted_at`) VALUES (?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CategoryEntity entity) {
        statement.bindString(1, entity.getUuid());
        statement.bindLong(2, entity.getType());
        statement.bindString(3, entity.getName());
        if (entity.getColor() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getColor());
        }
        if (entity.getIcon() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getIcon());
        }
        if (entity.getDescription() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getDescription());
        }
        statement.bindLong(7, entity.getVersion());
        statement.bindString(8, entity.getUpdatedAt());
        if (entity.getDeletedAt() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getDeletedAt());
        }
      }
    };
    this.__insertionAdapterOfSubCategoryEntity = new EntityInsertionAdapter<SubCategoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `sub_categories` (`uuid`,`category_uuid`,`name`,`description`,`version`,`updated_at`,`deleted_at`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SubCategoryEntity entity) {
        statement.bindString(1, entity.getUuid());
        statement.bindString(2, entity.getCategoryUuid());
        statement.bindString(3, entity.getName());
        if (entity.getDescription() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getDescription());
        }
        statement.bindLong(5, entity.getVersion());
        statement.bindString(6, entity.getUpdatedAt());
        if (entity.getDeletedAt() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getDeletedAt());
        }
      }
    };
    this.__insertionAdapterOfBudgetEntity = new EntityInsertionAdapter<BudgetEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `budgets` (`uuid`,`budget_name`,`start_date`,`end_date`,`status`,`version`,`updated_at`,`deleted_at`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BudgetEntity entity) {
        statement.bindString(1, entity.getUuid());
        statement.bindString(2, entity.getBudgetName());
        statement.bindString(3, entity.getStartDate());
        statement.bindString(4, entity.getEndDate());
        statement.bindLong(5, entity.getStatus());
        statement.bindLong(6, entity.getVersion());
        statement.bindString(7, entity.getUpdatedAt());
        if (entity.getDeletedAt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getDeletedAt());
        }
      }
    };
    this.__insertionAdapterOfBudgetItemEntity = new EntityInsertionAdapter<BudgetItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `budget_items` (`uuid`,`budget_uuid`,`category_uuid`,`sub_category_uuid`,`item_name`,`amount`,`description`,`tag`,`version`,`updated_at`,`deleted_at`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BudgetItemEntity entity) {
        statement.bindString(1, entity.getUuid());
        statement.bindString(2, entity.getBudgetUuid());
        statement.bindString(3, entity.getCategoryUuid());
        if (entity.getSubCategoryUuid() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getSubCategoryUuid());
        }
        statement.bindString(5, entity.getItemName());
        statement.bindDouble(6, entity.getAmount());
        if (entity.getDescription() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getDescription());
        }
        if (entity.getTag() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getTag());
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
    this.__insertionAdapterOfWishlistCategoryEntity = new EntityInsertionAdapter<WishlistCategoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `wishlist_categories` (`id`,`name`,`type`,`icon`,`status`,`updated_at`,`deleted_at`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WishlistCategoryEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getType());
        if (entity.getIcon() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getIcon());
        }
        statement.bindLong(5, entity.getStatus());
        if (entity.getUpdatedAt() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getUpdatedAt());
        }
        if (entity.getDeletedAt() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getDeletedAt());
        }
      }
    };
    this.__preparedStmtOfUpdateCategorySyncState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE categories SET version = ?, updated_at = ?, deleted_at = ? WHERE uuid = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateSubCategorySyncState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE sub_categories SET version = ?, updated_at = ?, deleted_at = ? WHERE uuid = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateBudgetSyncState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE budgets SET version = ?, updated_at = ?, deleted_at = ? WHERE uuid = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateBudgetItemSyncState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE budget_items SET version = ?, updated_at = ?, deleted_at = ? WHERE uuid = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateWishlistGroupSyncState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE wishlist_groups SET version = ?, updated_at = ?, deleted_at = ? WHERE uuid = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateTransactionSyncState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE transactions SET version = ?, updated_at = ?, deleted_at = ? WHERE uuid = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateWishlistSyncState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE wishlists SET version = ?, updated_at = ?, deleted_at = ? WHERE uuid = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateWishlistSavingSyncState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE wishlist_savings SET version = ?, updated_at = ?, deleted_at = ? WHERE uuid = ?";
        return _query;
      }
    };
  }

  @Override
  public Object upsertCategories(final List<CategoryEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCategoryEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertSubCategories(final List<SubCategoryEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSubCategoryEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertBudgets(final List<BudgetEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfBudgetEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertBudgetItems(final List<BudgetItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfBudgetItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertWishlistGroups(final List<WishlistGroupEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWishlistGroupEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertTransactions(final List<TransactionEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTransactionEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertWishlists(final List<WishlistEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWishlistEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertWishlistSavings(final List<WishlistSavingEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWishlistSavingEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertWishlistCategories(final List<WishlistCategoryEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWishlistCategoryEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateCategorySyncState(final String uuid, final long version,
      final String updatedAt, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateCategorySyncState.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, version);
        _argIndex = 2;
        _stmt.bindString(_argIndex, updatedAt);
        _argIndex = 3;
        if (deletedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, deletedAt);
        }
        _argIndex = 4;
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
          __preparedStmtOfUpdateCategorySyncState.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSubCategorySyncState(final String uuid, final long version,
      final String updatedAt, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateSubCategorySyncState.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, version);
        _argIndex = 2;
        _stmt.bindString(_argIndex, updatedAt);
        _argIndex = 3;
        if (deletedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, deletedAt);
        }
        _argIndex = 4;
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
          __preparedStmtOfUpdateSubCategorySyncState.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateBudgetSyncState(final String uuid, final long version, final String updatedAt,
      final String deletedAt, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateBudgetSyncState.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, version);
        _argIndex = 2;
        _stmt.bindString(_argIndex, updatedAt);
        _argIndex = 3;
        if (deletedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, deletedAt);
        }
        _argIndex = 4;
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
          __preparedStmtOfUpdateBudgetSyncState.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateBudgetItemSyncState(final String uuid, final long version,
      final String updatedAt, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateBudgetItemSyncState.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, version);
        _argIndex = 2;
        _stmt.bindString(_argIndex, updatedAt);
        _argIndex = 3;
        if (deletedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, deletedAt);
        }
        _argIndex = 4;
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
          __preparedStmtOfUpdateBudgetItemSyncState.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateWishlistGroupSyncState(final String uuid, final long version,
      final String updatedAt, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateWishlistGroupSyncState.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, version);
        _argIndex = 2;
        _stmt.bindString(_argIndex, updatedAt);
        _argIndex = 3;
        if (deletedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, deletedAt);
        }
        _argIndex = 4;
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
          __preparedStmtOfUpdateWishlistGroupSyncState.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateTransactionSyncState(final String uuid, final long version,
      final String updatedAt, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateTransactionSyncState.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, version);
        _argIndex = 2;
        _stmt.bindString(_argIndex, updatedAt);
        _argIndex = 3;
        if (deletedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, deletedAt);
        }
        _argIndex = 4;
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
          __preparedStmtOfUpdateTransactionSyncState.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateWishlistSyncState(final String uuid, final long version,
      final String updatedAt, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateWishlistSyncState.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, version);
        _argIndex = 2;
        _stmt.bindString(_argIndex, updatedAt);
        _argIndex = 3;
        if (deletedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, deletedAt);
        }
        _argIndex = 4;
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
          __preparedStmtOfUpdateWishlistSyncState.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateWishlistSavingSyncState(final String uuid, final long version,
      final String updatedAt, final String deletedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateWishlistSavingSyncState.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, version);
        _argIndex = 2;
        _stmt.bindString(_argIndex, updatedAt);
        _argIndex = 3;
        if (deletedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, deletedAt);
        }
        _argIndex = 4;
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
          __preparedStmtOfUpdateWishlistSavingSyncState.release(_stmt);
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
