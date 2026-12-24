package com.tokokharisma.kharismart.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tokokharisma.kharismart.data.local.dao.BookClosingDao
import com.tokokharisma.kharismart.data.local.dao.CategoryDao
import com.tokokharisma.kharismart.data.local.dao.DebtDao
import com.tokokharisma.kharismart.data.local.dao.DebtPaymentDao
import com.tokokharisma.kharismart.data.local.dao.FinanceDao
import com.tokokharisma.kharismart.data.local.dao.ProductBatchDao
import com.tokokharisma.kharismart.data.local.dao.ProductDao
import com.tokokharisma.kharismart.data.local.dao.ProductPricingDao
import com.tokokharisma.kharismart.data.local.dao.RestockPlanDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.dao.TransactionDao
import com.tokokharisma.kharismart.data.local.dao.TransactionReturnDao
import com.tokokharisma.kharismart.data.local.dao.UserDao
import com.tokokharisma.kharismart.data.local.entity.BookClosingEntity
import com.tokokharisma.kharismart.data.local.entity.CategoryEntity
import com.tokokharisma.kharismart.data.local.entity.DebtEntity
import com.tokokharisma.kharismart.data.local.entity.DebtPaymentEntity
import com.tokokharisma.kharismart.data.local.entity.FinanceEntity
import com.tokokharisma.kharismart.data.local.entity.ProductBatchEntity
import com.tokokharisma.kharismart.data.local.entity.ProductEntity
import com.tokokharisma.kharismart.data.local.entity.ProductPriceTierEntity
import com.tokokharisma.kharismart.data.local.entity.ProductUnitEntity
import com.tokokharisma.kharismart.data.local.entity.RestockPlanEntity
import com.tokokharisma.kharismart.data.local.entity.RestockPlanItemEntity
import com.tokokharisma.kharismart.data.local.entity.StockMovementEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionItemEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionReturnEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionReturnItemEntity
import com.tokokharisma.kharismart.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        StockMovementEntity::class,
        TransactionEntity::class,
        TransactionItemEntity::class,
        DebtEntity::class,
        FinanceEntity::class,
        DebtPaymentEntity::class,
        RestockPlanEntity::class,
        RestockPlanItemEntity::class,
        BookClosingEntity::class,
        TransactionReturnEntity::class,
        TransactionReturnItemEntity::class,
        ProductUnitEntity::class,
        ProductPriceTierEntity::class,
        ProductBatchEntity::class
    ],
    version = 12,
    exportSchema = true
)
abstract class KharismartDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun stockMovementDao(): StockMovementDao
    abstract fun transactionDao(): TransactionDao
    abstract fun debtDao(): DebtDao
    abstract fun debtPaymentDao(): DebtPaymentDao
    abstract fun financeDao(): FinanceDao
    abstract fun restockPlanDao(): RestockPlanDao
    abstract fun bookClosingDao(): BookClosingDao
    abstract fun transactionReturnDao(): TransactionReturnDao
    abstract fun productPricingDao(): ProductPricingDao
    abstract fun productBatchDao(): ProductBatchDao

    companion object {
        const val DATABASE_NAME = "kharismart.db"

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN photo TEXT DEFAULT NULL")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `restock_plans` (
                        `plan_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `status` TEXT NOT NULL DEFAULT 'draft',
                        `budget_limit` INTEGER,
                        `notes` TEXT,
                        `created_at` TEXT NOT NULL,
                        `completed_at` TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_restock_plans_status` ON `restock_plans` (`status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_restock_plans_created_at` ON `restock_plans` (`created_at`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `restock_plan_items` (
                        `item_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `plan_id` INTEGER NOT NULL,
                        `product_id` INTEGER NOT NULL,
                        `quantity_planned` INTEGER NOT NULL,
                        `cost_price` INTEGER NOT NULL,
                        `is_received` INTEGER NOT NULL DEFAULT 0,
                        `notes` TEXT,
                        FOREIGN KEY(`plan_id`) REFERENCES `restock_plans`(`plan_id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`product_id`) REFERENCES `products`(`product_id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_restock_plan_items_plan_id` ON `restock_plan_items` (`plan_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_restock_plan_items_product_id` ON `restock_plan_items` (`product_id`)")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `book_closings` (
                        `closing_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `period_type` TEXT NOT NULL,
                        `period_date` TEXT NOT NULL,
                        `start_date` TEXT NOT NULL,
                        `end_date` TEXT NOT NULL,
                        `closed_by_user_id` INTEGER NOT NULL,
                        `opening_cash` INTEGER NOT NULL,
                        `cash_sales` INTEGER NOT NULL,
                        `qris_sales` INTEGER NOT NULL,
                        `debit_sales` INTEGER NOT NULL DEFAULT 0,
                        `credit_sales` INTEGER NOT NULL,
                        `prive_total` INTEGER NOT NULL DEFAULT 0,
                        `cash_debt_payments` INTEGER NOT NULL,
                        `qris_debt_payments` INTEGER NOT NULL,
                        `income_total` INTEGER NOT NULL,
                        `expense_total` INTEGER NOT NULL,
                        `restock_total` INTEGER NOT NULL,
                        `expected_cash` INTEGER NOT NULL,
                        `actual_cash` INTEGER NOT NULL,
                        `cash_difference` INTEGER NOT NULL,
                        `gross_profit` INTEGER NOT NULL,
                        `net_profit` INTEGER NOT NULL,
                        `transaction_count` INTEGER NOT NULL,
                        `status` TEXT NOT NULL DEFAULT 'closed',
                        `notes` TEXT,
                        `closed_at` TEXT NOT NULL,
                        FOREIGN KEY(`closed_by_user_id`) REFERENCES `users`(`user_id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_book_closings_period_type_period_date` ON `book_closings` (`period_type`, `period_date`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_book_closings_closed_by_user_id` ON `book_closings` (`closed_by_user_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_book_closings_period_date` ON `book_closings` (`period_date`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_book_closings_status` ON `book_closings` (`status`)")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `book_closings` ADD COLUMN `receivables_snapshot` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `book_closings` ADD COLUMN `reopened_reason` TEXT DEFAULT NULL")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `transactions` ADD COLUMN `status` TEXT NOT NULL DEFAULT 'completed'")
                db.execSQL("ALTER TABLE `transactions` ADD COLUMN `void_reason` TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE `transactions` ADD COLUMN `voided_at` TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE `transactions` ADD COLUMN `voided_by` INTEGER DEFAULT NULL")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `transaction_returns` (
                        `return_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `transaction_id` INTEGER NOT NULL,
                        `user_id` INTEGER NOT NULL,
                        `date` TEXT NOT NULL,
                        `refund_amount` INTEGER NOT NULL,
                        `refund_method` TEXT NOT NULL,
                        `reason` TEXT NOT NULL,
                        `notes` TEXT,
                        FOREIGN KEY(`transaction_id`) REFERENCES `transactions`(`transaction_id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`user_id`) REFERENCES `users`(`user_id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_returns_transaction_id` ON `transaction_returns` (`transaction_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_returns_user_id` ON `transaction_returns` (`user_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_returns_date` ON `transaction_returns` (`date`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `transaction_return_items` (
                        `return_item_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `return_id` INTEGER NOT NULL,
                        `transaction_item_id` INTEGER NOT NULL,
                        `product_id` INTEGER NOT NULL,
                        `quantity_returned` INTEGER NOT NULL,
                        `refund_subtotal` INTEGER NOT NULL,
                        `restock` INTEGER NOT NULL,
                        FOREIGN KEY(`return_id`) REFERENCES `transaction_returns`(`return_id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`transaction_item_id`) REFERENCES `transaction_items`(`item_id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                        FOREIGN KEY(`product_id`) REFERENCES `products`(`product_id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_return_items_return_id` ON `transaction_return_items` (`return_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_return_items_transaction_item_id` ON `transaction_return_items` (`transaction_item_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_return_items_product_id` ON `transaction_return_items` (`product_id`)")
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `products` ADD COLUMN `base_unit` TEXT NOT NULL DEFAULT 'pcs'")

                db.execSQL("ALTER TABLE `transaction_items` ADD COLUMN `unit_name` TEXT NOT NULL DEFAULT 'pcs'")
                db.execSQL("ALTER TABLE `transaction_items` ADD COLUMN `conversion_qty` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `transaction_items` ADD COLUMN `is_wholesale` INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE `transaction_return_items` ADD COLUMN `quantity_base` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `transaction_return_items` ADD COLUMN `unit_name` TEXT NOT NULL DEFAULT 'pcs'")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `product_units` (
                        `unit_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `product_id` INTEGER NOT NULL,
                        `unit_name` TEXT NOT NULL,
                        `conversion_qty` INTEGER NOT NULL,
                        `selling_price` INTEGER NOT NULL,
                        `cost_price` INTEGER,
                        `barcode` TEXT,
                        FOREIGN KEY(`product_id`) REFERENCES `products`(`product_id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_units_product_id` ON `product_units` (`product_id`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_product_units_barcode` ON `product_units` (`barcode`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `product_price_tiers` (
                        `tier_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `product_id` INTEGER NOT NULL,
                        `min_qty` INTEGER NOT NULL,
                        `unit_price` INTEGER NOT NULL,
                        FOREIGN KEY(`product_id`) REFERENCES `products`(`product_id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_price_tiers_product_id` ON `product_price_tiers` (`product_id`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_product_price_tiers_product_id_min_qty` ON `product_price_tiers` (`product_id`, `min_qty`)")
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `products` ADD COLUMN `track_expiry` INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `product_batches` (
                        `batch_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `product_id` INTEGER NOT NULL,
                        `remaining_qty` INTEGER NOT NULL,
                        `expiry_date` TEXT NOT NULL,
                        `received_at` TEXT NOT NULL,
                        `notes` TEXT,
                        FOREIGN KEY(`product_id`) REFERENCES `products`(`product_id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_batches_product_id` ON `product_batches` (`product_id`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_batches_expiry_date` ON `product_batches` (`expiry_date`)")
            }
        }

        @Volatile
        private var INSTANCE: KharismartDatabase? = null

        fun getInstance(context: Context): KharismartDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KharismartDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
