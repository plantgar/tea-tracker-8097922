package com.plantgar.teatracker.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TeaDatabaseTest {
    private lateinit var database: TeaDatabase

    @Before
    fun createDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            TeaDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertsAndDeletesEntry() = runBlocking {
        val dao = database.teaEntryDao()
        val entry = TeaEntryEntity(
            name = "Лун Цзин",
            type = "Зелёный",
            volumeMl = 180,
            temperatureC = 75.0,
            note = "Первый пролив",
            timestampMillis = 123,
            latitude = null,
            longitude = null,
        )

        dao.insert(entry)
        val inserted = dao.observeAll().first().single()
        assertEquals("Лун Цзин", inserted.name)
        assertEquals(180, inserted.volumeMl)

        dao.delete(inserted)
        assertEquals(emptyList<TeaEntryEntity>(), dao.observeAll().first())
    }
}
