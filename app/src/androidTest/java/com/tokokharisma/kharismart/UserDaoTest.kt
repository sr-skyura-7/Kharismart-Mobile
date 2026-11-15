package com.tokokharisma.kharismart

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.local.dao.UserDao
import com.tokokharisma.kharismart.data.local.entity.UserEntity
import com.tokokharisma.kharismart.domain.model.Role
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserDaoTest {

    private lateinit var database: KharismartDatabase
    private lateinit var userDao: UserDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, KharismartDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        userDao = database.userDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndRetrieveUser() = runBlocking {
        val user = UserEntity(
            username = "admin",
            name = "Owner Toko",
            pinHash = "salt:hash",
            role = Role.ADMIN,
            status = 1
        )
        val id = userDao.insertUser(user)
        assertTrue(id > 0)

        val retrieved = userDao.getUserByIdDirect(id)
        assertNotNull(retrieved)
        assertEquals("admin", retrieved?.username)
        assertEquals("Owner Toko", retrieved?.name)
        assertEquals(Role.ADMIN, retrieved?.role)
    }

    @Test
    fun getActiveAdminCountReflectsInsertedAdmins() = runBlocking {
        assertEquals(0, userDao.getActiveAdminCountDirect())

        userDao.insertUser(
            UserEntity(username = "admin1", name = "Admin 1", pinHash = "salt:hash1", role = Role.ADMIN, status = 1)
        )
        userDao.insertUser(
            UserEntity(username = "cashier1", name = "Kasir 1", pinHash = "salt:hash2", role = Role.CASHIER, status = 1)
        )

        assertEquals(1, userDao.getActiveAdminCountDirect())
        assertEquals(2, userDao.getUsersCountDirect())
    }
}
