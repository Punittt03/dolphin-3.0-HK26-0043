package com.safesignal.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.safesignal.app.SafeSignalApplication
import com.safesignal.app.data.model.EmergencyContact
import com.safesignal.app.data.model.PoliceStation
import com.safesignal.app.data.model.TriggerType
import com.safesignal.app.data.preferences.UserPreferences
import com.safesignal.app.emergency.EmergencyOrchestrator
import com.safesignal.app.emergency.EmergencyUiState
import com.safesignal.app.location.HaversineUtil
import com.safesignal.app.location.LocationTracker
import com.safesignal.app.service.SafeModeForegroundService
import com.safesignal.app.ui.components.CountdownOverlay
import com.safesignal.app.ui.screens.AlertHistoryScreen
import com.safesignal.app.ui.screens.HomeScreen
import com.safesignal.app.ui.screens.SettingsScreen
import com.safesignal.app.ui.theme.CardSurface
import com.safesignal.app.ui.theme.CrimsonRed
import com.safesignal.app.ui.theme.DarkBg
import com.safesignal.app.ui.theme.SafeSignalTheme
import com.safesignal.app.ui.theme.TextMuted
import com.safesignal.app.ui.theme.TextWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

enum class ScreenTab {
    HOME,
    HISTORY,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    private lateinit var prefs: UserPreferences
    private lateinit var locationTracker: LocationTracker
    private lateinit var emergencyOrchestrator: EmergencyOrchestrator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = UserPreferences.getInstance(this)
        locationTracker = LocationTracker(this)
        emergencyOrchestrator = EmergencyOrchestrator.getInstance(this, locationTracker)
        emergencyOrchestrator.attachLifecycleOwner(this)

        setContent {
            SafeSignalTheme {
                SafeSignalAppContent(
                    prefs = prefs,
                    locationTracker = locationTracker,
                    emergencyOrchestrator = emergencyOrchestrator,
                    onRequestPermissions = { requestAllPermissions() }
                )
            }
        }
    }

    private fun requestAllPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            requestPermissions(missing.toTypedArray(), 100)
        }
    }
}

@Composable
fun SafeSignalAppContent(
    prefs: UserPreferences,
    locationTracker: LocationTracker,
    emergencyOrchestrator: EmergencyOrchestrator,
    onRequestPermissions: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val database = SafeSignalApplication.instance.database

    var selectedTab by remember { mutableStateOf(ScreenTab.HOME) }
    val isSafeModeOn by prefs.safeModeState.collectAsState()
    val emergencyState by emergencyOrchestrator.uiState.collectAsState()
    val currentLocation by locationTracker.currentLocation.collectAsState()

    val contacts by database.contactDao().getAllContacts().collectAsState(initial = emptyList())
    val alerts by database.alertDao().getAllAlerts().collectAsState(initial = emptyList())

    var nearestStation by remember { mutableStateOf<Pair<PoliceStation, Double>?>(null) }

    // Launcher for permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allGranted = results.values.all { it }
        if (!allGranted) {
            Toast.makeText(context, "Some safety permissions are missing for full offline protection", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    // Refresh nearest police station on location change
    LaunchedEffect(currentLocation) {
        currentLocation?.let { loc ->
            coroutineScope.launch(Dispatchers.IO) {
                val stations = database.policeStationDao().getAllStations()
                nearestStation = HaversineUtil.findNearestPoliceStation(loc.latitude, loc.longitude, stations)
            }
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = CardSurface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == ScreenTab.HOME,
                    onClick = { selectedTab = ScreenTab.HOME },
                    icon = { Icon(Icons.Default.Shield, contentDescription = "Shield") },
                    label = { Text("Shield") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CrimsonRed,
                        selectedTextColor = CrimsonRed,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = DarkBg
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == ScreenTab.HISTORY,
                    onClick = { selectedTab = ScreenTab.HISTORY },
                    icon = { Icon(Icons.Default.History, contentDescription = "Alerts") },
                    label = { Text("Alerts") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CrimsonRed,
                        selectedTextColor = CrimsonRed,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = DarkBg
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == ScreenTab.SETTINGS,
                    onClick = { selectedTab = ScreenTab.SETTINGS },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CrimsonRed,
                        selectedTextColor = CrimsonRed,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = DarkBg
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                ScreenTab.HOME -> {
                    HomeScreen(
                        isSafeModeOn = isSafeModeOn,
                        onToggleSafeMode = { enabled ->
                            if (enabled) {
                                SafeModeForegroundService.startService(context)
                            } else {
                                SafeModeForegroundService.stopService(context)
                            }
                        },
                        emergencyState = emergencyState,
                        currentLocation = currentLocation,
                        nearestPoliceStation = nearestStation,
                        onTriggerSos = { triggerType ->
                            emergencyOrchestrator.triggerSos(triggerType)
                        },
                        onResolveAlert = {
                            emergencyOrchestrator.resolveActiveAlert()
                        }
                    )
                }
                ScreenTab.HISTORY -> {
                    AlertHistoryScreen(
                        alerts = alerts,
                        onDeleteAlert = { alertId ->
                            coroutineScope.launch(Dispatchers.IO) {
                                database.alertDao().deleteAlert(alertId)
                            }
                        }
                    )
                }
                ScreenTab.SETTINGS -> {
                    SettingsScreen(
                        prefs = prefs,
                        contacts = contacts,
                        onAddContact = { contact ->
                            coroutineScope.launch(Dispatchers.IO) {
                                database.contactDao().insertContact(contact)
                            }
                        },
                        onDeleteContact = { contact ->
                            coroutineScope.launch(Dispatchers.IO) {
                                database.contactDao().deleteContact(contact)
                            }
                        }
                    )
                }
            }

            // 5-Second Cancellable Countdown Modal Overlay
            if (emergencyState is EmergencyUiState.Countdown) {
                val state = emergencyState as EmergencyUiState.Countdown
                CountdownOverlay(
                    secondsRemaining = state.secondsRemaining,
                    triggerType = state.triggerType,
                    onCancel = { emergencyOrchestrator.cancelSos() }
                )
            }
        }
    }
}
