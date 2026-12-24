package com.tokokharisma.kharismart

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.repository.BookClosingRepositoryImpl
import com.tokokharisma.kharismart.data.repository.DashboardRepositoryImpl
import com.tokokharisma.kharismart.data.repository.DebtRepositoryImpl
import com.tokokharisma.kharismart.data.repository.FinanceRepositoryImpl
import com.tokokharisma.kharismart.data.repository.InventoryRepositoryImpl
import com.tokokharisma.kharismart.data.repository.RestockRepositoryImpl
import com.tokokharisma.kharismart.data.repository.SaleRepositoryImpl
import com.tokokharisma.kharismart.data.repository.UserRepositoryImpl
import com.tokokharisma.kharismart.domain.repository.BookClosingRepository
import com.tokokharisma.kharismart.domain.repository.DashboardRepository
import com.tokokharisma.kharismart.domain.repository.DebtRepository
import com.tokokharisma.kharismart.domain.repository.FinanceRepository
import com.tokokharisma.kharismart.domain.repository.InventoryRepository
import com.tokokharisma.kharismart.domain.repository.RestockRepository
import com.tokokharisma.kharismart.domain.repository.SaleRepository
import com.tokokharisma.kharismart.domain.repository.UserRepository
import com.tokokharisma.kharismart.utils.preferences.StorePreferencesHelper

class KharismartApp : Application(), ImageLoaderFactory {

    lateinit var database: KharismartDatabase
        private set

    lateinit var userRepository: UserRepository
        private set

    lateinit var inventoryRepository: InventoryRepository
        private set

    lateinit var saleRepository: SaleRepository
        private set

    lateinit var debtRepository: DebtRepository
        private set

    lateinit var financeRepository: FinanceRepository
        private set

    lateinit var dashboardRepository: DashboardRepository
        private set

    lateinit var restockRepository: RestockRepository
        private set

    lateinit var bookClosingRepository: BookClosingRepository
        private set

    lateinit var preferencesHelper: StorePreferencesHelper
        private set

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(50L * 1024 * 1024)
                    .build()
            }
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        com.tokokharisma.kharismart.utils.audio.SoundEffectHelper.init(this)
        database = KharismartDatabase.getInstance(this)
        preferencesHelper = StorePreferencesHelper(this)
        userRepository = UserRepositoryImpl(database.userDao())
        inventoryRepository = InventoryRepositoryImpl(
            database = database,
            categoryDao = database.categoryDao(),
            productDao = database.productDao(),
            stockMovementDao = database.stockMovementDao(),
            productPricingDao = database.productPricingDao(),
            productBatchDao = database.productBatchDao()
        )
        saleRepository = SaleRepositoryImpl(
            database = database,
            productDao = database.productDao(),
            transactionDao = database.transactionDao(),
            stockMovementDao = database.stockMovementDao(),
            debtDao = database.debtDao(),
            bookClosingDao = database.bookClosingDao(),
            transactionReturnDao = database.transactionReturnDao(),
            financeDao = database.financeDao(),
            productPricingDao = database.productPricingDao(),
            productBatchDao = database.productBatchDao()
        )
        debtRepository = DebtRepositoryImpl(
            database = database,
            debtDao = database.debtDao(),
            debtPaymentDao = database.debtPaymentDao(),
            bookClosingDao = database.bookClosingDao()
        )
        financeRepository = FinanceRepositoryImpl(
            financeDao = database.financeDao(),
            bookClosingDao = database.bookClosingDao()
        )
        dashboardRepository = DashboardRepositoryImpl(
            transactionDao = database.transactionDao(),
            debtDao = database.debtDao(),
            debtPaymentDao = database.debtPaymentDao(),
            financeDao = database.financeDao(),
            stockMovementDao = database.stockMovementDao(),
            productDao = database.productDao(),
            preferencesHelper = preferencesHelper
        )
        restockRepository = RestockRepositoryImpl(
            database = database,
            restockPlanDao = database.restockPlanDao(),
            productDao = database.productDao(),
            stockMovementDao = database.stockMovementDao(),
            transactionDao = database.transactionDao(),
            debtPaymentDao = database.debtPaymentDao(),
            financeDao = database.financeDao()
        )
        bookClosingRepository = BookClosingRepositoryImpl(
            bookClosingDao = database.bookClosingDao(),
            transactionDao = database.transactionDao(),
            debtPaymentDao = database.debtPaymentDao(),
            financeDao = database.financeDao(),
            stockMovementDao = database.stockMovementDao(),
            userDao = database.userDao(),
            debtDao = database.debtDao()
        )
    }

    companion object {
        lateinit var instance: KharismartApp
            private set
    }
}
