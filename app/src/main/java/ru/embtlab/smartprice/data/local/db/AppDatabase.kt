package ru.embtlab.smartprice.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ru.embtlab.smartprice.data.local.db.converter.ProductListConverter
import ru.embtlab.smartprice.data.local.db.dao.ComparisonHistoryDao
import ru.embtlab.smartprice.data.local.db.entity.ComparisonHistoryEntity

@Database(
    entities = [ComparisonHistoryEntity::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(ProductListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): ComparisonHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE comparison_history ADD COLUMN itemsJson TEXT NOT NULL DEFAULT '[]'"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smart_price_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}