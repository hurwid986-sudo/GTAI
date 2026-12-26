package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.db.AssistantLogEntity
import com.example.db.ContactEntity
import com.example.db.NetworkAlertEntity
import com.example.ui.components.FuturisticCarCanvas
import com.example.ui.components.GlassCard
import com.example.ui.components.VoiceWaveAnimation
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ChargingStation
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GtaiMainScreen(viewModel: MainViewModel) {
    val context = LocalContext.current

    // Observe DB lists
    val chatHistory by viewModel.assistantHistory.collectAsStateWithLifecycle()
    val emergencyContacts by viewModel.contactsList.collectAsStateWithLifecycle()
    val networkAlerts by viewModel.networkAlertsList.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CyberBlack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Apply a global subtle holographic matrix layout background
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 60f
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(
                        color = CyberCyan.copy(alpha = 0.02f),
                        start = Offset(x.toFloat(), 0f),
                        end = Offset(x.toFloat(), size.height),
                        strokeWidth = 1f
                    )
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(
                        color = CyberCyan.copy(alpha = 0.02f),
                        start = Offset(0f, y.toFloat()),
                        end = Offset(size.width, y.toFloat()),
                        strokeWidth = 1f
                    )
                }
            }

            // Route screens
            AnimatedContent(
                targetState = viewModel.currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(400))
                },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    AppScreen.Splash -> SplashScreenView(onSplashFinished = {
                        viewModel.navigateTo(AppScreen.Login)
                    })
                    AppScreen.Login -> LoginScreenView(onLogin = { name, email ->
                        viewModel.performLogin(name, email)
                    })
                    else -> CockpitLayout(
                        currentScreen = screen,
                        viewModel = viewModel,
                        chats = chatHistory,
                        contacts = emergencyContacts,
                        alerts = networkAlerts
                    )
                }
            }
        }
    }
}

