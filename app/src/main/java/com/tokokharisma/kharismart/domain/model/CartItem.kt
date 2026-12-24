package com.tokokharisma.kharismart.domain.model

data class CartItem(
    val product: Product,
    val quantity: Int = 1,
    val customPrice: Long? = null, // if adjusted in cart per PRD 3.4
    val selectedUnit: ProductUnit? = null // null = base unit
) {
    val unitName: String get() = selectedUnit?.unitName ?: product.baseUnit
    val conversionQty: Int get() = selectedUnit?.conversionQty?.coerceAtLeast(1) ?: 1
    val baseQuantity: Int get() = quantity * conversionQty

    val matchingTier: ProductPriceTier?
        get() = if (selectedUnit == null) product.findBestPriceTier(quantity) else null

    val isWholesaleApplied: Boolean
        get() = customPrice == null && matchingTier != null

    val effectivePrice: Long
        get() = customPrice
            ?: selectedUnit?.sellingPrice
            ?: matchingTier?.unitPrice
            ?: product.price

    val effectiveCostPrice: Long
        get() = selectedUnit?.costPrice ?: (product.costPrice * conversionQty)

    val subtotal: Long get() = effectivePrice * quantity
    val cogsSubtotal: Long get() = effectiveCostPrice * quantity

    /** Unique key distinguishing base unit vs alternate unit of the same product in the cart */
    val cartKey: String get() = "${product.productId}:${selectedUnit?.unitId ?: 0L}"
}
