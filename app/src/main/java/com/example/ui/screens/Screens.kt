package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ConnectionDevice
import com.example.data.FileTransfer
import com.example.ui.components.GlassCard
import com.example.ui.components.GlowStatusPill
import com.example.ui.navigation.Screen
import com.example.ui.viewmodel.SecondFaceViewModel
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreenRouter(viewModel: SecondFaceViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val isLight = MaterialTheme.colorScheme.background.red > 0.5f

    // Standard Scaffold holding navigation Drawer or Side-menu layout
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    if (currentScreen == Screen.SPLASH) {
        SplashScreen { viewModel.navigateTo(Screen.LOGIN) }
        return
    }

    if (currentScreen == Screen.LOGIN) {
        LoginScreen(
            onLoginSuccess = { email, name -> viewModel.login(email, name) },
            onNavigateToRegister = { viewModel.navigateTo(Screen.REGISTER) }
        )
        return
    }

    if (currentScreen == Screen.REGISTER) {
        RegisterScreen(
            onRegisterSuccess = { email, name -> viewModel.login(email, name) },
            onNavigateToLogin = { viewModel.navigateTo(Screen.LOGIN) }
        )
        return
    }

    // Wrap authenticated screens in a ModalNavigationDrawer for seamless category navigation (all 15 views!)
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(310.dp),
                drawerContainerColor = if (isLight) MaterialTheme.colorScheme.surface else Color(0xFF0F121F)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Drawer Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Tv,
                                contentDescription = "Logo",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Second Face",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )
                            Text(
                                "Server Control Center",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    // Draw navigation groupings
                    Text(
                        "MAIN PORTALS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                    )

                    val mainScreens = listOf(
                        Screen.DASHBOARD to Icons.Default.Dashboard,
                        Screen.WEB_DASHBOARD to Icons.Default.Language,
                        Screen.ACCOUNT_MGMT to Icons.Default.AccountCircle
                    )
                    mainScreens.forEach { (scr, icon) ->
                        NavigationDrawerItem(
                            icon = { Icon(icon, contentDescription = scr.title) },
                            label = { Text(scr.title) },
                            selected = currentScreen == scr,
                            onClick = {
                                viewModel.navigateTo(scr)
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "MIRROR & STREAM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                    )

                    val streamScreens = listOf(
                        Screen.DISCOVERY to Icons.Default.NetworkWifi,
                        Screen.PAIRING to Icons.Default.QrCodeScanner,
                        Screen.MIRRORING to Icons.Default.CastConnected,
                        Screen.REMOTE_CONTROL to Icons.Default.SettingsRemote
                    )
                    streamScreens.forEach { (scr, icon) ->
                        NavigationDrawerItem(
                            icon = { Icon(icon, contentDescription = scr.title) },
                            label = { Text(scr.title) },
                            selected = currentScreen == scr,
                            onClick = {
                                viewModel.navigateTo(scr)
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "MANAGEMENT SERVICES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                    )

                    val toolScreens = listOf(
                        Screen.FILE_MANAGER to Icons.Default.FolderOpen,
                        Screen.DEVICE_INFO to Icons.Default.Dns,
                        Screen.CONNECTION_HISTORY to Icons.Default.History,
                        Screen.SETTINGS to Icons.Default.Settings,
                        Screen.SECURITY_SETTINGS to Icons.Default.Security
                    )
                    toolScreens.forEach { (scr, icon) ->
                        NavigationDrawerItem(
                            icon = { Icon(icon, contentDescription = scr.title) },
                            label = { Text(scr.title) },
                            selected = currentScreen == scr,
                            onClick = {
                                viewModel.navigateTo(scr)
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = {
                            viewModel.logout()
                            scope.launch { drawerState.close() }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.2f),
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Log Out Session")
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            currentScreen.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu Drawer")
                        }
                    },
                    actions = {
                        if (currentScreen != Screen.DASHBOARD) {
                            IconButton(onClick = { viewModel.navigateTo(Screen.DASHBOARD) }) {
                                Icon(Icons.Default.Home, contentDescription = "Back home")
                            }
                        }
                        val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
                        if (userProfile?.isPremium == true) {
                            Badge(
                                containerColor = Color(0xFFFF9E00),
                                contentColor = Color.White,
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Text("PRO", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Animated container transition between screens
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    label = "AppScreenTransitions"
                ) { target ->
                    when (target) {
                        Screen.DASHBOARD -> DashboardScreen(viewModel)
                        Screen.DISCOVERY -> DiscoveryScreen(viewModel)
                        Screen.PAIRING -> PairingScreen(viewModel)
                        Screen.MIRRORING -> MirroringScreen(viewModel)
                        Screen.REMOTE_CONTROL -> RemoteControlScreen(viewModel)
                        Screen.FILE_MANAGER -> FileManagerScreen(viewModel)
                        Screen.DEVICE_INFO -> DeviceInfoScreen(viewModel)
                        Screen.CONNECTION_HISTORY -> ConnectionHistoryScreen(viewModel)
                        Screen.SETTINGS -> SettingsScreen(viewModel)
                        Screen.SECURITY_SETTINGS -> SecuritySettingsScreen(viewModel)
                        Screen.ACCOUNT_MGMT -> AccountManagementScreen(viewModel)
                        Screen.WEB_DASHBOARD -> WebDashboardScreen(viewModel)
                        else -> DashboardScreen(viewModel)
                    }
                }
            }
        }
    }
}

// 1. SPLASH SCREEN (Premium aesthetic visual introductory screen)
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val scale = remember { Animatable(0.2f) }
    val rotate = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
        rotate.animateTo(
            targetValue = 360f,
            animationSpec = tween(1200, easing = FastOutSlowInEasing)
        )
        kotlinx.coroutines.delay(800)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF131B30), Color(0xFF030712)),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .scale(scale.value)
                    .rotate(rotate.value)
                    .size(110.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF00F0FF), Color(0xFF5B6BFF))
                        )
                    )
                    .padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(29.dp))
                        .background(Color(0xFF0C0F1A)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Dvr,
                        contentDescription = "App Icon",
                        tint = Color(0xFF00F0FF),
                        modifier = Modifier.size(54.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Praveen - second face",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.5.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ultra Low-Latency Screen Mirroring Hub",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFF8F9BB3),
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.5.sp
                )
            )
            Spacer(modifier = Modifier.height(48.dp))
            CircularProgressIndicator(
                color = Color(0xFF00F0FF),
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

// 2. LOGIN SCREEN (Translucent frosted entry template)
@Composable
fun LoginScreen(onLoginSuccess: (String, String) -> Unit, onNavigateToRegister: () -> Unit) {
    var email by remember { mutableStateOf("jollysilksangamaly199@gmail.com") }
    var password by remember { mutableStateOf("praveen123") }
    var name by remember { mutableStateOf("Praveen K") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF070B14), Color(0xFF131826))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.CastConnected,
                contentDescription = "System Connection",
                tint = Color(0xFF00F0FF),
                modifier = Modifier
                    .size(64.dp)
                    .padding(bottom = 12.dp)
            )

            Text(
                "Secure Verification",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
            )
            Text(
                "Verify pairing identity for Praveen - second face",
                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF8F9BB3)),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF00F0FF)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("username_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF00F0FF)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("email_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Access Code Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock") },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF00F0FF)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("password_input")
                )
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { if (email.isNotEmpty()) onLoginSuccess(email, name) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF5B6BFF)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_button")
                ) {
                    Text("Authenticate & Connect", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onNavigateToRegister) {
                Text("Create new second face control profile", color = Color(0xFF00F0FF))
            }
        }
    }
}

