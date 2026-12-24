package com.example.a212603_NurainUmairah_drnorizal_Project2.data.local

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.ChatDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.ListingEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.UserEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.NotificationEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.ListingDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.NotificationDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.UserDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.ChatEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.MessageEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.LocationDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.LocationEntity

@Database(
    entities = [
        ListingEntity::class,
        UserEntity::class,
        NotificationEntity::class,
        ChatEntity::class,
        MessageEntity::class,
        LocationEntity::class
    ],
    version = 17,
    exportSchema = false
)
abstract class ShareHubDatabase : RoomDatabase() {

    abstract fun listingDao(): ListingDao
    abstract fun userDao(): UserDao
    abstract fun notificationDao(): NotificationDao
    abstract fun chatDao(): ChatDao
    abstract fun locationDao(): LocationDao

    companion object {

        @Volatile
        private var Instance: ShareHubDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {

            override fun migrate(db: SupportSQLiteDatabase) {

                // Create a new notifications table with userId
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notifications_new (
                        notificationId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        message TEXT NOT NULL,
                        type TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        isRead INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                // Preserve old notifications.
                // Old notifications have no known owner, so assign userId = 0.
                db.execSQL(
                    """
                    INSERT INTO notifications_new (
                        notificationId,
                        userId,
                        title,
                        message,
                        type,
                        timestamp,
                        isRead
                    )
                    SELECT
                        notificationId,
                        0,
                        title,
                        message,
                        type,
                        timestamp,
                        isRead
                    FROM notifications
                    """.trimIndent()
                )

                // Replace the old table
                db.execSQL("DROP TABLE notifications")

                db.execSQL(
                    "ALTER TABLE notifications_new RENAME TO notifications"
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                Log.d("ShareHubDB", "MIGRATION 4 TO 5 STARTED")

                db.execSQL(
                    """
            ALTER TABLE users
            ADD COLUMN isCommunityMember INTEGER NOT NULL DEFAULT 0
            """.trimIndent()
                )
                Log.d("ShareHubDB", "MIGRATION 4 TO 5 COMPLETED")

            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                Log.d("ShareHubDB", "MIGRATION 5 TO 6 STARTED")

                // Add ownerId to existing listings table
                db.execSQL(
                    """
            ALTER TABLE listings
            ADD COLUMN ownerId INTEGER NOT NULL DEFAULT 0
            """.trimIndent()
                )

                // Create chats table
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS chats (
                chatId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userAId INTEGER NOT NULL,
                userBId INTEGER NOT NULL,
                listingId INTEGER,
                lastMessage TEXT NOT NULL,
                lastMessageTime INTEGER NOT NULL
            )
            """.trimIndent()
                )

                // Create messages table
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS messages (
                messageId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                chatId INTEGER NOT NULL,
                senderId INTEGER NOT NULL,
                text TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                isRead INTEGER NOT NULL,
                FOREIGN KEY(chatId)
                REFERENCES chats(chatId)
                ON UPDATE NO ACTION
                ON DELETE CASCADE
            )
            """.trimIndent()
                )

                // Create index
                db.execSQL(
                    """
            CREATE INDEX IF NOT EXISTS index_messages_chatId
            ON messages(chatId)
            """.trimIndent()
                )

                Log.d("ShareHubDB", "MIGRATION 5 TO 6 COMPLETED")
            }
        }
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                Log.d("ShareHubDB", "MIGRATION 6 TO 7 STARTED")

                val cursor = db.query("PRAGMA table_info(listings)")
                var ownerIdExists = false

                while (cursor.moveToNext()) {
                    val columnName = cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                    )

                    if (columnName == "ownerId") {
                        ownerIdExists = true
                        break
                    }
                }

                cursor.close()

                if (!ownerIdExists) {
                    db.execSQL("""
                ALTER TABLE listings
                ADD COLUMN ownerId INTEGER NOT NULL DEFAULT 0
            """.trimIndent())
                }

                Log.d("ShareHubDB", "MIGRATION 6 TO 7 COMPLETED")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {

                Log.d("ShareHubDB", "MIGRATION 7 TO 8 STARTED")

                db.execSQL(
                    "ALTER TABLE messages ADD COLUMN listingId INTEGER"
                )

                db.execSQL(
                    "ALTER TABLE messages ADD COLUMN listingTitle TEXT"
                )

                db.execSQL(
                    """
            CREATE INDEX IF NOT EXISTS index_messages_listingId
            ON messages(listingId)
            """.trimIndent()
                )

                Log.d("ShareHubDB", "MIGRATION 7 TO 8 COMPLETED")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE users ADD COLUMN firebaseUid TEXT"
                )

                Log.d("ShareHubDB", "MIGRATION 8 TO 9 COMPLETED")
            }
        }


        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE listings ADD COLUMN cloudId TEXT DEFAULT NULL"
                )

                Log.d("ShareHubDB", "MIGRATION 9 TO 10 COMPLETED")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE chats ADD COLUMN firestoreChatId TEXT"
                )

                db.execSQL(
                    "ALTER TABLE messages ADD COLUMN firestoreMessageId TEXT"
                )

                db.execSQL(
                    "ALTER TABLE messages ADD COLUMN senderUid TEXT"
                )

                Log.d("ShareHubDB", "MIGRATION 10 TO 11 COMPLETED")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE chats ADD COLUMN userAUid TEXT"
                )

                db.execSQL(
                    "ALTER TABLE chats ADD COLUMN userBUid TEXT"
                )

                db.execSQL(
                    "ALTER TABLE chats ADD COLUMN otherUserName TEXT"
                )

                Log.d("ShareHubDB", "MIGRATION 11 TO 12 COMPLETED")
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {

                // Remove duplicate Firestore messages, keeping one record.
                db.execSQL(
                    """
            DELETE FROM messages
            WHERE firestoreMessageId IS NOT NULL
            AND messageId NOT IN (
                SELECT MIN(messageId)
                FROM messages
                WHERE firestoreMessageId IS NOT NULL
                GROUP BY firestoreMessageId
            )
            """.trimIndent()
                )

                // Prevent the same Firestore message from being inserted twice.
                db.execSQL(
                    """
            CREATE UNIQUE INDEX IF NOT EXISTS
            index_messages_firestoreMessageId
            ON messages(firestoreMessageId)
            """.trimIndent()
                )

                Log.d("ShareHubDB", "MIGRATION 12 TO 13 COMPLETED")
            }
        }


        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {

                Log.d("ShareHubDB", "MIGRATION 13 TO 14 STARTED")

                // Create new notifications table
                db.execSQL(
                    """
            CREATE TABLE notifications_new (
                notificationId TEXT NOT NULL PRIMARY KEY,
                userId INTEGER NOT NULL,
                firebaseUid TEXT,
                title TEXT NOT NULL,
                message TEXT NOT NULL,
                type TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                isRead INTEGER NOT NULL
            )
            """.trimIndent()
                )

                // Preserve existing notifications and generate new UUIDs
                db.execSQL(
                    """
            INSERT INTO notifications_new (
                notificationId,
                userId,
                firebaseUid,
                title,
                message,
                type,
                timestamp,
                isRead
            )
            SELECT
                lower(hex(randomblob(16))),
                userId,
                NULL,
                title,
                message,
                type,
                timestamp,
                isRead
            FROM notifications
            """.trimIndent()
                )

                // Replace old table
                db.execSQL("DROP TABLE notifications")

                db.execSQL(
                    "ALTER TABLE notifications_new RENAME TO notifications"
                )

                Log.d("ShareHubDB", "MIGRATION 13 TO 14 COMPLETED")
            }
        }

        private val MIGRATION_14_15 = object : Migration(14, 15) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS locations (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                latitude REAL NOT NULL,
                longitude REAL NOT NULL,
                address TEXT NOT NULL,
                timestamp INTEGER NOT NULL,
                firebaseUid TEXT
            )
            """.trimIndent()
                )

                Log.d("ShareHubDB", "MIGRATION 14 TO 15 COMPLETED")
            }
        }

        private val MIGRATION_15_16 = object : Migration(15, 16) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            ALTER TABLE listings
            ADD COLUMN pickupAddress TEXT NOT NULL DEFAULT ''
            """.trimIndent()
                )

                db.execSQL(
                    """
            ALTER TABLE listings
            ADD COLUMN pickupLatitude REAL
            """.trimIndent()
                )

                db.execSQL(
                    """
            ALTER TABLE listings
            ADD COLUMN pickupLongitude REAL
            """.trimIndent()
                )

                Log.d("ShareHubDB", "MIGRATION 15 TO 16 COMPLETED")
            }
        }

        private val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE listings ADD COLUMN ownerUid TEXT DEFAULT NULL")
                Log.d("ShareHubDB", "MIGRATION 16 TO 17 COMPLETED")
            }
        }

        fun getDatabase(context: Context): ShareHubDatabase {
            Log.d("ShareHubDB", "GET DATABASE CALLED")
            return Instance ?: synchronized(this) {

                Room.databaseBuilder(
                    context.applicationContext,
                    ShareHubDatabase::class.java,
                    "sharehub_database"
                )
                    .addMigrations(
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11,
                        MIGRATION_11_12,
                        MIGRATION_12_13,
                        MIGRATION_13_14,
                        MIGRATION_14_15,
                        MIGRATION_15_16,
                        MIGRATION_16_17
                    )
                    .build()
                    .also {
                        Log.d("ShareHubDB", "DATABASE INSTANCE CREATED")
                        Instance = it
                    }
            }
        }
    }
}