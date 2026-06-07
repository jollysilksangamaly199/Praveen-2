package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.ui.navigation.Screen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class SecondFaceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database)

    // Routing Active Screen state
    private val _currentScreen = MutableStateFlow(Screen.SPLASH)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Database Flows
    val allDevices: StateFlow<List<ConnectionDevice>> = repository.allDevices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val connectedDevices: StateFlow<List<ConnectionDevice>> = repository.connectedDevices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fileTransfers: StateFlow<List<FileTransfer>> = repository.allTransfers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Dynamic Connection Status States
    private val _isServerRunning = MutableStateFlow(true)
    val isServerRunning: StateFlow<Boolean> = _isServerRunning.asStateFlow()

    private val _wsUrl = MutableStateFlow("ws://192.168.1.189:8080/scrcpy")
    val wsUrl: StateFlow<String> = _wsUrl.asStateFlow()

    private val _pairCode = MutableStateFlow("582-904")
    val pairCode: StateFlow<String> = _pairCode.asStateFlow()

    // Screen Mirroring Stats
    private val _latency = MutableStateFlow(32)
    val latency: StateFlow<Int> = _latency.asStateFlow()

    private val _fps = MutableStateFlow(60)
    val fps: StateFlow<Int> = _fps.asStateFlow()

    private val _resolution = MutableStateFlow("1080p (FHD)")
    val resolution: StateFlow<String> = _resolution.asStateFlow()

    private val _codec = MutableStateFlow("H.265 / HEVC")
    val codec: StateFlow<String> = _codec.asStateFlow()

    private val _bitrate = MutableStateFlow(8.5f) // Mbps
    val bitrate: StateFlow<Float> = _bitrate.asStateFlow()

    private val _mirrorOrientation = MutableStateFlow("Portrait")
    val mirrorOrientation: StateFlow<String> = _mirrorOrientation.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _recordDuration = MutableStateFlow(0)
    val recordDuration: StateFlow<Int> = _recordDuration.asStateFlow()

    private val _isPipMode = MutableStateFlow(false)
    val isPipMode: StateFlow<Boolean> = _isPipMode.asStateFlow()

    // Performance statistics history for graph
    private val _latencyHistory = MutableStateFlow(List(12) { 25 + Random.nextInt(20) })
    val latencyHistory: StateFlow<List<Int>> = _latencyHistory.asStateFlow()

    // Host Device diagnostics
    private val _batteryTemp = MutableStateFlow(34.5f)
    val batteryTemp: StateFlow<Float> = _batteryTemp.asStateFlow()

    private val _cpuLoad = MutableStateFlow(24.0f)
    val cpuLoad: StateFlow<Float> = _cpuLoad.asStateFlow()

    private val _cpuHistory = MutableStateFlow(List(8) { 15 + Random.nextInt(25) })
    val cpuHistory: StateFlow<List<Int>> = _cpuHistory.asStateFlow()

    private val _ramUsage = MutableStateFlow(4.8f) // GB used of 8.0GB
    val ramUsage: StateFlow<Float> = _ramUsage.asStateFlow()

    private val _clipboardContent = MutableStateFlow("https://github.com/praveen/scrcpy-android-mirror")
    val clipboardContent: StateFlow<String> = _clipboardContent.asStateFlow()

    // Discovery Controls
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanProgress = MutableStateFlow(0f)
    val scanProgress: StateFlow<Float> = _scanProgress.asStateFlow()

    // Interactive Screen Mirroring Demo State
    // Simulated Android interface variables on client device
    private val _simulatedScreenApp = MutableStateFlow<String?>(null) // null = home, "GALLERY", "CONTACTS", "CPU"
    val simulatedScreenApp: StateFlow<String?> = _simulatedScreenApp.asStateFlow()

    private val _simulatedDisplayLogs = MutableStateFlow(listOf("Connection established", "Video encoder initialized"))
    val simulatedDisplayLogs: StateFlow<List<String>> = _simulatedDisplayLogs.asStateFlow()

    // Remote Control inputs
    private val _cursorPosition = MutableStateFlow(Pair(120f, 250f))
    val cursorPosition: StateFlow<Pair<Float, Float>> = _cursorPosition.asStateFlow()

    // File Explorer
    private val _currentFolder = MutableStateFlow("Internal Storage/Downloads")
    val currentFolder: StateFlow<String> = _currentFolder.asStateFlow()

    // Prepopulate DB and set up dynamic generators
    init {
        prepopulateDb()
        startPeriodicSimulations()
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    // Toggle local mirror serve engine
    fun toggleServer() {
        _isServerRunning.value = !_isServerRunning.value
        _wsUrl.value = if (_isServerRunning.value) "ws://192.168.1.189:8080/scrcpy" else "Server stopped"
    }

    fun regeneratePairCode() {
        val part1 = (100..999).random()
        val part2 = (100..999).random()
        _pairCode.value = "$part1-$part2"
    }

    // Simulators
    private fun startPeriodicSimulations() {
        viewModelScope.launch {
            while (true) {
                delay(1200)
                // Vary latency gently
                val base = if (_codec.value == "H.265 / HEVC") 30 else 45
                _latency.value = base + Random.nextInt(-8, 8)
                val currentHist = _latencyHistory.value.toMutableList()
                currentHist.removeAt(0)
                currentHist.add(_latency.value)
                _latencyHistory.value = currentHist

                // Vary CPU
                val modifier = if (_isRecording.value) 25f else 0f
                _cpuLoad.value = (20f + Random.nextFloat() * 12f) + modifier
                val currentCpuHist = _cpuHistory.value.toMutableList()
                currentCpuHist.removeAt(0)
                currentCpuHist.add(_cpuLoad.value.toInt())
                _cpuHistory.value = currentCpuHist

                // Random CPU temp fluctuation
                _batteryTemp.value = 33f + Random.nextFloat() * 4f

                // Vary RAM
                _ramUsage.value = (4.5f + Random.nextFloat() * 0.8f)

                // Recording duration timer
                if (_isRecording.value) {
                    _recordDuration.value += 1
                }
            }
        }
    }

    // Prepopulate Connection Database and Transfer History
    private fun prepopulateDb() {
        viewModelScope.launch {
            val count = repository.allDevices.first().size
            if (count == 0) {
                // Populate Profile
                repository.insertProfile(
                    UserProfile(
                        email = "jollysilksangamaly199@gmail.com",
                        username = "Praveen K",
                        isPremium = true,
                        loginToken = "sf_tok_9481230"
                    )
                )

                // Populate connection logs
                val devices = listOf(
                    ConnectionDevice(
                        deviceName = "Praveen's Tablet (K10)",
                        deviceModel = "Lenovo TB-X6C6F",
                        deviceIp = "192.168.1.102",
                        connectionType = "WIFI",
                        deviceType = "TABLET",
                        status = "CONNECTED",
                        isTrusted = true
                    ),
                    ConnectionDevice(
                        deviceName = "Office Desktop (P8)",
                        deviceModel = "Custom PC Windows 11",
                        deviceIp = "192.168.1.144",
                        connectionType = "CLOUD",
                        deviceType = "PC",
                        status = "AVAILABLE",
                        isTrusted = true
                    ),
                    ConnectionDevice(
                        deviceName = "Samsung Smart Display",
                        deviceModel = "UA55AUE70AK",
                        deviceIp = "192.168.1.75",
                        connectionType = "WIFI_DIRECT",
                        deviceType = "PC",
                        status = "DISCONNECTED"
                    ),
                    ConnectionDevice(
                        deviceName = "Praveen's Personal Laptop",
                        deviceModel = "MacBook Pro M2",
                        deviceIp = "192.168.1.15",
                        connectionType = "QR_CODE",
                        deviceType = "PC",
                        status = "AVAILABLE",
                        isTrusted = true
                    )
                )
                for (dev in devices) {
                    repository.insertDevice(dev)
                }

                // Populate file transfers logs
                val files = listOf(
                    FileTransfer(
                        fileName = "scrcpy_codec_settings.json",
                        filePath = "Internal Storage/Downloads",
                        fileSize = "24.5 KB",
                        isIncoming = false,
                        status = "COMPLETED",
                        speed = "6.5 MB/s",
                        deviceName = "Praveen's Tablet (K10)"
                    ),
                    FileTransfer(
                        fileName = "device_logs_archive.zip",
                        filePath = "Internal Storage/Logs",
                        fileSize = "412.8 MB",
                        isIncoming = true,
                        status = "COMPLETED",
                        speed = "28.3 MB/s",
                        deviceName = "Office Desktop (P8)"
                    ),
                    FileTransfer(
                        fileName = "family_photo_mirror.png",
                        filePath = "Internal Storage/Pictures",
                        fileSize = "4.2 MB",
                        isIncoming = true,
                        status = "COMPLETED",
                        speed = "12.1 MB/s",
                        deviceName = "MacBook Pro M2"
                    )
                )
                for (f in files) {
                    repository.insertTransfer(f)
                }
            }
        }
    }

    // Toggle profile Premium
    fun togglePremium() {
        viewModelScope.launch {
            val prof = userProfile.value
            if (prof != null) {
                repository.insertProfile(prof.copy(isPremium = !prof.isPremium))
            } else {
                repository.insertProfile(
                    UserProfile(
                        email = "jollysilksangamaly199@gmail.com",
                        username = "Praveen K",
                        isPremium = true,
                        loginToken = "sf_tok_9481230"
                    )
                )
            }
        }
    }

    // Handle authentication sim
    fun login(email: String, name: String) = viewModelScope.launch {
        repository.insertProfile(
            UserProfile(email = email, username = name, isPremium = false, loginToken = "sf_tok_${Random.nextInt(100000)}")
        )
        _currentScreen.value = Screen.DASHBOARD
    }

    fun logout() = viewModelScope.launch {
        repository.clearProfile()
        _currentScreen.value = Screen.LOGIN
    }

    fun updateResolution(res: String) {
        _resolution.value = res
    }

    fun updateCodec(cd: String) {
        _codec.value = cd
    }

    fun updateBitrate(br: Float) {
        _bitrate.value = br
    }

    fun toggleOrientation() {
        _mirrorOrientation.value = if (_mirrorOrientation.value == "Portrait") "Landscape" else "Portrait"
    }

    fun togglePipMode() {
        _isPipMode.value = !_isPipMode.value
    }

    fun toggleRecording() {
        if (!_isRecording.value) {
            _isRecording.value = true
            _recordDuration.value = 0
            addDisplayLog("Screen recording session started")
        } else {
            _isRecording.value = false
            addDisplayLog("Recording saved to Internal Storage/Movies/MirrorRecords")
            // Record final file to database
            viewModelScope.launch {
                repository.insertTransfer(
                    FileTransfer(
                        fileName = "SF_Rec_${System.currentTimeMillis() / 1000}.mp4",
                        filePath = "Internal Storage/Movies/MirrorRecords",
                        fileSize = "${_recordDuration.value * 2.1} MB",
                        isIncoming = false,
                        status = "COMPLETED",
                        speed = "Auto-Save",
                        deviceName = "Self Screen Recorder"
                    )
                )
            }
        }
    }

    fun captureScreenshot() {
        addDisplayLog("Screenshot saved successfully to Pictures/Screenshots")
        viewModelScope.launch {
            repository.insertTransfer(
                FileTransfer(
                    fileName = "SF_Cap_${System.currentTimeMillis() / 1000}.png",
                    filePath = "Internal Storage/Pictures/Screenshots",
                    fileSize = "1.8 MB",
                    isIncoming = false,
                    status = "COMPLETED",
                    speed = "Auto-Capture",
                    deviceName = "Self Screenshot"
                )
            )
        }
    }

    private fun addDisplayLog(msg: String) {
        val currentLogs = _simulatedDisplayLogs.value.toMutableList()
        currentLogs.add(0, msg)
        _simulatedDisplayLogs.value = currentLogs.take(15)
    }

    // Interactive Screen Emulation App Launcher
    fun launchSimulatedApp(appName: String?) {
        _simulatedScreenApp.value = appName
        addDisplayLog(if (appName != null) "Opened virtual App: $appName" else "Returned to simulated Home")
    }

    // Remote Control Trackpad Cursor Move
    fun updateSimulatedCursor(x: Float, y: Float) {
        _cursorPosition.value = Pair(x, y)
    }

    // Execute Gestural Inputs on Virtual screen
    fun simulateGesture(action: String) {
        addDisplayLog("Executed Action: $action")
        if (action.startsWith("Swipe")) {
            // Trigger home or back animations depending on gestural commands
            if (action == "Swipe Down") {
                _simulatedScreenApp.value = null
            }
        }
    }

    fun updateClipboard(content: String) {
        _clipboardContent.value = content
        addDisplayLog("Clipboard sync: '$content'")
    }

    // Discovery Controls
    fun startDiscoveryScan() {
        if (_isScanning.value) return
        _isScanning.value = true
        _scanProgress.value = 0f
        viewModelScope.launch {
            addDisplayLog("Device discovery started via Bluetooth & Multi-subnet WiFi")
            while (_scanProgress.value < 1.0f) {
                delay(300)
                _scanProgress.value += 0.1f
            }
            _isScanning.value = false
            addDisplayLog("Discovery complete. 4 compatible devices pairing ready.")
        }
    }

    // Pairing Simulation
    fun triggerConnection(device: ConnectionDevice) = viewModelScope.launch {
        val targetStatus = if (device.status == "CONNECTED") "DISCONNECTED" else "CONNECTED"
        repository.updateDeviceStatus(device.id, targetStatus)
        addDisplayLog("Connection modified: ${device.deviceName} status set to $targetStatus")
    }

    fun updateDevice(device: ConnectionDevice) = viewModelScope.launch {
        repository.updateDevice(device)
    }

    fun deleteDevice(device: ConnectionDevice) = viewModelScope.launch {
        repository.deleteDevice(device)
    }

    // Save File Log
    fun simulateFileTransfer(name: String, size: String, isIncoming: Boolean) = viewModelScope.launch {
        val path = if (isIncoming) "Internal Storage/Downloads" else "Internal Storage/Documents"
        repository.insertTransfer(
            FileTransfer(
                fileName = name,
                filePath = path,
                fileSize = size,
                isIncoming = isIncoming,
                status = "COMPLETED",
                speed = "${(12..48).random()} MB/s",
                deviceName = "Praveen's Tablet (K10)"
            )
        )
        addDisplayLog("File transfer logged: $name (${if (isIncoming) "Incoming" else "Outgoing"})")
    }

    fun clearTransferLogs() = viewModelScope.launch {
        repository.clearTransferHistory()
        addDisplayLog("File transfer logs cleared")
    }

    fun addNewCustomDevice(name: String, model: String, type: String, connType: String) = viewModelScope.launch {
        repository.insertDevice(
            ConnectionDevice(
                deviceName = name,
                deviceModel = model,
                deviceIp = "192.168.1.${Random.nextInt(10, 250)}",
                connectionType = connType,
                deviceType = type,
                status = "AVAILABLE",
                isTrusted = true
            )
        )
        addDisplayLog("Pre-Authorized Device Registered: $name")
    }
}