// 3. REGISTRATION SCREEN (Simple fast profile signup)
@Composable
fun RegisterScreen(onRegisterSuccess: (String, String) -> Unit, onNavigateToLogin: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF070B14), Color(0xFF131826))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Create Profile",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
            )
            Text(
                "Join second face mirroring mesh networks",
                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF8F9BB3)),
                modifier = Modifier.padding(bottom = 20.dp)
            )

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Device Owner Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Secure Access Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (email.isNotEmpty() && username.isNotEmpty()) {
                            onRegisterSuccess(email, username)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5B6BFF))
                ) {
                    Text("Register & Initialize Hub", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onNavigateToLogin) {
                Text("Already registered? Login", color = Color(0xFF00F0FF))
            }
        }
    }
}

// 4. MAIN DASHBOARD SCREEN (Central system hub panel)
@Composable
fun DashboardScreen(viewModel: SecondFaceViewModel) {
    val allDevices by viewModel.allDevices.collectAsStateWithLifecycle()
    val isServerRunning by viewModel.isServerRunning.collectAsStateWithLifecycle()
    val wsUrl by viewModel.wsUrl.collectAsStateWithLifecycle()
    val activeDevices = allDevices.filter { it.status == "CONNECTED" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Broad Host server widget (Low Latency projection monitor)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Local Mirror Stream Server",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            wsUrl,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = if (isServerRunning) Color(0xFF00F0FF) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        )
                    }
                    IconButton(
                        onClick = { viewModel.toggleServer() },
                        modifier = Modifier
                            .background(
                                if (isServerRunning) Color(0xFF2979FF).copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.error.copy(alpha = 0.2f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            if (isServerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Toggle Server",
                            tint = if (isServerRunning) Color(0xFF00F0FF) else MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlowStatusPill(label = "H.265 Service Monitor", isActive = isServerRunning)
                    GlowStatusPill(
                        label = "Peer Cast",
                        isActive = activeDevices.isNotEmpty(),
                        activeColor = Color(0xFF00E676),
                        inactiveColor = Color(0xFFFF9E00)
                    )
                }
            }
        }

        // Active Devices lists
        item {
            Text(
                "Connected Devices (${activeDevices.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        if (activeDevices.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Dvr,
                            contentDescription = "No Devices",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No external receivers mirroring.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.navigateTo(Screen.DISCOVERY) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5B6BFF))
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Scan")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Scan Nearby Receivers", color = Color.White)
                        }
                    }
                }
            }
        } else {
            items(activeDevices) { device ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(Color(0xFF00F0FF), Color(0xFF2979FF)))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    when (device.deviceType) {
                                        "PHONE" -> Icons.Default.PhoneAndroid
                                        "TABLET" -> Icons.Default.TabletAndroid
                                        "PC" -> Icons.Default.Computer
                                        else -> Icons.Default.Language
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(device.deviceName, fontWeight = FontWeight.Bold)
                                Text(
                                    "${device.connectionType} • ${device.deviceIp}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.navigateTo(Screen.MIRRORING) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), contentColor = MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("View", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Functional Quick actions
        item {
            Text(
                "Quick Actions & Services",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        item {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .height(290.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                userScrollEnabled = false
            ) {
                val actions = listOf(
                    Triple(Screen.MIRRORING, "Screen Mirroring", Icons.Default.CastConnected),
                    Triple(Screen.REMOTE_CONTROL, "Remote Control", Icons.Default.SettingsRemote),
                    Triple(Screen.FILE_MANAGER, "File Transfer", Icons.Default.FolderZip),
                    Triple(Screen.DEVICE_INFO, "Device Monitor", Icons.Default.Dns),
                    Triple(Screen.DISCOVERY, "Search Devices", Icons.Default.DeviceHub),
                    Triple(Screen.WEB_DASHBOARD, "Web Dashboard", Icons.Default.Web)
                )
                items(actions) { (scr, title, icon) ->
                    Card(
                        onClick = { viewModel.navigateTo(scr) },
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        ) {
                            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                title,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Host overview details summary
        item {
            Text(
                "Overall System Quality Status",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        item {
            val latency by viewModel.latency.collectAsStateWithLifecycle()
            val cpuLoad by viewModel.cpuLoad.collectAsStateWithLifecycle()
            val fps by viewModel.fps.collectAsStateWithLifecycle()

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Latency", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Text(
                            "${latency}ms",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (latency < 40) Color(0xFF39FF14) else Color(0xFFFF9E00)
                            )
                        )
                        Text("Target: <100ms", fontSize = 10.sp)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Live Rate", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Text(
                            "$fps Hz",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00F0FF)
                            )
                        )
                        Text("Adaptive HFR", fontSize = 10.sp)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Local CPU", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                        Text(
                            "${cpuLoad.toInt()}%",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (cpuLoad < 40) Color(0xFF39FF14) else Color(0xFFFF9E00)
                            )
                        )
                        Text("Thermal Guard", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// 5. DEVICE DISCOVERY SCREEN (Interactive bluetooth/wifi sweeps radar)
@Composable
fun DiscoveryScreen(viewModel: SecondFaceViewModel) {
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val rawProgress by viewModel.scanProgress.collectAsStateWithLifecycle()
    val allDevices by viewModel.allDevices.collectAsStateWithLifecycle()

    val infiniteTransition = rememberInfiniteTransition(label = "RadarWave")
    val radarCircleSize by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RadarCircle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sweep radar graphics canvas
        Box(
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = Integer.min(size.width.toInt(), size.height.toInt()) / 2.2f

                // Draw solid background grids
                drawCircle(color = Color(0x1A00F0FF), radius = maxRadius, style = Stroke(1.5f))
                drawCircle(color = Color(0x1A00F0FF), radius = maxRadius * 0.6f, style = Stroke(1f))
                drawCircle(color = Color(0x1A00F0FF), radius = maxRadius * 0.3f, style = Stroke(1f))

                // Pulsing dynamic aura
                if (isScanning) {
                    drawCircle(
                        color = Color(0xFF00F0FF).copy(alpha = 0.35f * (1f - radarCircleSize)),
                        radius = maxRadius * radarCircleSize,
                        style = Stroke(3.dp.toPx())
                    )
                }

                // Center node
                drawCircle(color = Color(0xFF5B6BFF), radius = 10.dp.toPx())
                drawCircle(color = Color.White, radius = 4.dp.toPx())
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isScanning) {
                    Text("Sweeping Mesh Bands...", fontWeight = FontWeight.Bold, color = Color(0xFF00F0FF))
                    Text("${(rawProgress * 100).toInt()}% Done", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                } else {
                    IconButton(
                        onClick = { viewModel.startDiscoveryScan() },
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color(0xFF5B6BFF), CircleShape)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Start Scan", tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Trigger Discovery Scan", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        LinearProgressIndicator(
            progress = { if (isScanning) rawProgress else 0.0f },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp)),
            color = Color(0xFF00F0FF)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Mirrors & Clients Found",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Button(
                onClick = { viewModel.navigateTo(Screen.PAIRING) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), contentColor = MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Code", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Enter Pairing Code", style = MaterialTheme.typography.bodySmall)
            }
        }

        allDevices.forEach { device ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (device.deviceType) {
                                "PHONE" -> Icons.Default.PhoneAndroid
                                "TABLET" -> Icons.Default.TabletAndroid
                                "PC" -> Icons.Default.Computer
                                else -> Icons.Default.Language
                            },
                            contentDescription = null,
                            tint = if (device.status == "CONNECTED") Color(0xFF39FF14) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(device.deviceName, fontWeight = FontWeight.Bold)
                                if (device.isTrusted) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Default.Verified, contentDescription = "Trusted", tint = Color(0xFF00F0FF), modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(
                                "${device.connectionType} • ${device.deviceModel}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.triggerConnection(device) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (device.status == "CONNECTED") MaterialTheme.colorScheme.error.copy(alpha = 0.2f) else Color(0xFF5B6BFF),
                            contentColor = if (device.status == "CONNECTED") MaterialTheme.colorScheme.error else Color.White
                        )
                    ) {
                        Text(if (device.status == "CONNECTED") "Disconnect" else "Pair")
                    }
                }
            }
        }

        // Add manual custom preauthorized device helper
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Auth Pre-Registered Device Handshake", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(8.dp))
            var devName by remember { mutableStateOf("") }
            var devModel by remember { mutableStateOf("") }

            OutlinedTextField(
                value = devName,
                onValueChange = { devName = it },
                label = { Text("Display Label (e.g. My SmartTV)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00F0FF))
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = devModel,
                onValueChange = { devModel = it },
                label = { Text("Hardware Model Code (e.g. LG-Z1)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00F0FF))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (devName.isNotEmpty() && devModel.isNotEmpty()) {
                        viewModel.addNewCustomDevice(devName, devModel, "PC", "WIFI")
                        devName = ""
                        devModel = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Pre-Authorize & Register")
            }
        }
    }
}

// 6. DEVICE PAIRING SCREEN (Pin generating and QR codes)
@Composable
fun PairingScreen(viewModel: SecondFaceViewModel) {
    val pairCode by viewModel.pairCode.collectAsStateWithLifecycle()
    var pinField by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Scan QR pairing code", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text("Point your receiver phone camera towards this image", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f), textAlign = TextAlign.Center)

                Spacer(modifier = Modifier.height(16.dp))

                // High fidelity QR canvas drawing!
                Canvas(
                    modifier = Modifier
                        .size(180.dp)
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    val sizePixel = size.width
                    val strokeW = 4.dp.toPx()

                    // Drawing corner anchors of standard QR code
                    fun drawAnchor(x: Float, y: Float, boxSize: Float) {
                        drawRect(
                            color = Color(0xFF0A0D14),
                            topLeft = Offset(x, y),
                            size = androidx.compose.ui.geometry.Size(boxSize, boxSize),
                            style = Stroke(strokeW)
                        )
                        drawRect(
                            color = Color(0xFF0A0D14),
                            topLeft = Offset(x + strokeW * 2, y + strokeW * 2),
                            size = androidx.compose.ui.geometry.Size(boxSize - strokeW * 4, boxSize - strokeW * 4)
                        )
                    }

                    val anchorSize = 40.dp.toPx()
                    drawAnchor(0f, 0f, anchorSize)
                    drawAnchor(sizePixel - anchorSize, 0f, anchorSize)
                    drawAnchor(0f, sizePixel - anchorSize, anchorSize)

                    // Draw abstract matrix bits
                    val bits = 12
                    val step = sizePixel / bits
                    for (i in 0 until bits) {
                        for (j in 0 until bits) {
                            // Avoid anchors zones
                            if ((i < 4 && j < 4) || (i > 7 && j < 4) || (i < 4 && j > 7)) continue
                            if ((i * j + (i + j) % 2) % 3 == 0) {
                                drawRect(
                                    color = Color(0xFF003366),
                                    topLeft = Offset(i * step + 2, j * step + 2),
                                    size = androidx.compose.ui.geometry.Size(step - 4, step - 4)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = "Secured Token", tint = Color(0xFF39FF14), modifier = Modifier.size(16.dp))
                    Text("Secure E2E Encryption Active", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF39FF14)))
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Connection Pairing Passkey", fontWeight = FontWeight.Bold)
                Text(
                    pairCode,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF00F0FF),
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    ),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                TextButton(onClick = { viewModel.regeneratePairCode() }) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Generate New Code", color = Color(0xFF5B6BFF))
                }
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Enter Peer device code", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = pinField,
                onValueChange = { pinField = it },
                placeholder = { Text("000-000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00F0FF))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (pinField.isNotEmpty()) {
                        viewModel.addNewCustomDevice("Paired Terminal Receiver", "Sim Term-1", "PHONE", "QR_CODE")
                        pinField = ""
                        viewModel.navigateTo(Screen.DASHBOARD)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5B6BFF))
            ) {
                Text("Confirm Handshake")
            }
        }
    }
}

