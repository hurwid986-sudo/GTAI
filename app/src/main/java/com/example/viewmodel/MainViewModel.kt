package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.db.AppDatabase
import com.example.db.AssistantLogEntity
import com.example.db.ContactEntity
import com.example.db.NetworkAlertEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    Splash,
    Login,
    Dashboard,
    Assistant,
    Navigation,
    VehicleStatus,
    Settings,
    Emergency
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val contactDao = db.contactDao()
    private val alertDao = db.alertDao()
    private val logDao = db.logDao()

    // --- Screen Navigation ---
    var currentScreen by mutableStateOf(AppScreen.Splash)
        private set

    fun navigateTo(screen: AppScreen) {
        currentScreen = screen
        if (screen == AppScreen.Emergency) {
            triggerEmergencyAlarm()
        } else {
            isFatigueAlarmRinging = false
        }
    }

    // --- Authentication ---
    var userName by mutableStateOf("Elon Legacy")
    var userEmail by mutableStateOf("pilot@gtai.net")
    var isLoggedIn by mutableStateOf(false)
        private set

    fun performLogin(name: String, email: String) {
        userName = name.ifBlank { "Pilot Zero" }
        userEmail = email.ifBlank { "pilot@gtai.net" }
        isLoggedIn = true
        navigateTo(AppScreen.Dashboard)
    }

    fun performLogout() {
        isLoggedIn = false
        navigateTo(AppScreen.Login)
    }

    // --- Vehicle Telemetry State ---
    var batteryPercentage by mutableStateOf(88)
    var remainingRangeKm by mutableStateOf(528)
    var batteryTempCelsius by mutableStateOf(32.4f)
    var averageEfficiencyWhKm by mutableStateOf(142)
    var chargingSpeedKw by mutableStateOf(0f)
    var isCharging by mutableStateOf(false)
    var drivingSpeedKmh by mutableStateOf(0)
    var totalOdometerKm by mutableStateOf(12480.2)

    // --- AI Status ---
    var aiStatus by mutableStateOf("Core Nominal") // Scanning, Processing, High Performance, Alert
    var currentMood by mutableStateOf("Focused") // Balanced, Smiling, Tired, Unfocused
    var lastMoodCheckTime by mutableStateOf("")

    // --- Assistant State ---
    private val _isAiTalking = MutableStateFlow(false)
    val isAiTalking = _isAiTalking.asStateFlow()

    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice = _isRecordingVoice.asStateFlow()

    val assistantHistory: StateFlow<List<AssistantLogEntity>> = logDao.getAllLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Navigation Features ---
    var currentDestinationQuery by mutableStateOf("")
    var filteredChargingStationList = mutableListOf<ChargingStation>()
    var selectedTrafficPath by mutableStateOf("Bypass Alpha (Optimized)")
    var isRerouting by mutableStateOf(false)

    // --- Emergency State ---
    var isFatigueAlarmRinging by mutableStateOf(false)
    var selectedEmergencyContactPhone by mutableStateOf("+1 555-911-3030")
    var isSharingLocation by mutableStateOf(true)

    // --- Room Database State Flows ---
    val contactsList: StateFlow<List<ContactEntity>> = contactDao.getAllContacts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val networkAlertsList: StateFlow<List<NetworkAlertEntity>> = alertDao.getAllAlerts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Pre-populate some alerts and contacts on launch if database is empty
        viewModelScope.launch {
            if (contactsList.value.isEmpty()) {
                contactDao.insertContact(ContactEntity(name = "HQ Command", phone = "+1 (800) 555-0199", relationship = "Base Control"))
                contactDao.insertContact(ContactEntity(name = "Kora Prime", phone = "+1 (800) 555-8888", relationship = "Backup Team"))
            }
            if (networkAlertsList.value.isEmpty()) {
                alertDao.insertAlert(NetworkAlertEntity(title = "Slippery Vapor Curve", description = "Low friction section detected at Sector 4G. Recommending kinetic dampener active.", alertType = "warning", reporter = "Tesla Cyber_X1"))
                alertDao.insertAlert(NetworkAlertEntity(title = "Grid Friction Alpha", description = "Severe backup along Neon Highway Bypass. Automated route recommendation rerouted to bypass.", alertType = "danger", reporter = "Mainframe AI"))
                alertDao.insertAlert(NetworkAlertEntity(title = "Megawatt Charger 10", description = "Hyper charging hub online. 3 slots remaining at 450kW speed.", alertType = "info", reporter = "Network Core"))
            }

            // Populate some assistant welcome message if no chats exist
            val currentLogs = logDao.getAllLogs().first()
            if (currentLogs.isEmpty()) {
                logDao.insertLog(AssistantLogEntity(sender = "ai", message = "GT-AI Subsystems initialized. Primary interface active. Standing by for telemetry and steering commands, Pilot."))
            }

            // Start simulated vehicle heartbeats (telemetry changing dynamically!)
            startTelemetryHeartbeat()
        }
    }

    // --- Telemetry Simulation Loop ---
    private fun startTelemetryHeartbeat() {
        viewModelScope.launch {
            while (true) {
                delay(3000)
                // Randomly fluctuate energy usage slightly if driving, or just baseline pulse
                if (isCharging) {
                    if (batteryPercentage < 100) {
                        batteryPercentage += 1
                        remainingRangeKm = (batteryPercentage * 6.0).toInt()
                    } else {
                        isCharging = false
                        chargingSpeedKw = 0f
                    }
                } else {
                    // Slight fluctuate odomoter & efficiency
                    if (Random.nextFloat() > 0.7f) {
                        averageEfficiencyWhKm = (averageEfficiencyWhKm + Random.nextInt(-3, 4)).coerceIn(120, 180)
                    }
                }

                // AI pulse status modification
                if (Random.nextFloat() > 0.85f) {
                    val statusOptions = listOf("Core Nominal", "Optimizing Highway Grid", "Scanning Sectors", "Analyzing Driver Biometrics")
                    aiStatus = statusOptions.random()
                }
            }
        }
    }

    // --- Assistant Controls ---
    fun toggleVoiceRecording() {
        viewModelScope.launch {
            if (_isRecordingVoice.value) {
                // Done recording, call AI
                _isRecordingVoice.value = false
                processAndSendToAi("Simulated voice command to analyze drive parameters")
            } else {
                _isRecordingVoice.value = true
            }
        }
    }

    fun clearChatLogs() {
        viewModelScope.launch {
            logDao.clearLogs()
            logDao.insertLog(AssistantLogEntity(sender = "ai", message = "Telemetry records wiped. main database sanitized. standing by."))
        }
    }

    fun processAndSendToAi(userMessage: String) {
        if (userMessage.isBlank()) return
        viewModelScope.launch {
            // Write User comment
            logDao.insertLog(AssistantLogEntity(sender = "user", message = userMessage, mood = currentMood))

            // AI Status: Processing
            aiStatus = "AI Mainframe thinking..."
            _isAiTalking.value = true

            // AI response call to Gemini Client
            val reply = GeminiClient.generateResponse(userMessage, currentMood)

            // Write AI Response
            logDao.insertLog(AssistantLogEntity(sender = "ai", message = reply, mood = currentMood))

            aiStatus = "Core Nominal"
            _isAiTalking.value = false
        }
    }

    // --- Camera Mock-Scanning Mood Analyzer ---
    fun scanMoodAndRefactorSubsystems() {
        viewModelScope.launch {
            aiStatus = "Initializing Bio-Scanner"
            delay(1500)
            aiStatus = "Processing Face Matrix"
            delay(1500)

            val moods = listOf("Focused", "Calm and Steady", "Fatigued / Sleepy", "Drawn Out / Stressed")
            val newMood = moods.random()
            currentMood = newMood

            // Trigger warnings based on scanning
            if (newMood.contains("Fatigued") || newMood.contains("Stressed")) {
                aiStatus = "DANGER: HIGH DRIVER FATIGUE!"
                isFatigueAlarmRinging = true
                navigateTo(AppScreen.Emergency)
                processAndSendToAi("Pilot biometrics show critical exhaustion levels. Propose coffee stops or automated self-docking maneuvers.")
            } else {
                aiStatus = "Bio Matrix Nominal"
                isFatigueAlarmRinging = false
                processAndSendToAi("My biometric scanner matches your smile. I have optimized the ambient lighting matrix to calm cyan frequencies. Power mode: Grand Touring unleashed.")
            }
        }
    }

    // --- Navigation Utilities ---
    fun findChargingStations(query: String) {
        currentDestinationQuery = query
        viewModelScope.launch {
            isRerouting = true
            delay(1200) // Optimization simulation
            val rawStations = listOf(
                ChargingStation("N-Volt Superhub", "Neon Bypass 1A", "450 kW", 0.8f, batteryPercentage + 12),
                ChargingStation("Tron Grid Terminal", "Cyber Highway Sector 3", "350 kW", 2.1f, batteryPercentage - 5),
                ChargingStation("Tesla Hyper Charger", "Core Metropolis Main Expressway", "250 kW", 5.4f, batteryPercentage - 18),
                ChargingStation("ZeroLag Power Point", "Vapor District Grid", "150 kW", 8.2f, batteryPercentage - 30)
            )
            filteredChargingStationList.clear()
            filteredChargingStationList.addAll(
                if (query.isBlank()) rawStations 
                else rawStations.filter { it.name.lowercase().contains(query.lowercase()) || it.address.lowercase().contains(query.lowercase()) }
            )
            isRerouting = false
        }
    }

    // --- GT-AI Network Alert Submission ---
    fun submitNetworkAlert(title: String, description: String, alertType: String) {
        viewModelScope.launch {
            alertDao.insertAlert(
                NetworkAlertEntity(
                    title = title,
                    description = description,
                    alertType = alertType,
                    reporter = "GT-AI Mainframe Node"
                )
            )
            processAndSendToAi("Transmitting community reports: '$title' posted on GT-AI shared neural highway intelligence.")
        }
    }

    // --- Emergency Subsystem ---
    private fun triggerEmergencyAlarm() {
        isFatigueAlarmRinging = true
        // Set state
        aiStatus = "CRITICAL COGNITIVE ALERT"
    }

    fun dismissEmergencyAlarm() {
        isFatigueAlarmRinging = false
        aiStatus = "Core Nominal"
        if (currentScreen == AppScreen.Emergency) {
            navigateTo(AppScreen.Dashboard)
        }
    }

    fun addEmergencyContact(name: String, phone: String, relation: String) {
        viewModelScope.launch {
            contactDao.insertContact(ContactEntity(name = name, phone = phone, relationship = relation))
            processAndSendToAi("Emergency dispatch contact updated. Added $name ($phone) into safety registry.")
        }
    }

    fun deleteEmergencyContact(id: Long) {
        viewModelScope.launch {
            contactDao.deleteContact(id)
        }
    }

    fun toggleLocationSharing() {
        isSharingLocation = !isSharingLocation
    }

    fun triggerSimulatedCharging() {
        isCharging = !isCharging
        chargingSpeedKw = if (isCharging) 350f else 0f
    }
}

data class ChargingStation(
    val name: String,
    val address: String,
    val speed: String,
    val distanceKm: Float,
    val arrivalBatteryProjected: Int
)
