package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class Screen(val title: String, val category: String) {
    SPLASH("Welcome", "System"),
    LOGIN("Login", "Identity"),
    REGISTER("Register", "Identity"),
    DASHBOARD("Dashboard", "Hub"),
    DISCOVERY("Discovery Scan", "Connection"),
    PAIRING("Secure Pairing", "Connection"),
    MIRRORING("Real-time Mirroring", "Interaction"),
    REMOTE_CONTROL("Remote Control", "Interaction"),
    FILE_MANAGER("File Explorer", "Data"),
    DEVICE_INFO("Device Monitor", "Data"),
    CONNECTION_HISTORY("Connection logs", "Data"),
    SETTINGS("System Settings", "Configure"),
    SECURITY_SETTINGS("Security & Encryption", "Configure"),
    ACCOUNT_MGMT("Account Portal", "Identity"),
    WEB_DASHBOARD("Web Client Server", "Hub")
}
