package com.example.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

// --- Entities ---

@Entity(tableName = "emergency_contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val relationship: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "network_alerts")
data class NetworkAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val alertType: String, // "danger", "warning", "info"
    val reporter: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "assistant_logs")
data class AssistantLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "user", "ai"
    val message: String,
    val mood: String = "Normal",
    val timestamp: Long = System.currentTimeMillis()
)

// --- DAOs ---

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY id DESC")
    fun getAllContacts(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    @Query("DELETE FROM emergency_contacts WHERE id = :id")
    suspend fun deleteContact(id: Long)
}

@Dao
interface NetworkAlertDao {
    @Query("SELECT * FROM network_alerts ORDER BY timestamp DESC")
    fun getAllAlerts(): Flow<List<NetworkAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: NetworkAlertEntity)
}

@Dao
interface AssistantLogDao {
    @Query("SELECT * FROM assistant_logs ORDER BY timestamp ASC")
    fun getAllLogs(): Flow<List<AssistantLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AssistantLogEntity)

    @Query("DELETE FROM assistant_logs")
    suspend fun clearLogs()
}

// --- AppDatabase ---

@Database(
    entities = [ContactEntity::class, NetworkAlertEntity::class, AssistantLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contactDao(): EmergencyContactDao
    abstract fun alertDao(): NetworkAlertDao
    abstract fun logDao(): AssistantLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gtai_mainframe_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
