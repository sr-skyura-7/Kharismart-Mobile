package com.tokokharisma.kharismart

import android.app.Application
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.data.repository.UserRepositoryImpl
import com.tokokharisma.kharismart.domain.repository.UserRepository

class KharismartApp : Application() {

    lateinit var database: KharismartDatabase
        private set

    lateinit var userRepository: UserRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = KharismartDatabase.getInstance(this)
        userRepository = UserRepositoryImpl(database.userDao())
    }

    companion object {
        lateinit var instance: KharismartApp
            private set
    }
}
