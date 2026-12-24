package com.tokokharisma.kharismart.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "book_closings",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["closed_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["period_type", "period_date"], unique = true),
        Index(value = ["closed_by_user_id"]),
        Index(value = ["period_date"]),
        Index(value = ["status"])
    ]
)
data class BookClosingEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "closing_id")
    val closingId: Long = 0,

    @ColumnInfo(name = "period_type")
    val periodType: String, // "daily" or "monthly"

    @ColumnInfo(name = "period_date")
    val periodDate: String, // "YYYY-MM-DD" for daily, "YYYY-MM" for monthly

    @ColumnInfo(name = "start_date")
    val startDate: String,

    @ColumnInfo(name = "end_date")
    val endDate: String,

    @ColumnInfo(name = "closed_by_user_id")
    val closedByUserId: Long,

    @ColumnInfo(name = "opening_cash")
    val openingCash: Long,

    @ColumnInfo(name = "cash_sales")
    val cashSales: Long,

    @ColumnInfo(name = "qris_sales")
    val qrisSales: Long,

    @ColumnInfo(name = "debit_sales")
    val debitSales: Long = 0,

    @ColumnInfo(name = "credit_sales")
    val creditSales: Long,

    @ColumnInfo(name = "prive_total")
    val priveTotal: Long = 0,

    @ColumnInfo(name = "cash_debt_payments")
    val cashDebtPayments: Long,

    @ColumnInfo(name = "qris_debt_payments")
    val qrisDebtPayments: Long,

    @ColumnInfo(name = "income_total")
    val incomeTotal: Long,

    @ColumnInfo(name = "expense_total")
    val expenseTotal: Long,

    @ColumnInfo(name = "restock_total")
    val restockTotal: Long,

    @ColumnInfo(name = "expected_cash")
    val expectedCash: Long,

    @ColumnInfo(name = "actual_cash")
    val actualCash: Long,

    @ColumnInfo(name = "cash_difference")
    val cashDifference: Long,

    @ColumnInfo(name = "gross_profit")
    val grossProfit: Long,

    @ColumnInfo(name = "net_profit")
    val netProfit: Long,

    @ColumnInfo(name = "transaction_count")
    val transactionCount: Int,

    @ColumnInfo(name = "receivables_snapshot")
    val receivablesSnapshot: Long = 0,

    @ColumnInfo(name = "status")
    val status: String = "closed", // "closed" or "reopened"

    @ColumnInfo(name = "reopened_reason")
    val reopenedReason: String? = null,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "closed_at")
    val closedAt: String
)

data class BookClosingWithUser(
    @Embedded
    val closing: BookClosingEntity,
    @Relation(
        parentColumn = "closed_by_user_id",
        entityColumn = "user_id"
    )
    val closedByUser: UserEntity?
)
