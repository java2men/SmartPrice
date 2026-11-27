package ru.embtlab.smartprice.data.local.db

import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val testDbName = "migration-test-db"
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setUp() {
        context.deleteDatabase(testDbName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(testDbName)
    }

    @Test
    fun migrate1To2_preservesExistingHistoryAndAddsItemsJsonColumn() = runBlocking {
        // 1. Создаём чистую SQLite БД версии 1 по старой схеме (без itemsJson)
        val callback = object : SupportSQLiteOpenHelper.Callback(1) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `comparison_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `bestProductName` TEXT NOT NULL,
                        `bestUnitPriceFormatted` TEXT NOT NULL,
                        `savingsInfo` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
        }

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(testDbName)
                .callback(callback)
                .build()
        )

        helper.writableDatabase.use { db ->
            db.execSQL(
                """
                INSERT INTO comparison_history 
                (id, title, bestProductName, bestUnitPriceFormatted, savingsInfo, timestamp) 
                VALUES (1, 'Молоко vs Кефир', 'Молоко', '89.00 ₽ / л', 'Выгоднее на 15.0%', 1700000000000)
                """.trimIndent()
            )
        }
        helper.close()

        // 2. Открываем БД через Room: выполнится MIGRATION_1_2 и встроенная валидация схемы Room
        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, testDbName)
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()

        // 3. Проверяем через DAO, что старая запись уцелела, а itemsJson стал пустым списком
        val history = roomDb.historyDao().getAllHistory().first()
        assertEquals(1, history.size)

        val record = history.first().toDomain()
        assertEquals("Молоко vs Кефир", record.title)
        assertEquals("Молоко", record.bestProductName)
        assertEquals("89.00 ₽ / л", record.bestUnitPriceFormatted)
        assertTrue(record.items.isEmpty())

        roomDb.close()
    }
}
