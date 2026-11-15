package com.tokokharisma.kharismart.domain.model

data class CartItem(
    val product: Product,
    val quantity: Int = 1,
    val customPrice: Long? = null // if adjusted in cart per PRD 3.4
) {
    val effectivePrice: Long get() = customPrice ?: product.price
    val subtotal: Long get() = effectivePrice * quantity
    val cogsSubtotal: Long get() = product.costPrice * quantity
}
