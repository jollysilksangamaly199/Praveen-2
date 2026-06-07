package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "connections")
data class ConnectionDevice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val deviceName: String,
    val deviceModel: String,
    val deviceIp: String,
    val connectionType: String, // "WIFI", "WIFI_DIRECT", "BLUETOOTH", "QR_CODE", "PAIRING_CODE", "CLOUD", "USB"
    val deviceType: String, // "PHONE", "TABLET", "PC", "WEB"
    val status: String, // "CONNECTED", "DISCONNECTED", "AVAILABLE"
    val lastActive: Long = System.currentTimeMillis(),
    val isTrusted: Boolean = false
)

@Entity(tableName = "file_transfers")
data class FileTransfer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val filePath: String,
    val fileSize: String,
    val isIncoming: Boolean,
    val status: String, // "COMPLETED", "FAILED", "IN_PROGRESS"
    val timestamp: Long = System.currentTimeMillis(),
    val speed: String = "0 MB/s",
    val deviceName: String
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val email: String,
    val username: String,
    val isPremium: Boolean = false,
    val loginToken: String? = null
)
