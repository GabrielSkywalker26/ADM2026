package com.adm.perros2026.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class DogDatabaseTest {
    private lateinit var dogDao: DogFavoriteDao
    private lateinit var db: DogDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, DogDatabase::class.java).build()
        dogDao = db.dogFavoriteDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun writeFavoriteAndReadInList() = runBlocking {
        val favorite = DogFavorite(imageUrl = "url1", breed = "beagle")
        dogDao.insertFavorite(favorite)
        val allFavorites = dogDao.getAllFavorites().first()
        assertEquals(allFavorites[0].imageUrl, favorite.imageUrl)
    }

    @Test
    @Throws(Exception::class)
    fun deleteFavorite() = runBlocking {
        val favorite = DogFavorite(imageUrl = "url1", breed = "beagle")
        dogDao.insertFavorite(favorite)
        dogDao.deleteFavorite("url1")
        val allFavorites = dogDao.getAllFavorites().first()
        assertTrue(allFavorites.isEmpty())
    }
}
