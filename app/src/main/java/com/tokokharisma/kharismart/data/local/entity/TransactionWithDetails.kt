package com.tokokharisma.kharismart.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class TransactionWithDetails(
    @Embedded val transaction: TransactionEntity,
    @Relation(
        parentColumn = "user_id",
        entityColumn = "user_id"
    )
    val user: UserEntity?,
    @Relation(
        entity = TransactionItemEntity::class,
        parentColumn = "transaction_id",
        entityColumn = "transaction_id"
    )
    val items: List<TransactionItemWithProduct>
)

data class TransactionItemWithProduct(
    @Embedded val item: TransactionItemEntity,
    @Relation(
        parentColumn = "product_id",
        entityColumn = "product_id"
    )
    val product: ProductEntity?
)