// 7. SCREEN MIRRORING INTERFACE (FHD/2K live canvas replica and controller)
@Composable
fun MirroringScreen(viewModel: SecondFaceViewModel) {
    val latency by viewModel.latency.collectAsStateWithLifecycle()
    val rawResolution by viewModel.resolution.collectAsStateWithLifecycle()
    val codec by viewModel.codec.collectAsStateWithLifecycle()
    val bitrate by viewModel.bitrate.collectAsStateWithLifecycle()
    val mirrorOrientation by viewModel.mirrorOrientation.collectAsStateWithLifecycle()
    val isRecording by viewModel.isRecording.collectAsStateWithLifecycle()
    val recordDuration by viewModel.recordDuration.collectAsStateWithLifecycle()
    val isPipMode by viewModel.isPipMode.collectAsStateWithLifecycle()
    val latencyHistory by viewModel.latencyHistory.collectAsStateWithLifecycle()
    val simulatedScreenApp by viewModel.simulatedScreenApp.collectAsStateWithLifecycle()
    val cursorPosition by viewModel.cursorPosition.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Controls Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Mirror Frame Projection",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text("Low delay: ${latency}ms • Adaptive bitrate", fontSize = 12.sp, color = Color(0xFF39FF14))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { viewModel.toggleOrientation() },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface, CircleShape)
                ) {
                    Icon(Icons.Default.ScreenRotation, contentDescription = "Orientation", tint = Color(0xFF00F0FF))
                }
                IconButton(
                    onClick = { viewModel.togglePipMode() },
                    modifier = Modifier.background(
                        if (isPipMode) Color(0xFF00F0FF).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                        CircleShape
                    )
                ) {
                    Icon(
                        if (isPipMode) Icons.Default.PictureInPictureAlt else Icons.Default.PictureInPicture,
                        contentDescription = "PiP Mod",
                        tint = if (isPipMode) Color(0xFF00F0FF) else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Live Simulated Phone Stream Canvas (The Replica device)
        // Adjust width & height fluidly depending on orientation
        val aspectWidth = if (mirrorOrientation == "Portrait") 240.dp else 420.dp
        val aspectHeight = if (mirrorOrientation == "Portrait") 400.dp else 240.dp

        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(aspectWidth)
                .height(aspectHeight)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, Color(0xFF5B6BFF), RoundedCornerShape(24.dp))
                .background(Color(0xFF05070D)),
            contentAlignment = Alignment.Center
        ) {
            // Simulated virtual Android phone interface
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Top phone status bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("12:30 PM", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f), fontFamily = FontFamily.Monospace)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Wifi, "Wifi", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(10.dp))
                        Icon(Icons.Default.BatteryChargingFull, "Battery", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(10.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Router virtual phone applications panel
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0F121F))
                ) {
                    if (simulatedScreenApp == null) {
                        // Virtual phone screen UI
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Virtual Face Screen", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00F0FF))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                // Launch apps sims
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { viewModel.launchSimulatedApp("GALLERY") }) {
                                    Icon(Icons.Default.PhotoLibrary, "GalleryApp", tint = Color(0xFFFF4D88), modifier = Modifier.size(32.dp))
                                    Text("Photos", fontSize = 8.sp, color = Color.White)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { viewModel.launchSimulatedApp("CONTACTS") }) {
                                    Icon(Icons.Default.ContactPhone, "ContactApp", tint = Color(0xFF00FFCC), modifier = Modifier.size(32.dp))
                                    Text("Contacts", fontSize = 8.sp, color = Color.White)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { viewModel.launchSimulatedApp("CPU") }) {
                                    Icon(Icons.Default.DeveloperMode, "DevApp", tint = Color(0xFFFFCC00), modifier = Modifier.size(32.dp))
                                    Text("Monitor", fontSize = 8.sp, color = Color.White)
                                }
                            }

                            Text("Interact via Remote Touch Control pad", fontSize = 9.sp, color = Color.White.copy(alpha = 0.4f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(simulatedScreenApp!!, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF00F0FF), fontWeight = FontWeight.Bold))
                                IconButton(onClick = { viewModel.launchSimulatedApp(null) }, modifier = Modifier.size(14.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Close app", tint = Color.White, modifier = Modifier.size(10.dp))
                                }
                            }

                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))

                            when (simulatedScreenApp) {
                                "GALLERY" -> {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(3),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        items(6) { index ->
                                            Box(
                                                modifier = Modifier
                                                    .aspectRatio(1f)
                                                    .background(
                                                        Brush.linearGradient(
                                                            listOf(
                                                                Color(0xFF2979FF).copy(alpha = 0.4f),
                                                                Color(0xFF00F0FF).copy(alpha = 0.2f)
                                                            )
                                                        ),
                                                        RoundedCornerShape(4.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Image, null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(12.dp))
                                            }
                                        }
                                    }
                                }
                                "CONTACTS" -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf("Praveen K", "Jolly Sangamaly", "Aistudio Cloud Relay", "Anydesk Agent").forEach { name ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                                                    .padding(4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Person, null, tint = Color(0xFF00FFCC), modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(name, fontSize = 9.sp, color = Color.White)
                                            }
                                        }
                                    }
                                }
                                "CPU" -> {
                                    Column {
                                        val curCpu by viewModel.cpuLoad.collectAsStateWithLifecycle()
                                        Text("Codec Engine: $codec", fontSize = 9.sp, color = Color.White)
                                        Text("Host Processor: ${curCpu.toInt()}%", fontSize = 9.sp, color = Color.White)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { curCpu / 100f },
                                            color = Color(0xFFFFCC00),
                                            modifier = Modifier.fillMaxWidth().height(4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Simulated cursor pointer dot on the client display
                    Box(
                        modifier = Modifier
                            .offset(
                                x = cursorPosition.first.dp.coerceIn(0.dp, aspectWidth - 24.dp),
                                y = cursorPosition.second.dp.coerceIn(0.dp, aspectHeight - 24.dp)
                            )
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF39FF14).copy(alpha = 0.7f))
                            .border(1.dp, Color.White, CircleShape)
                    )
                }

                // Down phone navigation icons
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                    Icon(Icons.Default.CropSquare, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                    Icon(Icons.Default.Circle, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
                }
            }
        }

        // Action Toggles below stream view (Screen Record, Screenshot, PiP, latency graphs)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Button(
                onClick = { viewModel.toggleRecording() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRecording) Color.Red else MaterialTheme.colorScheme.surface,
                    contentColor = if (isRecording) Color.White else MaterialTheme.colorScheme.onSurface
                )
            ) {
                Icon(Icons.Default.FiberManualRecord, contentDescription = "Rec")
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isRecording) "Stop (${recordDuration}s)" else "Record Screen")
            }

            Button(
                onClick = { viewModel.captureScreenshot() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface),
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Cap")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Screenshot")
            }
        }

        // Live Real-Time Latency Graph Drawn on Canvas (below 100ms indicator)
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Live latency jitter feed (<45ms avg)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Badge(containerColor = Color(0xFF39FF14).copy(alpha = 0.15f), contentColor = Color(0xFF39FF14)) {
                    Text("Ultra-Low-Latency Mode Active", fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                val pathPoints = latencyHistory
                val stepX = size.width / (pathPoints.size - 1)
                val scaleY = size.height / 100f // max 100ms range

                for (i in 0 until pathPoints.size - 1) {
                    val x1 = i * stepX
                    val y1 = size.height - (pathPoints[i] * scaleY).coerceIn(0f, size.height)
                    val x2 = (i + 1) * stepX
                    val y2 = size.height - (pathPoints[i + 1] * scaleY).coerceIn(0f, size.height)

                    drawLine(
                        color = Color(0xFF00F0FF),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Glow dynamic dot
                    if (i == pathPoints.size - 2) {
                        drawCircle(
                            color = Color(0xFF39FF14),
                            radius = 4.dp.toPx(),
                            center = Offset(x2, y2)
                        )
                    }
                }
            }
        }

        // Live Stream Resolution Settings
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Adaptive Bitrate & Stream Resolution", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(8.dp))

            val resolutions = listOf("720p (HD)", "1080p (FHD)", "2K Quad HD")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                resolutions.forEach { res ->
                    val isSelected = res == rawResolution
                    Button(
                        onClick = { viewModel.updateResolution(res) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) Color(0xFF5B6BFF) else MaterialTheme.colorScheme.surface,
                            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(2.dp)
                    ) {
                        Text(res, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Current Bitrate: ${bitrate} Mbps", style = MaterialTheme.typography.bodySmall)
            Slider(
                value = bitrate,
                onValueChange = { viewModel.updateBitrate(it) },
                valueRange = 1.0f..25.0f,
                steps = 24,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF00F0FF),
                    activeTrackColor = Color(0xFF00F0FF)
                )
            )
        }
    }
}

