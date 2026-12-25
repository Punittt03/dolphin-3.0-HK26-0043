package com.safesignal.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safesignal.app.data.model.EmergencyContact
import com.safesignal.app.data.preferences.UserPreferences
import com.safesignal.app.sensors.RegionalLanguageManager
import com.safesignal.app.ui.theme.*

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    contacts: List<EmergencyContact>,
    onAddContact: (EmergencyContact) -> Unit,
    onDeleteContact: (EmergencyContact) -> Unit
) {
    val context = LocalContext.current
    val meshManager = remember { com.safesignal.app.mesh.BleMeshRelayManager.getInstance(context) }
    val meshStatus by meshManager.meshStatus.collectAsState()

    var showAddContactDialog by remember { mutableStateOf(false) }

    var userName by remember { mutableStateOf(prefs.getUserName()) }
    var triggerPhrase by remember { mutableStateOf(prefs.getTriggerPhrase()) }
    var cancelPhrase by remember { mutableStateOf(prefs.getCancelPhrase()) }
    var shakeEnabled by remember { mutableStateOf(prefs.isShakeDetectionEnabled()) }
    var voiceEnabled by remember { mutableStateOf(prefs.isVoiceDetectionEnabled()) }
    var lowBatteryAlertEnabled by remember { mutableStateOf(prefs.isLowBatteryAlertEnabled()) }
    var countdownSecs by remember { mutableStateOf(prefs.getCountdownSeconds()) }
    var defaultPolicePhone by remember { mutableStateOf(prefs.getDefaultPolicePhone()) }
    var defaultFirePhone by remember { mutableStateOf(prefs.getFireHelpline()) }
    var defaultAmbulancePhone by remember { mutableStateOf(prefs.getAmbulanceHelpline()) }
    var crashDetectionEnabled by remember { mutableStateOf(prefs.isCrashDetectionEnabled()) }
    var crashSensitivity by remember { mutableStateOf(prefs.getCrashSensitivity()) }
    var selectedLangId by remember { mutableStateOf(prefs.getVoiceLanguage()) }
    var deviationThreshold by remember { mutableStateOf(prefs.getRouteDeviationThreshold()) }
    var unusualStopMinutes by remember { mutableStateOf(prefs.getUnusualStopMinutes()) }
    var bleMeshEnabled by remember { mutableStateOf(prefs.isBleMeshEnabled()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Safety Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextWhite
            )
            Text(
                text = "Configure trusted network & on-device offline triggers",
                fontSize = 12.sp,
                color = TextMuted
            )
        }

        // Section 1: User Profile & Emergency Number
        item {
            SectionHeader(title = "Profile & Emergency Number", icon = Icons.Default.Person)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = userName,
                        onValueChange = {
                            userName = it
                            prefs.setUserName(it)
                        },
                        label = { Text("Your Name (Included in SOS SMS)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = defaultPolicePhone,
                        onValueChange = {
                            defaultPolicePhone = it
                            prefs.setDefaultPolicePhone(it)
                        },
                        label = { Text("Emergency / Police Helpline Number") },
                        placeholder = { Text("112 / 8176899218") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = defaultFirePhone,
                        onValueChange = {
                            defaultFirePhone = it
                            prefs.setFireHelpline(it)
                        },
                        label = { Text("🔥 Fire Brigade Helpline (Auto-dial)") },
                        placeholder = { Text("101") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFF5722),
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = defaultAmbulancePhone,
                        onValueChange = {
                            defaultAmbulancePhone = it
                            prefs.setAmbulanceHelpline(it)
                        },
                        label = { Text("🚗 Ambulance / Trauma Center Helpline") },
                        placeholder = { Text("108") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFF9800),
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )
                }
            }
        }

        // Section 2: Trusted Family & Emergency Contacts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(title = "Trusted Contacts (${contacts.size})", icon = Icons.Default.Group)
                IconButton(
                    onClick = { showAddContactDialog = true }
                ) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Add Contact", tint = NeonGreen)
                }
            }
        }

        if (contacts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No emergency contacts added yet. Tap '+' to add family members who will receive SMS, email & live map link.",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(contacts) { contact ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CardStroke, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = contact.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                                if (contact.isPrimary) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = CrimsonRed.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "PRIMARY",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CrimsonRed,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "📞 ${contact.phoneNumber}  •  ✉️ ${contact.email}",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }

                        IconButton(onClick = { onDeleteContact(contact) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonRed)
                        }
                    }
                }
            }
        }

        // Section 3: Multi-lingual Regional Voice Phrase Settings
        item {
            SectionHeader(title = "Multi-language Voice Trigger", icon = Icons.Default.Mic)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Continuous Voice Trigger Ear", color = TextWhite, fontSize = 14.sp)
                            Text("Listens in background when Safe Mode is ON", color = TextMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = voiceEnabled,
                            onCheckedChange = {
                                voiceEnabled = it
                                prefs.setVoiceDetectionEnabled(it)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonGreen)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Regional Language Support:", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Select your regional dialect or Auto-Detect across all Indian languages", color = TextMuted, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(RegionalLanguageManager.SUPPORTED_LANGUAGES) { lang ->
                            val isSelected = selectedLangId.equals(lang.id, ignoreCase = true)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedLangId = lang.id
                                    prefs.setVoiceLanguage(lang.id)
                                },
                                label = {
                                    Text(
                                        text = "${lang.displayName} (${lang.nativeScript})",
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonRed,
                                    selectedLabelColor = TextWhite,
                                    containerColor = DarkBg,
                                    labelColor = TextMuted
                                )
                            )
                        }
                    }

                    val currentLang = remember(selectedLangId) {
                        RegionalLanguageManager.getLanguageById(selectedLangId)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Preset Quick Card
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sample: ${currentLang.sampleTriggerPhrase}",
                                    color = NeonGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                TextButton(
                                    onClick = {
                                        if (currentLang.emergencyKeywords.isNotEmpty()) {
                                            val suggested = currentLang.emergencyKeywords.first()
                                            val suggestedCancel = currentLang.cancelKeywords.firstOrNull() ?: "safe"
                                            triggerPhrase = suggested
                                            cancelPhrase = suggestedCancel
                                            prefs.setTriggerPhrase(suggested)
                                            prefs.setCancelPhrase(suggestedCancel)
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Apply Preset", fontSize = 11.sp, color = CrimsonRed, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = triggerPhrase,
                        onValueChange = {
                            triggerPhrase = it
                            prefs.setTriggerPhrase(it)
                        },
                        label = { Text("Custom Trigger Phrase (Native Script or English)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = cancelPhrase,
                        onValueChange = {
                            cancelPhrase = it
                            prefs.setCancelPhrase(it)
                        },
                        label = { Text("Cancel Phrase (e.g. \"i am safe\" or \"सुरक्षित\")") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGreen,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )
                }
            }
        }

        // Section 4: Sensor & Automation
        item {
            SectionHeader(title = "Sensors & Protection Rules", icon = Icons.Default.Security)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Shake Detection Trigger", color = TextWhite, fontSize = 14.sp)
                            Text("Rapid 3x shake triggers SOS countdown", color = TextMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = shakeEnabled,
                            onCheckedChange = {
                                shakeEnabled = it
                                prefs.setShakeDetectionEnabled(it)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonGreen)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = CardStroke)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Low Battery Auto-Alert (< 15%)", color = TextWhite, fontSize = 14.sp)
                            Text("Auto-sends last known GPS before phone dies", color = TextMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = lowBatteryAlertEnabled,
                            onCheckedChange = {
                                lowBatteryAlertEnabled = it
                                prefs.setLowBatteryAlertEnabled(it)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonGreen)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = CardStroke)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Countdown Timer: $countdownSecs sec", color = TextWhite, fontSize = 14.sp)
                        Slider(
                            value = countdownSecs.toFloat(),
                            onValueChange = {
                                countdownSecs = it.toInt()
                                prefs.setCountdownSeconds(it.toInt())
                            },
                            valueRange = 3f..10f,
                            steps = 6,
                            modifier = Modifier.width(140.dp)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = CardStroke)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🚗 Vehicular Crash Detection", color = TextWhite, fontSize = 14.sp)
                            Text("Auto-detects collision when Safe Mode is ON", color = TextMuted, fontSize = 11.sp)
                        }
                        Switch(
                            checked = crashDetectionEnabled,
                            onCheckedChange = {
                                crashDetectionEnabled = it
                                prefs.setCrashDetectionEnabled(it)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFFF9800))
                        )
                    }

                    if (crashDetectionEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Crash Impact: ${crashSensitivity.toInt()} m/s²", color = TextMuted, fontSize = 12.sp)
                            Slider(
                                value = crashSensitivity,
                                onValueChange = {
                                    crashSensitivity = it
                                    prefs.setCrashSensitivity(it)
                                },
                                valueRange = 16f..35f,
                                steps = 19,
                                modifier = Modifier.width(140.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section 5: Safe Walk / Journey Mode Settings
        item {
            SectionHeader(title = "Safe Walk / Journey Mode Rules", icon = Icons.Default.DirectionsWalk)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Route Deviation Threshold: ${deviationThreshold.toInt()} meters", color = TextWhite, fontSize = 14.sp)
                    Text("Triggers warning countdown if vehicle moves >${deviationThreshold.toInt()}m away from expected polyline.", color = TextMuted, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = deviationThreshold,
                        onValueChange = {
                            deviationThreshold = it
                            prefs.setRouteDeviationThreshold(it)
                        },
                        valueRange = 200f..1000f,
                        steps = 7,
                        colors = SliderDefaults.colors(thumbColor = NeonGreen, activeTrackColor = NeonGreen)
                    )

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = CardStroke)

                    Text("Unusual Stationary Stop: $unusualStopMinutes minutes", color = TextWhite, fontSize = 14.sp)
                    Text("Auto-alerts if phone stays stuck in one spot during transit for > $unusualStopMinutes min before destination.", color = TextMuted, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = unusualStopMinutes.toFloat(),
                        onValueChange = {
                            unusualStopMinutes = it.toInt()
                            prefs.setUnusualStopMinutes(it.toInt())
                        },
                        valueRange = 2f..6f,
                        steps = 3,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFFFB800), activeTrackColor = Color(0xFFFFB800))
                    )
                }
            }
        }

        // Section 6: Offline SOS via Bluetooth Mesh (Peer-to-Peer Relay)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(title = "Offline SOS via Bluetooth Mesh", icon = Icons.Default.Bluetooth)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (bleMeshEnabled) NeonGreen.copy(alpha = 0.15f) else CardStroke,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (bleMeshEnabled) NeonGreen.copy(alpha = 0.6f) else TextMuted)
                ) {
                    Text(
                        text = if (bleMeshEnabled) "MULTI-HOP ACTIVE" else "STANDBY",
                        color = if (bleMeshEnabled) NeonGreen else TextMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (bleMeshEnabled) NeonGreen.copy(alpha = 0.3f) else CardStroke, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header switch row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Peer Mesh Relay Node", color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = DarkBg
                                ) {
                                    Text(
                                        text = meshStatus.nodeId.ifBlank { prefs.getMeshNodeId() },
                                        color = NeonGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Zero-network failsafe: Automatically forwards distressed peers' SOS to cloud & SMS via multi-hop BLE.",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = bleMeshEnabled,
                            onCheckedChange = {
                                bleMeshEnabled = it
                                prefs.setBleMeshEnabled(it)
                                if (it) {
                                    meshManager.startRelayServer()
                                } else {
                                    meshManager.stopRelayServer()
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonGreen,
                                checkedTrackColor = NeonGreen.copy(alpha = 0.3f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Live Radar Metrics Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MeshMetricPill(
                            label = "RELAY SERVER",
                            value = if (meshStatus.isAdvertising) "ONLINE" else "STANDBY",
                            color = if (meshStatus.isAdvertising) NeonGreen else TextMuted,
                            modifier = Modifier.weight(1f)
                        )
                        MeshMetricPill(
                            label = "PEERS FOUND",
                            value = "${meshStatus.nearbyRelayPeersCount}",
                            color = if (meshStatus.nearbyRelayPeersCount > 0) NeonGreen else TextWhite,
                            modifier = Modifier.weight(1f)
                        )
                        MeshMetricPill(
                            label = "RELAYED SOS",
                            value = "${meshStatus.packetsRelayedCount}",
                            color = if (meshStatus.packetsRelayedCount > 0) CrimsonRed else TextWhite,
                            modifier = Modifier.weight(1f)
                        )
                        MeshMetricPill(
                            label = "OFFLINE QUEUE",
                            value = "${meshStatus.pendingOfflinePacketsCount}",
                            color = if (meshStatus.pendingOfflinePacketsCount > 0) AmberGold else TextWhite,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Node Live Status Banner
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Sensors,
                                contentDescription = null,
                                tint = if (bleMeshEnabled) NeonGreen else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = meshStatus.statusMessage,
                                color = if (bleMeshEnabled) TextWhite else TextMuted,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (meshStatus.lastRelayedDetails != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CrimsonRed.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🚨", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Last Relayed Signal: ${meshStatus.lastRelayedDetails}",
                                        color = CrimsonRed,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Alert ID #${meshStatus.lastRelayedAlertId} forwarded to Police Cloud & SMS",
                                        color = TextMuted,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Verification & Testing Action Buttons
                    Text(
                        text = "LIVE HACKATHON VERIFICATION & TESTING",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Button 1: Simulate Distressed Peer SOS
                        Button(
                            onClick = {
                                meshManager.simulateDistressRelay()
                                Toast.makeText(
                                    context,
                                    "🚨 Simulated Peer Distress Received! Signal relayed via Bluetooth Mesh -> Cloud & SMS.",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen.copy(alpha = 0.15f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, NeonGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Science, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Simulate Relay", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Button 2: Hardware BLE Broadcast Test
                        Button(
                            onClick = {
                                val testPacket = com.safesignal.app.mesh.BleSosPacket(
                                    alertId = "TEST-BLE-" + (1000..9999).random(),
                                    userName = prefs.getUserName(),
                                    latitude = 28.6139,
                                    longitude = 77.2090,
                                    timestamp = System.currentTimeMillis(),
                                    triggerType = "TEST_MODE",
                                    emergencyPhone = prefs.getDefaultPolicePhone(),
                                    note = "Hardware BLE broadcast test from ${meshStatus.nodeId}"
                                )
                                meshManager.broadcastSosPacket(testPacket)
                                Toast.makeText(
                                    context,
                                    "📡 Broadcasting test BLE SOS packet. Scanning for nearby Samaritan nodes...",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CardStroke),
                            border = androidx.compose.foundation.BorderStroke(1.dp, TextMuted),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Bluetooth, contentDescription = null, tint = TextWhite, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Broadcast BLE", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (meshStatus.pendingOfflinePacketsCount > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                meshManager.flushOfflineQueue()
                                Toast.makeText(context, "Flushing Store-and-Forward offline queue to Cloud...", Toast.LENGTH_SHORT).show()
                            },
                            border = androidx.compose.foundation.BorderStroke(1.dp, AmberGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Flush Offline Store-and-Forward Queue (${meshStatus.pendingOfflinePacketsCount})", color = AmberGold, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Architecture Reality Check Info Box
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkBg.copy(alpha = 0.7f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardStroke),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Hub, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Multi-Hop Mesh Architecture (Zero-Internet Failsafe)", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "• Basement / Dead Zone: Phone A broadcasts encrypted BLE SOS packets with GPS coordinates.\n" +
                                       "• Peer Relay: Phone B (nearby Samaritan with SafeSignal) catches signal via background BLE scan.\n" +
                                       "• Instant Gateway: If Phone B has signal, it dispatches emergency SMS and uploads to central Police Web Portal.\n" +
                                       "• Multi-Hop: If Phone B has no internet either, it increments hop count (max 3) and rebroadcasts over BLE until reaching an online node, caching offline via Store-and-Forward.",
                                color = TextMuted,
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // Add Contact Modal
    if (showAddContactDialog) {
        AddContactDialog(
            onDismiss = { showAddContactDialog = false },
            onSave = { contact ->
                onAddContact(contact)
                showAddContactDialog = false
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextWhite)
    }
}

@Composable
fun AddContactDialog(
    onDismiss: () -> Unit,
    onSave: (EmergencyContact) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var isPrimary by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Trusted Contact", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number (+country code)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email (for live tracking link)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPrimary, onCheckedChange = { isPrimary = it })
                    Text("Set as Primary Emergency Contact", color = TextWhite, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onSave(EmergencyContact(name = name, phoneNumber = phone, email = email, isPrimary = isPrimary))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
            ) {
                Text("SAVE CONTACT", color = DarkBg, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        },
        containerColor = CardSurface
    )
}

@Composable
private fun MeshMetricPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = DarkBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardStroke),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = color, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, color = TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

