package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tokokharisma.kharismart.data.local.entity.CategorySalesSummary
import com.tokokharisma.kharismart.data.local.entity.RestockPlanEntity
import com.tokokharisma.kharismart.data.local.entity.RestockPlanItemDetail
import com.tokokharisma.kharismart.data.local.entity.RestockPlanItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RestockPlanDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPlan(plan: RestockPlanEntity): Long

    @Update
    suspend fun updatePlan(plan: RestockPlanEntity): Int

    @Query("SELECT * FROM restock_plans WHERE status = 'draft' ORDER BY plan_id DESC LIMIT 1")
    fun getActiveDraftPlan(): Flow<RestockPlanEntity?>

    @Query("SELECT * FROM restock_plans WHERE status = 'draft' ORDER BY plan_id DESC LIMIT 1")
    suspend fun getActiveDraftPlanDirect(): RestockPlanEntity?

    @Query("SELECT * FROM restock_plans WHERE plan_id = :planId LIMIT 1")
    fun getPlanById(planId: Long): Flow<RestockPlanEntity?>

    @Query("SELECT * FROM restock_plans WHERE plan_id = :planId LIMIT 1")
    suspend fun getPlanByIdDirect(planId: Long): RestockPlanEntity?

    @Query("SELECT * FROM restock_plans ORDER BY plan_id DESC")
    fun getAllPlans(): Flow<List<RestockPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanItem(item: RestockPlanItemEntity): Long

    @Update
    suspend fun updatePlanItem(item: RestockPlanItemEntity): Int

    @Query("DELETE FROM restock_plan_items WHERE item_id = :itemId")
    suspend fun deletePlanItem(itemId: Long): Int

    @Query("DELETE FROM restock_plan_items WHERE plan_id = :planId")
    suspend fun deleteAllItemsByPlanId(planId: Long): Int

    @Query("SELECT * FROM restock_plan_items WHERE item_id = :itemId LIMIT 1")
    suspend fun getPlanItemByIdDirect(itemId: Long): RestockPlanItemEntity?

    @Query("SELECT * FROM restock_plan_items WHERE plan_id = :planId AND product_id = :productId LIMIT 1")
    suspend fun getPlanItemByProductDirect(planId: Long, productId: Long): RestockPlanItemEntity?

    @Query("""
        SELECT 
            rpi.item_id AS item_id,
            rpi.plan_id AS plan_id,
            rpi.product_id AS product_id,
            p.name AS product_name,
            p.barcode AS barcode,
            p.category_id AS category_id,
            c.name AS category_name,
            p.stock AS current_stock,
            p.min_stock AS min_stock,
            rpi.quantity_planned AS quantity_planned,
            rpi.cost_price AS cost_price,
            p.price AS selling_price,
            rpi.is_received AS is_received,
            rpi.notes AS notes
        FROM restock_plan_items rpi
        JOIN products p ON rpi.product_id = p.product_id
        JOIN categories c ON p.category_id = c.category_id
        WHERE rpi.plan_id = :planId
        ORDER BY c.name ASC, p.name ASC
    """)
    fun getItemsForPlan(planId: Long): Flow<List<RestockPlanItemDetail>>

    @Query("""
        SELECT 
            rpi.item_id AS item_id,
            rpi.plan_id AS plan_id,
            rpi.product_id AS product_id,
            p.name AS product_name,
            p.barcode AS barcode,
            p.category_id AS category_id,
            c.name AS category_name,
            p.stock AS current_stock,
            p.min_stock AS min_stock,
            rpi.quantity_planned AS quantity_planned,
            rpi.cost_price AS cost_price,
            p.price AS selling_price,
            rpi.is_received AS is_received,
            rpi.notes AS notes
        FROM restock_plan_items rpi
        JOIN products p ON rpi.product_id = p.product_id
        JOIN categories c ON p.category_id = c.category_id
        WHERE rpi.plan_id = :planId
        ORDER BY c.name ASC, p.name ASC
    """)
    suspend fun getItemsForPlanDirect(planId: Long): List<RestockPlanItemDetail>

    @Query("""
        SELECT 
            c.category_id AS category_id,
            c.name AS category_name,
            COALESCE(SUM(ti.quantity), 0) AS total_units_sold,
            COALESCE(SUM(ti.subtotal), 0) AS total_sales_revenue
        FROM categories c
        LEFT JOIN products p ON c.category_id = p.category_id
        LEFT JOIN transaction_items ti ON p.product_id = ti.product_id
        LEFT JOIN transactions t ON ti.transaction_id = t.transaction_id AND (t.date >= :startDate OR :startDate IS NULL)
        GROUP BY c.category_id
        ORDER BY total_sales_revenue DESC
    """)
    fun getCategorySalesSummarySince(startDate: String?): Flow<List<CategorySalesSummary>>
}