// 8. REMOTE CONTROL INTERFACE (Touch Simulation gesture overlay tracker)
@Composable
fun RemoteControlScreen(viewModel: SecondFaceViewModel) {
    val cursorPosition by viewModel.cursorPosition.collectAsStateWithLifecycle()
    val simulatedDisplayLogs by viewModel.simulatedDisplayLogs.collectAsStateWithLifecycle()
    var keyboardTypedVal by remember { mutableStateOf("") }
    val localClipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Precision Gestural Trackpad",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Text("Slide fingers inside this glass canvas to execute touch commands on the receptor device.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

        // Large Trackpad Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.5.dp, Color(0xFF00F0FF).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF131826), Color(0xFF080C14))
                    )
                )
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val nextX = (cursorPosition.first + dragAmount.x).coerceIn(10f, 300f)
                            val nextY = (cursorPosition.second + dragAmount.y).coerceIn(10f, 380f)
                            viewModel.updateSimulatedCursor(nextX, nextY)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Draw interactive pointer coordinate guidelines
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = cursorPosition.first.dp.toPx()
                val cy = cursorPosition.second.dp.toPx()

                // Drawing lines intersecting the pointer
                drawLine(
                    color = Color(0x3300F0FF),
                    start = Offset(0f, cy),
                    end = Offset(size.width, cy),
                    strokeWidth = 1f
                )
                drawLine(
                    color = Color(0x3300F0FF),
                    start = Offset(cx, 0f),
                    end = Offset(cx, size.height),
                    strokeWidth = 1f
                )

                // Cursor point glow circle
                drawCircle(color = Color(0xFF00F0FF), radius = 6.dp.toPx(), center = Offset(cx, cy))
                drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(cx, cy))
            }

            Text(
                "DRAG HERE TO CONTROL\nCursor: (${cursorPosition.first.toInt()}, ${cursorPosition.second.toInt()})",
                color = Color.White.copy(alpha = 0.3f),
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }

        // Simulation Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { viewModel.simulateGesture("Swipe Down (Recents)") }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Menu, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Recents", fontSize = 10.sp)
            }
            Button(onClick = { viewModel.simulateGesture("Press Home Key") }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Home, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Home", fontSize = 10.sp)
            }
            Button(onClick = { viewModel.simulateGesture("Go Back Swipe") }, modifier = Modifier.weight(1f)) {
                Icon(Icons.AutoMirrored.Default.ArrowBack, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Back", fontSize = 10.sp)
            }
        }

        // Virtual Keyboard Inputs
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Virtual Keyboard Feed", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = keyboardTypedVal,
                    onValueChange = { keyboardTypedVal = it },
                    placeholder = { Text("Type word string to stream...") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00F0FF))
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (keyboardTypedVal.isNotEmpty()) {
                            viewModel.simulateGesture("Input KeyString: '$keyboardTypedVal'")
                            keyboardTypedVal = ""
                        }
                    },
                    modifier = Modifier.background(Color(0xFF5B6BFF), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.AutoMirrored.Default.Send, contentDescription = "Send text", tint = Color.White)
                }
            }
        }

        // Shared Clipboard syncer
        val walletClipboard by viewModel.clipboardContent.collectAsStateWithLifecycle()
        var tempClipState by remember { mutableStateOf(walletClipboard) }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("E2E Shared Clipboard Sync", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = tempClipState,
                onValueChange = { tempClipState = it },
                label = { Text("Devices clipboard buffer") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF00F0FF))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.updateClipboard(tempClipState)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Push Clipboard")
                }
                Button(
                    onClick = {
                        localClipboard.setText(AnnotatedString(walletClipboard))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Copy from client")
                }
            }
        }

        // Real-Time Control terminal logs
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("WebSocket Command Logger", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(Color.Black, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(simulatedDisplayLogs) { log ->
                        Text(
                            text = "> $log",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF39FF14)
                            )
                        )
                    }
                }
            }
        }
    }
}