// ==========================================
// 1. SPLASH SCREEN
// ==========================================
@Composable
fun SplashScreenView(onSplashFinished: () -> Unit) {
    val scope = rememberCoroutineScope()
    var systemLoadProgress by remember { mutableStateOf(0f) }
    var bootChecklistIndex by remember { mutableStateOf(0) }
    
    val checklist = listOf(
        "GT-AI NEURAL SUBSYSTEMS... ACTIVE",
        "QUANTUM INVERTER VOLTAGE... STEADY",
        "BIOMETRICS SCANNER SYNCED... SUCCESS",
        "TRON-NEON LIGHT ARRAY DIODE... ONLINE",
        "GEMINI CORE SENTIENT LAYER... ESTABLISHED"
    )

    LaunchedEffect(Unit) {
        scope.launch {
            while (systemLoadProgress < 1.0f) {
                delay(60)
                systemLoadProgress += 0.025f
                if (systemLoadProgress > 0.2f && bootChecklistIndex == 0) bootChecklistIndex = 1
                if (systemLoadProgress > 0.4f && bootChecklistIndex == 1) bootChecklistIndex = 2
                if (systemLoadProgress > 0.6f && bootChecklistIndex == 2) bootChecklistIndex = 3
                if (systemLoadProgress > 0.8f && bootChecklistIndex == 3) bootChecklistIndex = 4
            }
            delay(800)
            onSplashFinished()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Holographic rotating loading circle
        val infiniteTransition = rememberInfiniteTransition(label = "SplashCircular")
        val rotationAngle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(2500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "Rotation"
        )

        Box(
            modifier = Modifier
                .size(160.dp)
                .drawBehind {
                    drawCircle(
                        color = CyberCyan.copy(alpha = 0.05f),
                        radius = size.width / 2
                    )
                    drawCircle(
                        color = CyberCyan,
                        radius = size.width / 2 * 0.9f,
                        style = Stroke(
                            width = 3f,
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                floatArrayOf(25f, 15f),
                                rotationAngle
                            )
                        )
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "GT",
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "AI OS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = CyberCyan.copy(alpha = 0.7f),
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "MAIN TELEMETRY LOADING",
            fontSize = 12.sp,
            color = CyberLightCyan.copy(alpha = 0.9f),
            letterSpacing = 3.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Cyberpunk progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(CyberGray)
                .border(0.5.dp, CyberCyan.copy(alpha = 0.3f), RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(systemLoadProgress)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(CyberBlue, CyberCyan)
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Checklist loader logs
        Text(
            text = checklist.getOrElse(bootChecklistIndex) { "COMPILING COCKPIT CHASSIS" },
            fontSize = 11.sp,
            color = CyberCyan,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

// ==========================================
// 2. LOGIN / COCKPIT INITIALIZATION
// ==========================================
@Composable
fun LoginScreenView(onLogin: (String, String) -> Unit) {
    var rawName by remember { mutableStateOf("") }
    var rawEmail by remember { mutableStateOf("") }
    var keyPasscode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "COCKPIT SYSTEM AUTH",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = CyberCyan,
            letterSpacing = 4.sp,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "GT-AI FLIGHT INTEGRATION",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        GlassCard(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .testTag("login_card")
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "DIAGNOSTICS & PILOT CREDENTIALS",
                    fontSize = 11.sp,
                    color = CyberCyan.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = rawName,
                    onValueChange = { rawName = it },
                    label = { Text("Pilot Callsign (Name)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberGlassBorder,
                        focusedLabelColor = CyberCyan,
                        unfocusedLabelColor = CyberLightCyan.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pilot_name_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = rawEmail,
                    onValueChange = { rawEmail = it },
                    label = { Text("Failsafe Mainframe Email") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberGlassBorder,
                        focusedLabelColor = CyberCyan,
                        unfocusedLabelColor = CyberLightCyan.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pilot_email_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = keyPasscode,
                    onValueChange = { keyPasscode = it },
                    label = { Text("Reactor Grid PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberGlassBorder,
                        focusedLabelColor = CyberCyan,
                        unfocusedLabelColor = CyberLightCyan.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pilot_pin_input")
                )

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = {
                        onLogin(rawName, rawEmail)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = CyberBlack
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("initiate_cockpit_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.OfflineBolt,
                            contentDescription = "Engage Engine",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "INITIALIZE COCKPIT OS",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. UNIFIED COCKPIT OS LAYOUT (MAIN APPLICATION CONTAINER)
// ==========================================
@Composable
fun CockpitLayout(
    currentScreen: AppScreen,
    viewModel: MainViewModel,
    chats: List<AssistantLogEntity>,
    contacts: List<ContactEntity>,
    alerts: List<NetworkAlertEntity>
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Upper HUD Stat Bar (Header)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberDark)
                .drawBehind {
                    drawLine(
                        color = CyberGlassBorder,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CyberCyan.copy(alpha = 0.15f))
                        .border(1.dp, CyberCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "GT",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "GT-AI MAINFRAME",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "NODE: ${viewModel.aiStatus}",
                        fontSize = 9.sp,
                        color = CyberCyan,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Quick Energy HUD readouts
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (viewModel.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryFull,
                    contentDescription = "Battery Status",
                    tint = CyberCyan,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { viewModel.triggerSimulatedCharging() }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${viewModel.batteryPercentage}%",
                    fontSize = 12.sp,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Mood Scanner Indicator",
                    tint = if (viewModel.currentMood.contains("Tired") || viewModel.currentMood.contains("Stressed")) NeonRed else CyberCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = viewModel.currentMood.uppercase(),
                    fontSize = 10.sp,
                    color = if (viewModel.currentMood.contains("Tired") || viewModel.currentMood.contains("Stressed")) NeonRed else CyberLightCyan,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Body Content Screen Area (Scrollable or Layout specific)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (currentScreen) {
                AppScreen.Dashboard -> DashboardTabView(viewModel)
                AppScreen.Assistant -> AssistantTabView(viewModel, chats)
                AppScreen.Navigation -> NavigationTabView(viewModel, alerts)
                AppScreen.VehicleStatus -> VehicleStatusTabView(viewModel)
                AppScreen.Settings -> SettingsTabView(viewModel)
                AppScreen.Emergency -> EmergencyTabView(viewModel, contacts)
                else -> DashboardTabView(viewModel)
            }
        }

        // Bottom Cockpit Navigation Controller (Styled exactly like a premium EV tablet tab-bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberDark)
                .drawBehind {
                    drawLine(
                        color = CyberGlassBorder,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .padding(vertical = 10.dp, horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val navItems = listOf(
                NavItem(AppScreen.Dashboard, Icons.Default.Speed, "HUD"),
                NavItem(AppScreen.Assistant, Icons.Default.Mic, "AI ASSIST"),
                NavItem(AppScreen.Navigation, Icons.Default.Navigation, "NAV"),
                NavItem(AppScreen.VehicleStatus, Icons.Default.BatteryChargingFull, "ENERGY"),
                NavItem(AppScreen.Settings, Icons.Default.Settings, "DEVICES"),
                NavItem(AppScreen.Emergency, Icons.Default.Warning, "ALERT", NeonRed)
            )

            navItems.forEach { item ->
                val isSelected = currentScreen == item.screen
                val tintColor = if (isSelected) {
                    item.customColor ?: CyberCyan
                } else {
                    CyberLightCyan.copy(alpha = 0.5f)
                }

                Column(
                    modifier = Modifier
                        .clickable { viewModel.navigateTo(item.screen) }
                        .padding(horizontal = 6.dp)
                        .testTag("nav_btn_${item.screen.name}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = tintColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        fontSize = 8.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = tintColor,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

data class NavItem(
    val screen: AppScreen,
    val icon: ImageVector,
    val label: String,
    val customColor: Color? = null
)

// ==========================================
// 4. TAB VIEW: AI DASHBOARD HUD
// ==========================================
@Composable
fun DashboardTabView(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Holographic Car Model
        Text(
            text = "HOLOGRAPHIC CHASSIS ROTATION",
            fontSize = 11.sp,
            color = CyberCyan,
            letterSpacing = 2.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("car_visual_card")
        ) {
            Column {
                FuturisticCarCanvas(
                    speedKmh = viewModel.drivingSpeedKmh,
                    isCharging = viewModel.isCharging
                )

                // Quick Charging toggle button & speed text overlay
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (viewModel.isCharging) "HYPER CHARGING TERMINAL" else "KINETIC POWER PACK",
                            fontSize = 11.sp,
                            color = CyberLightCyan.copy(alpha = 0.7f),
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (viewModel.isCharging) "+350kW (Plasma-Grid)" else "Grid Disconnected",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (viewModel.isCharging) CyberCyan else Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Button(
                        onClick = { viewModel.triggerSimulatedCharging() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (viewModel.isCharging) NeonRed else CyberCyan,
                            contentColor = CyberBlack
                        ),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (viewModel.isCharging) "STOP CHARGE" else "SIMULATE PLUG",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid Metrics: Battery, Range, Temp, Speed
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Battery Card
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "BATTERY",
                            fontSize = 9.sp,
                            color = CyberLightCyan.copy(alpha = 0.6f),
                            fontFamily = FontFamily.Monospace
                        )
                        Icon(
                            imageVector = Icons.Default.BatteryChargingFull,
                            contentDescription = "Energy",
                            tint = CyberCyan,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${viewModel.batteryPercentage}%",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Matrix Nominal",
                        fontSize = 9.sp,
                        color = CyberCyan,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Remaining Range Card
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "RANGE LIMIT",
                            fontSize = 9.sp,
                            color = CyberLightCyan.copy(alpha = 0.6f),
                            fontFamily = FontFamily.Monospace
                        )
                        Icon(
                            imageVector = Icons.Default.EvStation,
                            contentDescription = "Kilometers",
                            tint = CyberCyan,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${viewModel.remainingRangeKm} KM",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Efficiency optimized",
                        fontSize = 9.sp,
                        color = CyberCyan,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Core Temperature
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "CORE TEMP",
                            fontSize = 9.sp,
                            color = CyberLightCyan.copy(alpha = 0.6f),
                            fontFamily = FontFamily.Monospace
                        )
                        Icon(
                            imageVector = Icons.Default.Thermostat,
                            contentDescription = "Temp",
                            tint = CyberCyan,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${viewModel.batteryTempCelsius}°C",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Quantum Helium cooled",
                        fontSize = 9.sp,
                        color = CyberCyan,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Pilot Mood Status
            GlassCard(modifier = Modifier.weight(1f)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "BIOMETRICS",
                            fontSize = 9.sp,
                            color = CyberLightCyan.copy(alpha = 0.6f),
                            fontFamily = FontFamily.Monospace
                        )
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = "Face Indicator",
                            tint = if (viewModel.currentMood.contains("Tired")) NeonRed else CyberCyan,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = viewModel.currentMood,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (viewModel.currentMood.contains("Tired")) NeonRed else Color.White,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = if (viewModel.currentMood.contains("Tired")) "Siren pre-activated" else "Subsystems adapted",
                        fontSize = 9.sp,
                        color = if (viewModel.currentMood.contains("Tired")) NeonRed else CyberCyan,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Simulated Scanning HUD Map
        Text(
            text = "LIVE TELEMETRY COCKPIT RADAR (HUD MAP)",
            fontSize = 11.sp,
            color = CyberCyan,
            letterSpacing = 2.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Background compass map target grids
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2
                    val cy = size.height / 2

                    drawCircle(color = CyberCyan.copy(alpha = 0.05f), radius = 180f)
                    drawCircle(color = CyberCyan.copy(alpha = 0.08f), radius = 100f)

                    // Draw holographic navigation arrows
                    drawLine(
                        color = CyberCyan.copy(alpha = 0.3f),
                        start = Offset(cx - 300f, cy + 90f),
                        end = Offset(cx + 300f, cy - 90f),
                        strokeWidth = 3f
                    )
                    // Vehicle pointer (Current position)
                    drawCircle(color = CyberCyan, radius = 6f, center = Offset(cx, cy))
                    drawCircle(color = CyberCyan.copy(alpha = 0.5f), radius = 16f, center = Offset(cx, cy), style = Stroke(2f))

                    // Radar blips (Charging stations and Danger spots nearby)
                    drawCircle(color = NeonRed, radius = 5f, center = Offset(cx - 80f, cy - 35f))
                    drawCircle(color = Color.Green, radius = 5f, center = Offset(cx + 120f, cy + 30f))
                    drawCircle(color = Color.Green, radius = 5f, center = Offset(cx - 150f, cy - 10f))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = "GRID GPS SYNCED",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "NEON DOWNTOWN HIGHWAY SECTOR 4",
                        fontSize = 9.sp,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }

                IconButton(
                    onClick = { viewModel.navigateTo(AppScreen.Navigation) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .background(CyberCyan, CircleShape)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = "Expand Map",
                        tint = CyberBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// 5. TAB VIEW: GT-AI ASSISTANT (CONVO + MOOD CHECK)
// ==========================================
@Composable
fun AssistantTabView(viewModel: MainViewModel, chats: List<AssistantLogEntity>) {
    var chatMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val scrollState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current

    val listening by viewModel.isRecordingVoice.collectAsStateWithLifecycle()
    val talking by viewModel.isAiTalking.collectAsStateWithLifecycle()

    // Scroll to bottom on history update
    LaunchedEffect(chats.size) {
        if (chats.isNotEmpty()) {
            scrollState.animateScrollToItem(chats.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Holographic AI orb container
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "GT-AI COGNITIVE MAIN NODE",
                    fontSize = 12.sp,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Conversational artificial soul",
                    fontSize = 10.sp,
                    color = CyberLightCyan.copy(alpha = 0.6f),
                    fontFamily = FontFamily.Monospace
                )
            }

            Button(
                onClick = { viewModel.scanMoodAndRefactorSubsystems() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan.copy(alpha = 0.15f),
                    contentColor = CyberCyan
                ),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, CyberCyan),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.testTag("scan_mood_button")
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Scan Mood Check",
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SCAN MOOD",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Central Orb & Oscilloscope Waves
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
            VoiceWaveAnimation(
                isListening = listening,
                isTalking = talking,
                isThinking = viewModel.aiStatus.contains("thinking")
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Conversation history list box
        GlassCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = scrollState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("conversation_chat_logs"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(chats) { log ->
                        val isUser = log.sender == "user"
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .background(
                                        color = if (isUser) CyberGray else CyberBlue.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 0.dp,
                                            bottomEnd = if (isUser) 0.dp else 12.dp
                                        )
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isUser) CyberGlassBorder else CyberCyan.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 0.dp,
                                            bottomEnd = if (isUser) 0.dp else 12.dp
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = if (isUser) "PILOT (${log.mood.uppercase()})" else "GT-AI FRAME",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberCyan,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = log.message,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom typing & speaking interface row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reset Logs trash can
                    IconButton(
                        onClick = { viewModel.clearChatLogs() },
                        modifier = Modifier
                            .background(CyberGray, RoundedCornerShape(8.dp))
                            .size(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Wipe Logs",
                            tint = NeonRed
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = chatMessage,
                        onValueChange = { chatMessage = it },
                        placeholder = { Text("Ask GT-AI Subsystems...", fontSize = 12.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CyberGlassBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("assistant_text_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Voice Wave / Mic selector
                    IconButton(
                        onClick = { viewModel.toggleVoiceRecording() },
                        modifier = Modifier
                            .background(if (listening) NeonRed else CyberCyan, RoundedCornerShape(8.dp))
                            .size(42.dp)
                            .testTag("recorder_mic_button")
                    ) {
                        Icon(
                            imageVector = if (listening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = "Voice Assistant Control",
                            tint = CyberBlack
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Send text button
                    IconButton(
                        onClick = {
                            if (chatMessage.isNotBlank()) {
                                viewModel.processAndSendToAi(chatMessage)
                                chatMessage = ""
                                keyboardController?.hide()
                            }
                        },
                        modifier = Modifier
                            .background(CyberBlue, RoundedCornerShape(8.dp))
                            .size(42.dp)
                            .testTag("send_prompt_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Command",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}



// ==========================================
// 6. TAB VIEW: SMART NAVIGATION
// ==========================================
@Composable
fun NavigationTabView(viewModel: MainViewModel, alerts: List<NetworkAlertEntity>) {
    var searchDestination by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "AI AUTONOMOUS ROUTING",
            fontSize = 12.sp,
            color = CyberCyan,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = "Grid Congestion & MegaVolt Station Analytics",
            fontSize = 10.sp,
            color = CyberLightCyan.copy(alpha = 0.6f),
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Reroute alerts section
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = "ACTIVE PATH: ${viewModel.selectedTrafficPath}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "GT-AI Neural System is auto-optimizing bypasses according to active accidents reported dynamically by shared telemetry node warnings.",
                    fontSize = 11.sp,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Bar Charging terminals finder
        OutlinedTextField(
            value = searchDestination,
            onValueChange = {
                searchDestination = it
                viewModel.findChargingStations(it)
            },
            label = { Text("Find Charging Hubs / Destinations...") },
            singleLine = true,
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = CyberCyan
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyberCyan,
                unfocusedBorderColor = CyberGlassBorder,
                focusedLabelColor = CyberCyan,
                unfocusedLabelColor = CyberLightCyan.copy(alpha = 0.5f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("charging_search_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "OPTIMIZED CHARGING STATION TERMINALS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = CyberLightCyan,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Station Lists
        if (viewModel.isRerouting) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = CyberCyan)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("charging_stations_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Initialize default stations if empty
                val fallbackStations = if (viewModel.filteredChargingStationList.isEmpty()) {
                    listOf(
                        ChargingStation("N-Volt Superhub", "Neon Bypass 1A", "450 kW", 0.8f, viewModel.batteryPercentage + 12),
                        ChargingStation("Tron Grid Terminal", "Cyber Highway Sector 3", "350 kW", 2.1f, viewModel.batteryPercentage - 5),
                        ChargingStation("Tesla Hyper Charger", "Core Metropolis Main Expressway", "250 kW", 5.4f, viewModel.batteryPercentage - 18)
                    )
                } else viewModel.filteredChargingStationList

                items(fallbackStations) { station ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = station.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontFamily = FontFamily.SansSerif
                                )
                                Text(
                                    text = "${station.address} • ${station.distanceKm} KM AWAY",
                                    fontSize = 10.sp,
                                    color = CyberLightCyan.copy(alpha = 0.7f),
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = station.speed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Arrival batt: ${station.arrivalBatteryProjected}%",
                                    fontSize = 10.sp,
                                    color = if (station.arrivalBatteryProjected < 20) NeonRed else Color.Green,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. TAB VIEW: ENERGY MANAGEMENT
// ==========================================
@Composable
fun VehicleStatusTabView(viewModel: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "ENERGY SUBSYSTEM MATRIX",
            fontSize = 12.sp,
            color = CyberCyan,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Active speed optimization & battery health curves",
            fontSize = 10.sp,
            color = CyberLightCyan.copy(alpha = 0.6f),
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Kinetic Grid efficiency chart
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = "HISTORICAL METRIC: WH/KM CONSUMPTION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Real-time algorithmic consumption stats over previous 50km",
                    fontSize = 10.sp,
                    color = CyberLightCyan.copy(alpha = 0.7f),
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Custom charts drawn on Canvas using sine-cos wave combinations! Very cyberpunk
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    // Drawing graph axis gridlines
                    for (i in 1..4) {
                        val rowY = h * (i / 4f)
                        drawLine(
                            color = CyberGlassBorder.copy(alpha = 0.2f),
                            start = Offset(0f, rowY),
                            end = Offset(w, rowY),
                            strokeWidth = 1f
                        )
                    }

                    val graphPoints = mutableListOf<Offset>()
                    val samples = 35
                    for (stepIdx in 0..samples) {
                        val fraction = stepIdx / samples.toFloat()
                        val posX = w * fraction
                        // Wave form calculations representing dynamic power consumption
                        val consumptionValueMinMax = 145f + 16f * sin(fraction * 15f) - 8f * cos(fraction * 8f)
                        val relativeY = h - ((consumptionValueMinMax - 100f) / 100f) * h
                        graphPoints.add(Offset(posX, relativeY))
                    }

                    // Draw graph gradient path
                    val gradientPath = Path().apply {
                        moveTo(0f, h)
                        graphPoints.forEach { lineTo(it.x, it.y) }
                        lineTo(w, h)
                        close()
                    }
                    drawPath(
                        path = gradientPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(CyberCyan.copy(alpha = 0.3f), Color.Transparent),
                            startY = 0f,
                            endY = h
                        )
                    )

                    // Draw the core glowing path line
                    for (idx in 0 until graphPoints.size - 1) {
                        drawLine(
                            color = CyberCyan,
                            start = graphPoints[idx],
                            end = graphPoints[idx + 1],
                            strokeWidth = 3f
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Current average economy stat footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "ECONOMY FACTOR",
                            fontSize = 10.sp,
                            color = CyberLightCyan.copy(alpha = 0.7f),
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${viewModel.averageEfficiencyWhKm} Wh / KM",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "SCORE",
                            fontSize = 10.sp,
                            color = CyberLightCyan.copy(alpha = 0.7f),
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "98/100 (S-Class)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Green,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid Battery Diagnostic meters
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = "HARDWARE HEALTH REPORT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(12.dp))

                val specs = listOf(
                    "Primary Cell Condition" to "99.4% (Quantum Peak)",
                    "Subsystem Voltage Feed" to "785 Volts",
                    "Cooling Grid Liquid Level" to "Nominal (Hydro Helium)",
                    "Auto Balancing Matrix" to "Engaged and Stable",
                    "Regenerative Brake Reclaim" to "S-Tier Performance"
                )

                specs.forEach { spec ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = spec.first,
                            fontSize = 11.sp,
                            color = Color.White
                        )
                        Text(
                            text = spec.second,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. TAB VIEW: VEHICLE IN-DEEP SETTINGS
// ==========================================
@Composable
fun SettingsTabView(viewModel: MainViewModel) {
    var editName by remember { mutableStateOf(viewModel.userName) }
    var editEmail by remember { mutableStateOf(viewModel.userEmail) }
    var autoDampenerEnabled by remember { mutableStateOf(true) }
    var soundEffectsEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "COCKPIT PREFERENCES",
            fontSize = 12.sp,
            color = CyberCyan,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = "Customize pilot details & HUD parameters",
            fontSize = 10.sp,
            color = CyberLightCyan.copy(alpha = 0.6f),
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Profile details config
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = "PILOT COCKPIT IDENTIFICATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Callsign (Name)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberGlassBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = editEmail,
                    onValueChange = { editEmail = it },
                    label = { Text("Tactical Email Link") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberGlassBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.performLogin(editName, editEmail)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = CyberBlack
                    ),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "COMMIT PILOT SPECS",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // HUD Customizations toggles
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = "OS INTEGRATION FLIGHT PARAMS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Auto Kinetic Dampener",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Mitigates high speed slip risk",
                            fontSize = 10.sp,
                            color = CyberLightCyan.copy(alpha = 0.7f)
                        )
                    }

                    Switch(
                        checked = autoDampenerEnabled,
                        onCheckedChange = { autoDampenerEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberCyan,
                            checkedTrackColor = CyberBlue
                        )
                    )
                }

                Divider(color = CyberGlassBorder, thickness = 0.5.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Neural Grid Spatial Sound",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Cyberpunk high fidelity chime on start",
                            fontSize = 10.sp,
                            color = CyberLightCyan.copy(alpha = 0.7f)
                        )
                    }

                    Switch(
                        checked = soundEffectsEnabled,
                        onCheckedChange = { soundEffectsEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CyberCyan,
                            checkedTrackColor = CyberBlue
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Log out safely
        Button(
            onClick = { viewModel.performLogout() },
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonRed.copy(alpha = 0.2f),
                contentColor = NeonRed
            ),
            border = BorderStroke(1.dp, NeonRed),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("logout_deck_button")
        ) {
            Text(
                text = "DISCONNECT TERMINAL SECURELY",
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

// ==========================================
// 9. TAB VIEW: EMERGENCY COCKPIT DECK
// ==========================================
@Composable
fun EmergencyTabView(viewModel: MainViewModel, contacts: List<ContactEntity>) {
    val context = LocalContext.current
    var addContactName by remember { mutableStateOf("") }
    var addContactPhone by remember { mutableStateOf("") }
    var addContactRelation by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Red Pulsing Flashing Emergency banner
        val infiniteTransition = rememberInfiniteTransition(label = "RedAlarmPulse")
        val alarmAlpha by infiniteTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = FastOutLinearInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "AlarmAlpha"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(NeonRed.copy(alpha = alarmAlpha * 0.4f), Color.Transparent)
                    )
                )
                .border(2.dp, NeonRed, RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Dangerous,
                        contentDescription = "Siren Alert",
                        tint = NeonRed,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "GT-AI SAFETY PROTOCOL",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Active Fatigue sensors are tracking eye blinking and head tilting logs. Keep location broadcasting enabled to allow emergency response if crash decelerations trigger.",
                    fontSize = 11.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                if (viewModel.isFatigueAlarmRinging) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { viewModel.dismissEmergencyAlarm() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = CyberBlack
                        ),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "DISMISS COGNITIVE SIREN ALARM",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Location broadcasting switcher
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LIVE LOCATION SHARING",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (viewModel.isSharingLocation) "BROADCASTING GRID: ON" else "BROADCASTING: OFF",
                        fontSize = 10.sp,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Button(
                    onClick = { viewModel.toggleLocationSharing() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (viewModel.isSharingLocation) CyberCyan else CyberGray,
                        contentColor = CyberBlack
                    ),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (viewModel.isSharingLocation) "ACTIVE GONG" else "OFFLINE GRID",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Room-persisted Safety Dispatch Registry list
        Text(
            text = "FAILSAFE EMERGENCY DISPATCHES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = CyberCyan,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Direct Telephone trigger list
        contacts.forEach { contact ->
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = contact.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${contact.relationship.lowercase()} • ${contact.phone}",
                            fontSize = 11.sp,
                            color = CyberLightCyan.copy(alpha = 0.7f),
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Row {
                        IconButton(
                            onClick = {
                                val u = Uri.parse("tel:" + contact.phone)
                                val i = Intent(Intent.ACTION_DIAL, u)
                                context.startActivity(i)
                            },
                            modifier = Modifier.background(CyberCyan, CircleShape).size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Call Contact",
                                tint = CyberBlack,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = { viewModel.deleteEmergencyContact(contact.id) },
                            modifier = Modifier.background(CyberGray, CircleShape).size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove Contact",
                                tint = NeonRed,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Add safety contact form
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = "ADD FAILSAFE PROTOCOL PARTNER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = addContactName,
                    onValueChange = { addContactName = it },
                    label = { Text("Contact Callsign (Name)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberGlassBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = addContactPhone,
                    onValueChange = { addContactPhone = it },
                    label = { Text("Failsafe Tele-Line (Phone)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberGlassBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = addContactRelation,
                    onValueChange = { addContactRelation = it },
                    label = { Text("Relational Sector (Relationship)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = CyberGlassBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (addContactName.isNotBlank() && addContactPhone.isNotBlank()) {
                            viewModel.addEmergencyContact(addContactName, addContactPhone, addContactRelation)
                            addContactName = ""
                            addContactPhone = ""
                            addContactRelation = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberCyan,
                        contentColor = CyberBlack
                    ),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "REGISTER TEAM CONTACT",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
