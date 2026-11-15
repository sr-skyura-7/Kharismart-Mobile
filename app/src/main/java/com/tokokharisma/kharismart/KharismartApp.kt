package com.tokokharisma.kharismart

import android.app.Application
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.repository.InventoryRepositoryImpl
import com.tokokharisma.kharismart.data.repository.SaleRepositoryImpl
import com.tokokharisma.kharismart.data.repository.UserRepositoryImpl
import com.tokokharisma.kharismart.domain.repository.InventoryRepository
import com.tokokharisma.kharismart.domain.repository.SaleRepository
import com.tokokharisma.kharismart.domain.repository.UserRepository

class KharismartApp : Application() {

    lateinit var database: KharismartDatabase
        private set

    lateinit var userRepository: UserRepository
        private set

    lateinit var inventoryRepository: InventoryRepository
        private set

    lateinit var saleRepository: SaleRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = KharismartDatabase.getInstance(this)
        userRepository = UserRepositoryImpl(database.userDao())
        inventoryRepository = InventoryRepositoryImpl(
            database = database,
            categoryDao = database.categoryDao(),
            productDao = database.productDao(),
            stockMovementDao = database.stockMovementDao()
        )
        saleRepository = SaleRepositoryImpl(
            database = database,
            productDao = database.productDao(),
            transactionDao = database.transactionDao(),
            stockMovementDao = database.stockMovementDao(),
            debtDao = database.debtDao()
        )
    }

    companion object {
        lateinit var instance: KharismartApp
            private set
    }
}
