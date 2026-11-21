package com.tokokharisma.kharismart.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tokokharisma.kharismart.data.local.dao.CategoryDao
import com.tokokharisma.kharismart.data.local.dao.DebtDao
import com.tokokharisma.kharismart.data.local.dao.DebtPaymentDao
import com.tokokharisma.kharismart.data.local.dao.FinanceDao
import com.tokokharisma.kharismart.data.local.dao.ProductDao
import com.tokokharisma.kharismart.data.local.dao.RestockPlanDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.dao.TransactionDao
import com.tokokharisma.kharismart.data.local.dao.UserDao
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
        RestockPlanItemEntity::class
    ],
    version = 7,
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

        @Volatile
        private var INSTANCE: KharismartDatabase? = null

        fun getInstance(context: Context): KharismartDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KharismartDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_5_6, MIGRATION_6_7)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
