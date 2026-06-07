package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val database: AppDatabase) {
    val allDevices: Flow<List<ConnectionDevice>> = database.connectionDao().getAllDevices()
    val connectedDevices: Flow<List<ConnectionDevice>> = database.connectionDao().getConnectedDevices()
    val allTransfers: Flow<List<FileTransfer>> = database.fileTransferDao().getAllTransfers()
    val userProfile: Flow<UserProfile?> = database.userProfileDao().getUserProfile()

    suspend fun insertDevice(device: ConnectionDevice) {
        database.connectionDao().insertDevice(device)
    }

    suspend fun updateDevice(device: ConnectionDevice) {
        database.connectionDao().updateDevice(device)
    }

    suspend fun updateDeviceStatus(id: Int, status: String) {
        database.connectionDao().updateDeviceStatus(id, status)
    }

    suspend fun deleteDevice(device: ConnectionDevice) {
        database.connectionDao().deleteDevice(device)
    }

    suspend fun clearAllDevices() {
        database.connectionDao().clearAll()
    }

    suspend fun insertTransfer(transfer: FileTransfer) {
        database.fileTransferDao().insertTransfer(transfer)
    }

    suspend fun clearTransferHistory() {
        database.fileTransferDao().clearHistory()
    }

    suspend fun insertProfile(profile: UserProfile) {
        database.userProfileDao().insertProfile(profile)
    }

    suspend fun clearProfile() {
        database.userProfileDao().clearProfile()
    }
}
