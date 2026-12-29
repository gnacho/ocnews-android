package app.ocnews.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FolderEntity::class, FeedEntity::class, ItemEntity::class],
    version = 4,
    exportSchema = false,
)
abstract class OcnewsDatabase : RoomDatabase() {
    abstract fun folderDao(): FolderDao
    abstract fun feedDao(): FeedDao
    abstract fun itemDao(): ItemDao

    companion object {
        // v4 adds the local-save flag behind the "Local articles" scope.
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE item ADD COLUMN savedLocally INTEGER NOT NULL DEFAULT 0")
            }
        }

        // v3 stores the server-side full text for offline reading.
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE item ADD COLUMN fullBody TEXT")
            }
        }

        // v2 adds the thumbnailUrl column so list queries can skip the body.
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE item ADD COLUMN thumbnailUrl TEXT")
            }
        }
    }
}
