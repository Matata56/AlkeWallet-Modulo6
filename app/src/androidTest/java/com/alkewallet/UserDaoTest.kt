package com.alkewallet

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.alkewallet.data.local.AppDatabase
import com.alkewallet.data.local.UserDao
import com.alkewallet.model.User
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserDaoTest {
    private lateinit var db: AppDatabase
    private lateinit var dao: UserDao

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(), AppDatabase::class.java).build()
        dao = db.userDao()
    }
    @After fun close() { db.close() }

    @Test fun insertAndLogin() = runBlocking {
        dao.insert(User(name = "Ana", email = "a@a.com", password = "123456"))
        val u = dao.login("a@a.com", "123456")
        Assert.assertNotNull(u)
        Assert.assertEquals("Ana", u?.name)
    }
}
