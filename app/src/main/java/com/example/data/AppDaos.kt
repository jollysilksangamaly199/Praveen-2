package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ConnectionDao {
    @Query("SELECT * FROM connections ORDER BY lastActive DESC")
    fun getAllDevices(): Flow<List<ConnectionDevice>>

    @Query("SELECT * FROM connections WHERE status = 'CONNECTED'")
    fun getConnectedDevices(): Flow<List<ConnectionDevice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: ConnectionDevice)

    @Update
    suspend fun updateDevice(device: ConnectionDevice)

    @Query("UPDATE connections SET status = :status, lastActive = :timestamp WHERE id = :id")
    suspend fun updateDeviceStatus(id: Int, status: String, timestamp: Long = System.currentTimeMillis())

    @Delete
    suspend fun deleteDevice(device: ConnectionDevice)

    @Query("DELETE FROM connections")
    suspend fun clearAll()
}

@Dao
interface FileTransferDao {
    @Query("SELECT * FROM file_transfers ORDER BY timestamp DESC")
    fun getAllTransfers(): Flow<List<FileTransfer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransfer(transfer: FileTransfer)

    @Query("DELETE FROM file_transfers")
    suspend fun clearHistory()
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()
}
