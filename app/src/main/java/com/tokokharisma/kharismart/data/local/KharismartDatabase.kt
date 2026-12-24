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
import com.tokokharisma.kharismart.data.local.dao.ProductDao
import com.tokokharisma.kharismart.data.local.dao.RestockPlanDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.dao.TransactionDao
import com.tokokharisma.kharismart.data.local.dao.UserDao
import com.tokokharisma.kharismart.data.local.entity.BookClosingEntity
import com.tokokharisma.kharismart.data.local.entity.CategoryEntity
import com.tokokharisma.kharismart.data.local.entity.DebtEntity
import com.tokokharisma.kharismart.data.local.entity.DebtPaymentEntity
import com.tokokharisma.kharismart.data.local.entity.FinanceEntity
import com.tokokharisma.kharismart.data.local.entity.ProductEntity
import com.tokokharisma.kharismart.data.local.entity.RestockPlanEntity
import com.tokokharisma.kharismart.data.local.entity.RestockPlanItemEntity
import com.tokokharisma.kharismart.data.local.entity.StockMovementEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionEntity
import com.tokokharisma.kharismart.data.local.entity.TransactionItemEntity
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
        BookClosingEntity::class
    ],
    version = 9,
    exportSchema = false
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

        @Volatile
        private var INSTANCE: KharismartDatabase? = null

        fun getInstance(context: Context): KharismartDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KharismartDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
