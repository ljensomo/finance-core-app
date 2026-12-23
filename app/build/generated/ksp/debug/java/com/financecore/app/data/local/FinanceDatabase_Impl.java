package com.financecore.app.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.financecore.app.data.local.dao.BudgetDao;
import com.financecore.app.data.local.dao.BudgetDao_Impl;
import com.financecore.app.data.local.dao.CategoryDao;
import com.financecore.app.data.local.dao.CategoryDao_Impl;
import com.financecore.app.data.local.dao.RemoteApplyDao;
import com.financecore.app.data.local.dao.RemoteApplyDao_Impl;
import com.financecore.app.data.local.dao.SyncOutboxDao;
import com.financecore.app.data.local.dao.SyncOutboxDao_Impl;
import com.financecore.app.data.local.dao.TransactionDao;
import com.financecore.app.data.local.dao.TransactionDao_Impl;
import com.financecore.app.data.local.dao.WishlistDao;
import com.financecore.app.data.local.dao.WishlistDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class FinanceDatabase_Impl extends FinanceDatabase {
  private volatile CategoryDao _categoryDao;

  private volatile BudgetDao _budgetDao;

  private volatile TransactionDao _transactionDao;

  private volatile WishlistDao _wishlistDao;

  private volatile SyncOutboxDao _syncOutboxDao;

  private volatile RemoteApplyDao _remoteApplyDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `categories` (`uuid` TEXT NOT NULL, `type` INTEGER NOT NULL, `name` TEXT NOT NULL, `color` TEXT, `icon` TEXT, `description` TEXT, `version` INTEGER NOT NULL, `updated_at` TEXT NOT NULL, `deleted_at` TEXT, PRIMARY KEY(`uuid`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_type` ON `categories` (`type`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_deleted_at` ON `categories` (`deleted_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `sub_categories` (`uuid` TEXT NOT NULL, `category_uuid` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT, `version` INTEGER NOT NULL, `updated_at` TEXT NOT NULL, `deleted_at` TEXT, PRIMARY KEY(`uuid`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_sub_categories_category_uuid` ON `sub_categories` (`category_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_sub_categories_deleted_at` ON `sub_categories` (`deleted_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `budgets` (`uuid` TEXT NOT NULL, `budget_name` TEXT NOT NULL, `start_date` TEXT NOT NULL, `end_date` TEXT NOT NULL, `status` INTEGER NOT NULL, `version` INTEGER NOT NULL, `updated_at` TEXT NOT NULL, `deleted_at` TEXT, PRIMARY KEY(`uuid`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_budgets_status` ON `budgets` (`status`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_budgets_start_date` ON `budgets` (`start_date`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_budgets_deleted_at` ON `budgets` (`deleted_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `budget_items` (`uuid` TEXT NOT NULL, `budget_uuid` TEXT NOT NULL, `category_uuid` TEXT NOT NULL, `sub_category_uuid` TEXT, `item_name` TEXT NOT NULL, `amount` REAL NOT NULL, `description` TEXT, `tag` TEXT, `version` INTEGER NOT NULL, `updated_at` TEXT NOT NULL, `deleted_at` TEXT, PRIMARY KEY(`uuid`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_budget_items_budget_uuid` ON `budget_items` (`budget_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_budget_items_category_uuid` ON `budget_items` (`category_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_budget_items_sub_category_uuid` ON `budget_items` (`sub_category_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_budget_items_deleted_at` ON `budget_items` (`deleted_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `wishlist_groups` (`uuid` TEXT NOT NULL, `name` TEXT NOT NULL, `type` INTEGER, `target_date` TEXT, `notes` TEXT, `is_active` INTEGER NOT NULL, `budget_uuid` TEXT, `category_uuid` TEXT, `budget_item_uuid` TEXT, `version` INTEGER NOT NULL, `updated_at` TEXT NOT NULL, `deleted_at` TEXT, PRIMARY KEY(`uuid`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlist_groups_is_active` ON `wishlist_groups` (`is_active`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlist_groups_budget_uuid` ON `wishlist_groups` (`budget_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlist_groups_deleted_at` ON `wishlist_groups` (`deleted_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `transactions` (`uuid` TEXT NOT NULL, `type` INTEGER NOT NULL, `amount` REAL NOT NULL, `date` TEXT NOT NULL, `description` TEXT, `category_uuid` TEXT, `budget_uuid` TEXT, `budget_item_uuid` TEXT, `version` INTEGER NOT NULL, `updated_at` TEXT NOT NULL, `deleted_at` TEXT, PRIMARY KEY(`uuid`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_date` ON `transactions` (`date`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_type` ON `transactions` (`type`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_category_uuid` ON `transactions` (`category_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_budget_uuid` ON `transactions` (`budget_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_budget_item_uuid` ON `transactions` (`budget_item_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_deleted_at` ON `transactions` (`deleted_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `wishlists` (`uuid` TEXT NOT NULL, `type` INTEGER NOT NULL, `item` TEXT NOT NULL, `category` INTEGER NOT NULL, `wishlist_category_id` INTEGER, `priority` INTEGER NOT NULL, `status` INTEGER NOT NULL, `estimated_cost` REAL NOT NULL, `saved_amount` REAL NOT NULL, `actual_cost` REAL, `target_date` TEXT, `end_date` TEXT, `completed_at` TEXT, `notes` TEXT, `wishlist_group_uuid` TEXT, `expense_uuid` TEXT, `version` INTEGER NOT NULL, `updated_at` TEXT NOT NULL, `deleted_at` TEXT, PRIMARY KEY(`uuid`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlists_status` ON `wishlists` (`status`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlists_wishlist_group_uuid` ON `wishlists` (`wishlist_group_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlists_expense_uuid` ON `wishlists` (`expense_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlists_deleted_at` ON `wishlists` (`deleted_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `wishlist_savings` (`uuid` TEXT NOT NULL, `wishlist_uuid` TEXT NOT NULL, `amount` REAL NOT NULL, `remarks` TEXT, `created_at` TEXT NOT NULL, `version` INTEGER NOT NULL, `updated_at` TEXT NOT NULL, `deleted_at` TEXT, PRIMARY KEY(`uuid`))");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlist_savings_wishlist_uuid` ON `wishlist_savings` (`wishlist_uuid`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_wishlist_savings_deleted_at` ON `wishlist_savings` (`deleted_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `wishlist_categories` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `type` INTEGER NOT NULL, `icon` TEXT, `status` INTEGER NOT NULL, `updated_at` TEXT, `deleted_at` TEXT, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `sync_outbox` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `entity_type` TEXT NOT NULL, `entity_uuid` TEXT NOT NULL, `operation` TEXT NOT NULL, `base_version` INTEGER NOT NULL, `idempotency_key` TEXT, `created_at` TEXT NOT NULL, `retry_count` INTEGER NOT NULL, `last_error` TEXT)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_sync_outbox_entity_type_entity_uuid` ON `sync_outbox` (`entity_type`, `entity_uuid`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '7cc02aa6182201e48a48cd0085200026')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `categories`");
        db.execSQL("DROP TABLE IF EXISTS `sub_categories`");
        db.execSQL("DROP TABLE IF EXISTS `budgets`");
        db.execSQL("DROP TABLE IF EXISTS `budget_items`");
        db.execSQL("DROP TABLE IF EXISTS `wishlist_groups`");
        db.execSQL("DROP TABLE IF EXISTS `transactions`");
        db.execSQL("DROP TABLE IF EXISTS `wishlists`");
        db.execSQL("DROP TABLE IF EXISTS `wishlist_savings`");
        db.execSQL("DROP TABLE IF EXISTS `wishlist_categories`");
        db.execSQL("DROP TABLE IF EXISTS `sync_outbox`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsCategories = new HashMap<String, TableInfo.Column>(9);
        _columnsCategories.put("uuid", new TableInfo.Column("uuid", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("type", new TableInfo.Column("type", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("color", new TableInfo.Column("color", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("icon", new TableInfo.Column("icon", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("version", new TableInfo.Column("version", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("updated_at", new TableInfo.Column("updated_at", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategories.put("deleted_at", new TableInfo.Column("deleted_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCategories = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCategories = new HashSet<TableInfo.Index>(2);
        _indicesCategories.add(new TableInfo.Index("index_categories_type", false, Arrays.asList("type"), Arrays.asList("ASC")));
        _indicesCategories.add(new TableInfo.Index("index_categories_deleted_at", false, Arrays.asList("deleted_at"), Arrays.asList("ASC")));
        final TableInfo _infoCategories = new TableInfo("categories", _columnsCategories, _foreignKeysCategories, _indicesCategories);
        final TableInfo _existingCategories = TableInfo.read(db, "categories");
        if (!_infoCategories.equals(_existingCategories)) {
          return new RoomOpenHelper.ValidationResult(false, "categories(com.financecore.app.data.local.entity.CategoryEntity).\n"
                  + " Expected:\n" + _infoCategories + "\n"
                  + " Found:\n" + _existingCategories);
        }
        final HashMap<String, TableInfo.Column> _columnsSubCategories = new HashMap<String, TableInfo.Column>(7);
        _columnsSubCategories.put("uuid", new TableInfo.Column("uuid", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSubCategories.put("category_uuid", new TableInfo.Column("category_uuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSubCategories.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSubCategories.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSubCategories.put("version", new TableInfo.Column("version", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSubCategories.put("updated_at", new TableInfo.Column("updated_at", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSubCategories.put("deleted_at", new TableInfo.Column("deleted_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSubCategories = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSubCategories = new HashSet<TableInfo.Index>(2);
        _indicesSubCategories.add(new TableInfo.Index("index_sub_categories_category_uuid", false, Arrays.asList("category_uuid"), Arrays.asList("ASC")));
        _indicesSubCategories.add(new TableInfo.Index("index_sub_categories_deleted_at", false, Arrays.asList("deleted_at"), Arrays.asList("ASC")));
        final TableInfo _infoSubCategories = new TableInfo("sub_categories", _columnsSubCategories, _foreignKeysSubCategories, _indicesSubCategories);
        final TableInfo _existingSubCategories = TableInfo.read(db, "sub_categories");
        if (!_infoSubCategories.equals(_existingSubCategories)) {
          return new RoomOpenHelper.ValidationResult(false, "sub_categories(com.financecore.app.data.local.entity.SubCategoryEntity).\n"
                  + " Expected:\n" + _infoSubCategories + "\n"
                  + " Found:\n" + _existingSubCategories);
        }
        final HashMap<String, TableInfo.Column> _columnsBudgets = new HashMap<String, TableInfo.Column>(8);
        _columnsBudgets.put("uuid", new TableInfo.Column("uuid", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgets.put("budget_name", new TableInfo.Column("budget_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgets.put("start_date", new TableInfo.Column("start_date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgets.put("end_date", new TableInfo.Column("end_date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgets.put("status", new TableInfo.Column("status", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgets.put("version", new TableInfo.Column("version", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgets.put("updated_at", new TableInfo.Column("updated_at", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgets.put("deleted_at", new TableInfo.Column("deleted_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBudgets = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesBudgets = new HashSet<TableInfo.Index>(3);
        _indicesBudgets.add(new TableInfo.Index("index_budgets_status", false, Arrays.asList("status"), Arrays.asList("ASC")));
        _indicesBudgets.add(new TableInfo.Index("index_budgets_start_date", false, Arrays.asList("start_date"), Arrays.asList("ASC")));
        _indicesBudgets.add(new TableInfo.Index("index_budgets_deleted_at", false, Arrays.asList("deleted_at"), Arrays.asList("ASC")));
        final TableInfo _infoBudgets = new TableInfo("budgets", _columnsBudgets, _foreignKeysBudgets, _indicesBudgets);
        final TableInfo _existingBudgets = TableInfo.read(db, "budgets");
        if (!_infoBudgets.equals(_existingBudgets)) {
          return new RoomOpenHelper.ValidationResult(false, "budgets(com.financecore.app.data.local.entity.BudgetEntity).\n"
                  + " Expected:\n" + _infoBudgets + "\n"
                  + " Found:\n" + _existingBudgets);
        }
        final HashMap<String, TableInfo.Column> _columnsBudgetItems = new HashMap<String, TableInfo.Column>(11);
        _columnsBudgetItems.put("uuid", new TableInfo.Column("uuid", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgetItems.put("budget_uuid", new TableInfo.Column("budget_uuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgetItems.put("category_uuid", new TableInfo.Column("category_uuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgetItems.put("sub_category_uuid", new TableInfo.Column("sub_category_uuid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgetItems.put("item_name", new TableInfo.Column("item_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgetItems.put("amount", new TableInfo.Column("amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgetItems.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgetItems.put("tag", new TableInfo.Column("tag", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgetItems.put("version", new TableInfo.Column("version", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgetItems.put("updated_at", new TableInfo.Column("updated_at", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsBudgetItems.put("deleted_at", new TableInfo.Column("deleted_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysBudgetItems = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesBudgetItems = new HashSet<TableInfo.Index>(4);
        _indicesBudgetItems.add(new TableInfo.Index("index_budget_items_budget_uuid", false, Arrays.asList("budget_uuid"), Arrays.asList("ASC")));
        _indicesBudgetItems.add(new TableInfo.Index("index_budget_items_category_uuid", false, Arrays.asList("category_uuid"), Arrays.asList("ASC")));
        _indicesBudgetItems.add(new TableInfo.Index("index_budget_items_sub_category_uuid", false, Arrays.asList("sub_category_uuid"), Arrays.asList("ASC")));
        _indicesBudgetItems.add(new TableInfo.Index("index_budget_items_deleted_at", false, Arrays.asList("deleted_at"), Arrays.asList("ASC")));
        final TableInfo _infoBudgetItems = new TableInfo("budget_items", _columnsBudgetItems, _foreignKeysBudgetItems, _indicesBudgetItems);
        final TableInfo _existingBudgetItems = TableInfo.read(db, "budget_items");
        if (!_infoBudgetItems.equals(_existingBudgetItems)) {
          return new RoomOpenHelper.ValidationResult(false, "budget_items(com.financecore.app.data.local.entity.BudgetItemEntity).\n"
                  + " Expected:\n" + _infoBudgetItems + "\n"
                  + " Found:\n" + _existingBudgetItems);
        }
        final HashMap<String, TableInfo.Column> _columnsWishlistGroups = new HashMap<String, TableInfo.Column>(12);
        _columnsWishlistGroups.put("uuid", new TableInfo.Column("uuid", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("type", new TableInfo.Column("type", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("target_date", new TableInfo.Column("target_date", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("is_active", new TableInfo.Column("is_active", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("budget_uuid", new TableInfo.Column("budget_uuid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("category_uuid", new TableInfo.Column("category_uuid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("budget_item_uuid", new TableInfo.Column("budget_item_uuid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("version", new TableInfo.Column("version", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("updated_at", new TableInfo.Column("updated_at", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistGroups.put("deleted_at", new TableInfo.Column("deleted_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysWishlistGroups = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesWishlistGroups = new HashSet<TableInfo.Index>(3);
        _indicesWishlistGroups.add(new TableInfo.Index("index_wishlist_groups_is_active", false, Arrays.asList("is_active"), Arrays.asList("ASC")));
        _indicesWishlistGroups.add(new TableInfo.Index("index_wishlist_groups_budget_uuid", false, Arrays.asList("budget_uuid"), Arrays.asList("ASC")));
        _indicesWishlistGroups.add(new TableInfo.Index("index_wishlist_groups_deleted_at", false, Arrays.asList("deleted_at"), Arrays.asList("ASC")));
        final TableInfo _infoWishlistGroups = new TableInfo("wishlist_groups", _columnsWishlistGroups, _foreignKeysWishlistGroups, _indicesWishlistGroups);
        final TableInfo _existingWishlistGroups = TableInfo.read(db, "wishlist_groups");
        if (!_infoWishlistGroups.equals(_existingWishlistGroups)) {
          return new RoomOpenHelper.ValidationResult(false, "wishlist_groups(com.financecore.app.data.local.entity.WishlistGroupEntity).\n"
                  + " Expected:\n" + _infoWishlistGroups + "\n"
                  + " Found:\n" + _existingWishlistGroups);
        }
        final HashMap<String, TableInfo.Column> _columnsTransactions = new HashMap<String, TableInfo.Column>(11);
        _columnsTransactions.put("uuid", new TableInfo.Column("uuid", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("type", new TableInfo.Column("type", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("amount", new TableInfo.Column("amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("description", new TableInfo.Column("description", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("category_uuid", new TableInfo.Column("category_uuid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("budget_uuid", new TableInfo.Column("budget_uuid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("budget_item_uuid", new TableInfo.Column("budget_item_uuid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("version", new TableInfo.Column("version", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("updated_at", new TableInfo.Column("updated_at", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactions.put("deleted_at", new TableInfo.Column("deleted_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTransactions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesTransactions = new HashSet<TableInfo.Index>(6);
        _indicesTransactions.add(new TableInfo.Index("index_transactions_date", false, Arrays.asList("date"), Arrays.asList("ASC")));
        _indicesTransactions.add(new TableInfo.Index("index_transactions_type", false, Arrays.asList("type"), Arrays.asList("ASC")));
        _indicesTransactions.add(new TableInfo.Index("index_transactions_category_uuid", false, Arrays.asList("category_uuid"), Arrays.asList("ASC")));
        _indicesTransactions.add(new TableInfo.Index("index_transactions_budget_uuid", false, Arrays.asList("budget_uuid"), Arrays.asList("ASC")));
        _indicesTransactions.add(new TableInfo.Index("index_transactions_budget_item_uuid", false, Arrays.asList("budget_item_uuid"), Arrays.asList("ASC")));
        _indicesTransactions.add(new TableInfo.Index("index_transactions_deleted_at", false, Arrays.asList("deleted_at"), Arrays.asList("ASC")));
        final TableInfo _infoTransactions = new TableInfo("transactions", _columnsTransactions, _foreignKeysTransactions, _indicesTransactions);
        final TableInfo _existingTransactions = TableInfo.read(db, "transactions");
        if (!_infoTransactions.equals(_existingTransactions)) {
          return new RoomOpenHelper.ValidationResult(false, "transactions(com.financecore.app.data.local.entity.TransactionEntity).\n"
                  + " Expected:\n" + _infoTransactions + "\n"
                  + " Found:\n" + _existingTransactions);
        }
        final HashMap<String, TableInfo.Column> _columnsWishlists = new HashMap<String, TableInfo.Column>(19);
        _columnsWishlists.put("uuid", new TableInfo.Column("uuid", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("type", new TableInfo.Column("type", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("item", new TableInfo.Column("item", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("category", new TableInfo.Column("category", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("wishlist_category_id", new TableInfo.Column("wishlist_category_id", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("priority", new TableInfo.Column("priority", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("status", new TableInfo.Column("status", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("estimated_cost", new TableInfo.Column("estimated_cost", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("saved_amount", new TableInfo.Column("saved_amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("actual_cost", new TableInfo.Column("actual_cost", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("target_date", new TableInfo.Column("target_date", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("end_date", new TableInfo.Column("end_date", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("completed_at", new TableInfo.Column("completed_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("wishlist_group_uuid", new TableInfo.Column("wishlist_group_uuid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("expense_uuid", new TableInfo.Column("expense_uuid", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("version", new TableInfo.Column("version", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("updated_at", new TableInfo.Column("updated_at", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlists.put("deleted_at", new TableInfo.Column("deleted_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysWishlists = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesWishlists = new HashSet<TableInfo.Index>(4);
        _indicesWishlists.add(new TableInfo.Index("index_wishlists_status", false, Arrays.asList("status"), Arrays.asList("ASC")));
        _indicesWishlists.add(new TableInfo.Index("index_wishlists_wishlist_group_uuid", false, Arrays.asList("wishlist_group_uuid"), Arrays.asList("ASC")));
        _indicesWishlists.add(new TableInfo.Index("index_wishlists_expense_uuid", false, Arrays.asList("expense_uuid"), Arrays.asList("ASC")));
        _indicesWishlists.add(new TableInfo.Index("index_wishlists_deleted_at", false, Arrays.asList("deleted_at"), Arrays.asList("ASC")));
        final TableInfo _infoWishlists = new TableInfo("wishlists", _columnsWishlists, _foreignKeysWishlists, _indicesWishlists);
        final TableInfo _existingWishlists = TableInfo.read(db, "wishlists");
        if (!_infoWishlists.equals(_existingWishlists)) {
          return new RoomOpenHelper.ValidationResult(false, "wishlists(com.financecore.app.data.local.entity.WishlistEntity).\n"
                  + " Expected:\n" + _infoWishlists + "\n"
                  + " Found:\n" + _existingWishlists);
        }
        final HashMap<String, TableInfo.Column> _columnsWishlistSavings = new HashMap<String, TableInfo.Column>(8);
        _columnsWishlistSavings.put("uuid", new TableInfo.Column("uuid", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistSavings.put("wishlist_uuid", new TableInfo.Column("wishlist_uuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistSavings.put("amount", new TableInfo.Column("amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistSavings.put("remarks", new TableInfo.Column("remarks", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistSavings.put("created_at", new TableInfo.Column("created_at", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistSavings.put("version", new TableInfo.Column("version", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistSavings.put("updated_at", new TableInfo.Column("updated_at", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistSavings.put("deleted_at", new TableInfo.Column("deleted_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysWishlistSavings = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesWishlistSavings = new HashSet<TableInfo.Index>(2);
        _indicesWishlistSavings.add(new TableInfo.Index("index_wishlist_savings_wishlist_uuid", false, Arrays.asList("wishlist_uuid"), Arrays.asList("ASC")));
        _indicesWishlistSavings.add(new TableInfo.Index("index_wishlist_savings_deleted_at", false, Arrays.asList("deleted_at"), Arrays.asList("ASC")));
        final TableInfo _infoWishlistSavings = new TableInfo("wishlist_savings", _columnsWishlistSavings, _foreignKeysWishlistSavings, _indicesWishlistSavings);
        final TableInfo _existingWishlistSavings = TableInfo.read(db, "wishlist_savings");
        if (!_infoWishlistSavings.equals(_existingWishlistSavings)) {
          return new RoomOpenHelper.ValidationResult(false, "wishlist_savings(com.financecore.app.data.local.entity.WishlistSavingEntity).\n"
                  + " Expected:\n" + _infoWishlistSavings + "\n"
                  + " Found:\n" + _existingWishlistSavings);
        }
        final HashMap<String, TableInfo.Column> _columnsWishlistCategories = new HashMap<String, TableInfo.Column>(7);
        _columnsWishlistCategories.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistCategories.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistCategories.put("type", new TableInfo.Column("type", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistCategories.put("icon", new TableInfo.Column("icon", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistCategories.put("status", new TableInfo.Column("status", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistCategories.put("updated_at", new TableInfo.Column("updated_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWishlistCategories.put("deleted_at", new TableInfo.Column("deleted_at", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysWishlistCategories = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesWishlistCategories = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoWishlistCategories = new TableInfo("wishlist_categories", _columnsWishlistCategories, _foreignKeysWishlistCategories, _indicesWishlistCategories);
        final TableInfo _existingWishlistCategories = TableInfo.read(db, "wishlist_categories");
        if (!_infoWishlistCategories.equals(_existingWishlistCategories)) {
          return new RoomOpenHelper.ValidationResult(false, "wishlist_categories(com.financecore.app.data.local.entity.WishlistCategoryEntity).\n"
                  + " Expected:\n" + _infoWishlistCategories + "\n"
                  + " Found:\n" + _existingWishlistCategories);
        }
        final HashMap<String, TableInfo.Column> _columnsSyncOutbox = new HashMap<String, TableInfo.Column>(9);
        _columnsSyncOutbox.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncOutbox.put("entity_type", new TableInfo.Column("entity_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncOutbox.put("entity_uuid", new TableInfo.Column("entity_uuid", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncOutbox.put("operation", new TableInfo.Column("operation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncOutbox.put("base_version", new TableInfo.Column("base_version", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncOutbox.put("idempotency_key", new TableInfo.Column("idempotency_key", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncOutbox.put("created_at", new TableInfo.Column("created_at", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncOutbox.put("retry_count", new TableInfo.Column("retry_count", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSyncOutbox.put("last_error", new TableInfo.Column("last_error", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSyncOutbox = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSyncOutbox = new HashSet<TableInfo.Index>(1);
        _indicesSyncOutbox.add(new TableInfo.Index("index_sync_outbox_entity_type_entity_uuid", true, Arrays.asList("entity_type", "entity_uuid"), Arrays.asList("ASC", "ASC")));
        final TableInfo _infoSyncOutbox = new TableInfo("sync_outbox", _columnsSyncOutbox, _foreignKeysSyncOutbox, _indicesSyncOutbox);
        final TableInfo _existingSyncOutbox = TableInfo.read(db, "sync_outbox");
        if (!_infoSyncOutbox.equals(_existingSyncOutbox)) {
          return new RoomOpenHelper.ValidationResult(false, "sync_outbox(com.financecore.app.data.local.entity.SyncOutboxEntity).\n"
                  + " Expected:\n" + _infoSyncOutbox + "\n"
                  + " Found:\n" + _existingSyncOutbox);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "7cc02aa6182201e48a48cd0085200026", "c150cf6602526104a90fa6da2a3e738f");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "categories","sub_categories","budgets","budget_items","wishlist_groups","transactions","wishlists","wishlist_savings","wishlist_categories","sync_outbox");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `categories`");
      _db.execSQL("DELETE FROM `sub_categories`");
      _db.execSQL("DELETE FROM `budgets`");
      _db.execSQL("DELETE FROM `budget_items`");
      _db.execSQL("DELETE FROM `wishlist_groups`");
      _db.execSQL("DELETE FROM `transactions`");
      _db.execSQL("DELETE FROM `wishlists`");
      _db.execSQL("DELETE FROM `wishlist_savings`");
      _db.execSQL("DELETE FROM `wishlist_categories`");
      _db.execSQL("DELETE FROM `sync_outbox`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(CategoryDao.class, CategoryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(BudgetDao.class, BudgetDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TransactionDao.class, TransactionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(WishlistDao.class, WishlistDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SyncOutboxDao.class, SyncOutboxDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(RemoteApplyDao.class, RemoteApplyDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public CategoryDao categoryDao() {
    if (_categoryDao != null) {
      return _categoryDao;
    } else {
      synchronized(this) {
        if(_categoryDao == null) {
          _categoryDao = new CategoryDao_Impl(this);
        }
        return _categoryDao;
      }
    }
  }

  @Override
  public BudgetDao budgetDao() {
    if (_budgetDao != null) {
      return _budgetDao;
    } else {
      synchronized(this) {
        if(_budgetDao == null) {
          _budgetDao = new BudgetDao_Impl(this);
        }
        return _budgetDao;
      }
    }
  }

  @Override
  public TransactionDao transactionDao() {
    if (_transactionDao != null) {
      return _transactionDao;
    } else {
      synchronized(this) {
        if(_transactionDao == null) {
          _transactionDao = new TransactionDao_Impl(this);
        }
        return _transactionDao;
      }
    }
  }

  @Override
  public WishlistDao wishlistDao() {
    if (_wishlistDao != null) {
      return _wishlistDao;
    } else {
      synchronized(this) {
        if(_wishlistDao == null) {
          _wishlistDao = new WishlistDao_Impl(this);
        }
        return _wishlistDao;
      }
    }
  }

  @Override
  public SyncOutboxDao syncOutboxDao() {
    if (_syncOutboxDao != null) {
      return _syncOutboxDao;
    } else {
      synchronized(this) {
        if(_syncOutboxDao == null) {
          _syncOutboxDao = new SyncOutboxDao_Impl(this);
        }
        return _syncOutboxDao;
      }
    }
  }

  @Override
  public RemoteApplyDao remoteApplyDao() {
    if (_remoteApplyDao != null) {
      return _remoteApplyDao;
    } else {
      synchronized(this) {
        if(_remoteApplyDao == null) {
          _remoteApplyDao = new RemoteApplyDao_Impl(this);
        }
        return _remoteApplyDao;
      }
    }
  }
}
