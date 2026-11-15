package com.tokokharisma.kharismart

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.local.dao.CategoryDao
import com.tokokharisma.kharismart.data.local.dao.ProductDao
import com.tokokharisma.kharismart.data.local.dao.StockMovementDao
import com.tokokharisma.kharismart.data.local.entity.CategoryEntity
import com.tokokharisma.kharismart.data.local.entity.ProductEntity
import com.tokokharisma.kharismart.data.local.entity.StockMovementEntity
import com.tokokharisma.kharismart.utils.media.ImageStorageHelper
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class InventoryDaoTest {

    private lateinit var database: KharismartDatabase
    private lateinit var categoryDao: CategoryDao
    private lateinit var productDao: ProductDao
    private lateinit var stockMovementDao: StockMovementDao
    private lateinit var context: Context

    @Before
    fun createDb() {
        context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, KharismartDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        categoryDao = database.categoryDao()
        productDao = database.productDao()
        stockMovementDao = database.stockMovementDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertCategoryAndProductSuccessfully() = runBlocking {
        val catId = categoryDao.insertCategory(CategoryEntity(name = "Makanan"))
        assertTrue(catId > 0)

        val prodId = productDao.insertProduct(
            ProductEntity(
                name = "Biskuit Roma",
                barcode = "123456789",
                categoryId = catId,
                price = 8000L,
                costPrice = 6000L,
                stock = 20,
                minStock = 5
            )
        )
        assertTrue(prodId > 0)

        val retrieved = productDao.getProductByIdDirect(prodId)
        assertNotNull(retrieved)
        assertEquals("Biskuit Roma", retrieved?.name)
        assertEquals(catId, retrieved?.categoryId)
        assertEquals(8000L, retrieved?.price)
        assertEquals(20, retrieved?.stock)
    }

    @Test
    fun foreignKeyConstraintPreventsDeletingCategoryWithActiveProducts() = runBlocking {
        val catId = categoryDao.insertCategory(CategoryEntity(name = "Minuman"))
        productDao.insertProduct(
            ProductEntity(
                name = "Teh Botol",
                categoryId = catId,
                price = 4000L,
                costPrice = 3000L,
                stock = 15,
                minStock = 5
            )
        )

        // Count products
        val count = categoryDao.countProductsByCategoryId(catId)
        assertEquals(1, count)

        // Attempting to delete category when products reference it must fail with SQLiteConstraintException
        try {
            categoryDao.deleteCategory(CategoryEntity(categoryId = catId, name = "Minuman"))
            fail("Deleting category with existing product should throw SQLiteConstraintException")
        } catch (e: SQLiteConstraintException) {
            // Expected
            assertTrue(true)
        }
    }

    @Test
    fun stockMovementAuditTrailTracksChanges() = runBlocking {
        val catId = categoryDao.insertCategory(CategoryEntity(name = "Alat Tulis"))
        val prodId = productDao.insertProduct(
            ProductEntity(name = "Buku Tulis", categoryId = catId, price = 5000L, costPrice = 3500L, stock = 10)
        )

        val movementId = stockMovementDao.insertMovement(
            StockMovementEntity(
                productId = prodId,
                type = "restock",
                quantityChange = 15,
                stockAfter = 25,
                totalCost = 15 * 3500L,
                notes = "Faktur #001",
                createdAt = "2026-11-15T20:00:00+07:00"
            )
        )
        assertTrue(movementId > 0)
    }

    @Test
    fun imageStorageDirectoryCanBeReadAndWritten() {
        val dir = ImageStorageHelper.getPhotosDirectory(context)
        assertTrue("Photos directory must exist", dir.exists())

        // Test writing a sample dummy photo file
        val testFile = File(dir, "test_sample.jpg")
        testFile.writeText("sample photo bytes")
        assertTrue(testFile.exists())

        val retrievedFile = ImageStorageHelper.getPhotoFile(context, "test_sample.jpg")
        assertNotNull(retrievedFile)

        val deleted = ImageStorageHelper.deletePhoto(context, "test_sample.jpg")
        assertTrue(deleted)
        assertNull(ImageStorageHelper.getPhotoFile(context, "test_sample.jpg"))
    }
}