// 9. FILE MANAGER (Wireless local file transfer browse lists)
@Composable
fun FileManagerScreen(viewModel: SecondFaceViewModel) {
    val fileTransfers by viewModel.fileTransfers.collectAsStateWithLifecycle()
    val activeFolder by viewModel.currentFolder.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Wireless File Explorer",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text("Directory: $activeFolder", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF00F0FF)))
            }

            IconButton(onClick = { viewModel.clearTransferLogs() }) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear history", tint = MaterialTheme.colorScheme.error)
            }
        }

        // Simulated Local Storage Folders
        Text("Standard Directories", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val folders = listOf("Downloads", "Documents", "Pictures", "Movies", "Music", "System logs")
            folders.forEach { f ->
                Card(
                    onClick = { viewModel.updateClipboard("Browse folder: $f") },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Folder, null, tint = Color(0xFFFFCC00), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(f, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }

        // High fidelity Drag & Drop Simulation card (Drag a file template to trigger upload!)
        var dragOffset by remember { mutableStateOf(Offset.Zero) }
        var isDroppedSuccessfully by remember { mutableStateOf(false) }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.Center)) {
                    Icon(Icons.Default.MoveToInbox, contentDescription = null, tint = Color(0xFF00F0FF), modifier = Modifier.size(32.dp))
                    Text("Simulation: Drag and Drop file box below", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }

                // Draggable icon card
                Box(
                    modifier = Modifier
                        .offset(x = dragOffset.x.dp, y = dragOffset.y.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF5B6BFF))
                        .clickable {
                            viewModel.simulateFileTransfer("project_scrcpy_source.zip", "14.2 MB", isIncoming = false)
                        }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    if (dragOffset.x > 80f || dragOffset.y > 50f) {
                                        isDroppedSuccessfully = true
                                        viewModel.simulateFileTransfer("drag_dropped_packet.bin", "748 KB", isIncoming = true)
                                    }
                                    dragOffset = Offset.Zero
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffset = Offset(dragOffset.x + dragAmount.x / 4, dragOffset.y + dragAmount.y / 4)
                                }
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.UploadFile, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Drag or Tap", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Transfer history lists retrieved from SQLite Room DB
        Text("Active Transfer Registry Logs", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

        if (fileTransfers.isEmpty()) {
            Text("No recent transfers logged.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }

        fileTransfers.forEach { transfer ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (transfer.isIncoming) Color(0xFF39FF14).copy(alpha = 0.15f)
                                    else Color(0xFF00F0FF).copy(alpha = 0.15f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (transfer.isIncoming) Icons.Default.Download else Icons.Default.Upload,
                                contentDescription = null,
                                tint = if (transfer.isIncoming) Color(0xFF39FF14) else Color(0xFF00F0FF),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(transfer.fileName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "To: ${transfer.deviceName} • ${transfer.fileSize}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)),
                                fontSize = 10.sp
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(transfer.status, fontSize = 10.sp, color = Color(0xFF39FF14), fontWeight = FontWeight.Bold)
                        Text(transfer.speed, fontSize = 9.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

// 10. DEVICE MONITOR / DIAGNOSTICS SCREEN (Dynamic CPU, Memory, battery health bars)
@Composable
fun DeviceInfoScreen(viewModel: SecondFaceViewModel) {
    val batteryTemp by viewModel.batteryTemp.collectAsStateWithLifecycle()
    val cpuLoad by viewModel.cpuLoad.collectAsStateWithLifecycle()
    val ramUsage by viewModel.ramUsage.collectAsStateWithLifecycle()
    val clipboardText by viewModel.clipboardContent.collectAsStateWithLifecycle()
    var searchAppKey by remember { mutableStateOf("") }

    val mockApps = remember {
        mutableStateListOf(
            Pair("Praveen - second face", "com.aistudio.secondface"),
            Pair("Google Chrome", "com.android.chrome"),
            Pair("Termux Router Backend", "com.termux"),
            Pair("WebSocket Node Service", "com.node.wss"),
            Pair("Room Dev Client", "com.sqlite.client")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Broad gauge displays
        Text("Dynamic Hardware Monitors", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Gauge 1: Cpu Load Chart
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("CPU Thermals", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = Color.Gray.copy(alpha = 0.2f),
                                startAngle = -220f,
                                sweepAngle = 260f,
                                useCenter = false,
                                style = Stroke(6f, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = Color(0xFFFF9E00),
                                startAngle = -220f,
                                sweepAngle = 260f * (cpuLoad / 100f),
                                useCenter = false,
                                style = Stroke(8f, cap = StrokeCap.Round)
                            )
                        }
                        Text("${cpuLoad.toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${batteryTemp.toInt()}°C Standard", fontSize = 10.sp)
                }
            }

            // Gauge 2: RAM load indicators
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Memory allocation", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = Color.Gray.copy(alpha = 0.2f),
                                startAngle = -220f,
                                sweepAngle = 260f,
                                useCenter = false,
                                style = Stroke(6f, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = Color(0xFF00F0FF),
                                startAngle = -220f,
                                sweepAngle = 260f * (ramUsage / 8.0f),
                                useCenter = false,
                                style = Stroke(8f, cap = StrokeCap.Round)
                            )
                        }
                        Text(String.format("%.1fG", ramUsage), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Of 8.0 GB RAM", fontSize = 10.sp)
                }
            }
        }

        // Installed Software Apps Manager
        Text("Installed System Package Audit", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

        OutlinedTextField(
            value = searchAppKey,
            onValueChange = { searchAppKey = it },
            placeholder = { Text("Search installed apps packages...") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = { Icon(Icons.Default.Search, null) }
        )

        mockApps.filter { it.first.contains(searchAppKey, ignoreCase = true) }.forEach { (name, pack) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(pack, fontSize = 10.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                    }

                    TextButton(
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        onClick = { mockApps.remove(Pair(name, pack)) }
                    ) {
                        Text("FORCE STOP")
                    }
                }
            }
        }
    }
}

// 11. CONNECTION LOGS SCREEN (Persistence viewer logged in db)
@Composable
fun ConnectionHistoryScreen(viewModel: SecondFaceViewModel) {
    val allDevices by viewModel.allDevices.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Authorize Session Logs",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text("All historical terminals connecting to this second face center", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            }

            IconButton(onClick = { viewModel.regeneratePairCode() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Regen", tint = Color(0xFF00F0FF))
            }
        }

        allDevices.forEach { dev ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                when (dev.deviceType) {
                                    "PHONE" -> Icons.Default.PhoneAndroid
                                    "TABLET" -> Icons.Default.TabletAndroid
                                    "PC" -> Icons.Default.Computer
                                    else -> Icons.Default.Language
                                },
                                contentDescription = null,
                                tint = Color(0xFF5B6BFF)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(dev.deviceName, fontWeight = FontWeight.Bold)
                        }

                        IconButton(onClick = {
                            viewModel.deleteDevice(dev)
                        }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete device", tint = MaterialTheme.colorScheme.error)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Model: ${dev.deviceModel} • Last Active: Just now", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Badge(
                            containerColor = if (dev.status == "CONNECTED") Color(0xFF39FF14).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (dev.status == "CONNECTED") Color(0xFF39FF14) else MaterialTheme.colorScheme.onSurfaceVariant
                        ) {
                            Text(dev.status, modifier = Modifier.padding(4.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Trust Device", fontSize = 11.sp)
                            Checkbox(
                                checked = dev.isTrusted,
                                onCheckedChange = {
                                    viewModel.updateDevice(dev.copy(isTrusted = it))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// 12. SETTINGS SCREEN (H.264/H.265 engine and configuration parameters)
@Composable
fun SettingsScreen(viewModel: SecondFaceViewModel) {
    val codec by viewModel.codec.collectAsStateWithLifecycle()
    val rawResolution by viewModel.resolution.collectAsStateWithLifecycle()
    var portValue by remember { mutableStateOf("8080") }
    var scaleQuality by remember { mutableFloatStateOf(0.85f) }
    var autoDiscovery by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Broad Stream Hardware Encoder", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

        // Toggle H.264 / H.265 Codecs
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Hardware Decoding Codec Selection", fontWeight = FontWeight.Bold)
            Text("H.265 consumes up to 40% less bandwidth than H.264 but requires hardware accelerated chipsets.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

            Spacer(modifier = Modifier.height(12.dp))

            val codecList = listOf("H.265 / HEVC", "H.264 / AVC", "VP9 / WebM")
            codecList.forEach { cd ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.updateCodec(cd) }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(cd, style = MaterialTheme.typography.bodyMedium)
                    RadioButton(selected = cd == codec, onClick = { viewModel.updateCodec(cd) })
                }
            }
        }

        // Port binding configurator
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Network socket server port", fontWeight = FontWeight.Bold)
            Text("Set bindings listener TCP port. Default is 8080.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = portValue,
                onValueChange = { portValue = it },
                label = { Text("Local WebSocket Port") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Adaptive scaling quality parameters
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Frame Resolution Compression Scale", fontWeight = FontWeight.Bold)
            Text("Current: ${(scaleQuality * 100).toInt()}% Scale factor", fontSize = 11.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Slider(
                value = scaleQuality,
                onValueChange = { scaleQuality = it },
                valueRange = 0.25f..1.0f,
                colors = SliderDefaults.colors(thumbColor = Color(0xFF00F0FF))
            )
        }

        // Auto broadcast toggles
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SSDP Local Broadcast Beacon", fontWeight = FontWeight.Bold)
                    Text("Announce presence to network nodes via standard MDNS multicast protocols", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
                Switch(checked = autoDiscovery, onCheckedChange = { autoDiscovery = it })
            }
        }
    }
}

// 13. SECURITY SETTINGS SCREEN (Session passwords and face lock flags)
@Composable
fun SecuritySettingsScreen(viewModel: SecondFaceViewModel) {
    var deviceLockPin by remember { mutableStateOf("4821") }
    var requireAuthForMirror by remember { mutableStateOf(true) }
    var fingerprintUnlockSim by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Encryption & Handshake Security", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

        // Secure PIN Authorization
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Receptor Security PIN", fontWeight = FontWeight.Bold)
            Text("Required on PC when requesting remote viewing capability.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = deviceLockPin,
                onValueChange = { deviceLockPin = it },
                label = { Text("Access Authorization PIN") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Checklist of auth triggers
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mandate Peer Handshake Confirmation", fontWeight = FontWeight.Bold)
                        Text("Notify phone status bar prompts for any connection attempts.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    }
                    Switch(checked = requireAuthForMirror, onCheckedChange = { requireAuthForMirror = it })
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bio-Metric Authentication Key", fontWeight = FontWeight.Bold)
                        Text("Unlock Second Face manager via device Fingerprint/Face sensors.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                    }
                    Switch(checked = fingerprintUnlockSim, onCheckedChange = { fingerprintUnlockSim = it })
                }
            }
        }

        // Device logs summary stats
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Active TLS Certificates", fontWeight = FontWeight.Bold)
            Text("Generated automatic RSA-2048 local signature files ensuring noncomatose streams.", fontSize = 11.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("MD5 Fingerprint:", fontSize = 10.sp, color = Color(0xFF00F0FF), fontFamily = FontFamily.Monospace)
                Text("CD:7A:B4:98:C3:FF:11:10", fontSize = 10.sp, color = Color(0xFF00F0FF), fontFamily = FontFamily.Monospace)
            }
        }
    }
}

// 14. ACCOUNT MANAGEMENT SCREEN (Pro premium licenses upgrade portal)
@Composable
fun AccountManagementScreen(viewModel: SecondFaceViewModel) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Account Portal Profile", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

        if (profile == null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No local identity profiles initialized.")
                    Button(onClick = { viewModel.navigateTo(Screen.LOGIN) }) {
                        Text("Goto Identity Authenticate")
                    }
                }
            }
        } else {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF5B6BFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            profile!!.username.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(profile!!.username, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(profile!!.email, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)))
                    }
                }
            }

            // Pro premium features upgrade card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (profile!!.isPremium) Color(0x33FF9E00) else MaterialTheme.colorScheme.surfaceVariant
                ),
                border = if (profile!!.isPremium) BorderStroke(1.5.dp, Color(0xFFFF9E00)) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Second Face Premium Tier", fontWeight = FontWeight.Bold)
                            Text(
                                if (profile!!.isPremium) "All dynamic advanced engines active"
                                else "Unlock full wireless resolution bandwidths",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }

                        Icon(
                            Icons.Default.WorkspacePremium,
                            contentDescription = "Pro banner",
                            tint = if (profile!!.isPremium) Color(0xFFFF9E00) else Color.Gray,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("• Zero ads or screen projection time bounds", fontSize = 11.sp)
                    Text("• High Fidelity Quad-HD 2K WebRTC streaming support", fontSize = 11.sp)
                    Text("• Audio output relay synchronization enabled", fontSize = 11.sp)
                    Text("• Cross-network internet cloud relays active", fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.togglePremium() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (profile!!.isPremium) Color.Gray else Color(0xFFFF9E00)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (profile!!.isPremium) "Deactivate Premium Trial"
                            else "Upgrade to Ultra Pro Licensing",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// 15. WEB DASHBOARD TUTORIAL (Walkthrough showing browser WebSocket URL links)
@Composable
fun WebDashboardScreen(viewModel: SecondFaceViewModel) {
    val isServerRunning by viewModel.isServerRunning.collectAsStateWithLifecycle()
    val wsUrl by viewModel.wsUrl.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Browser Remote Control Panel", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Text(
            "Mirror your phone directly on a computer screen, tablet, or secondary display browser without installing any client software.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        // Web address showcase
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Local Web Server Endpoint URL", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00F0FF))
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "http://192.168.1.189:8080/dash",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            color = if (isServerRunning) Color(0xFF39FF14) else Color.Gray,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.updateClipboard("http://192.168.1.189:8080/dash") }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy text", tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                GlowStatusPill(label = "Local Node WebSocket Server", isActive = isServerRunning)
            }
        }

        // Web portal walkthrough instructions
        Text("Connect in 3 Fast Steps", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

        val instructions = listOf(
            Triple(
                "1",
                "Enable Client Server",
                "Ensure local mirroring is ON on the dashboard. Ensure both devices are connected to the same WiFi subnet bands."
            ),
            Triple(
                "2",
                "Open Browser Portal",
                "Access http://192.168.1.189:8080 on your laptop Chrome, Edge or Safari. Web sockets automatically bind."
            ),
            Triple(
                "3",
                "Authorize Connection",
                "Input the 6-digit session pin token from the secure pairing card. Low-latency H.265 screen sharing starts immediately."
            )
        )

        instructions.forEach { (num, title, body) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF5B6BFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(num, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    Text(body, fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
                }
            }
        }
    }
}
