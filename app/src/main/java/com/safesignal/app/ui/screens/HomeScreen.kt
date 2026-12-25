package com.safesignal.app.ui.screens

import android.location.Location
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safesignal.app.data.model.PoliceStation
import com.safesignal.app.data.model.TriggerType
import com.safesignal.app.emergency.EmergencyUiState
import com.safesignal.app.ui.components.EmergencySosButton
import com.safesignal.app.ui.theme.*

@Composable
fun HomeScreen(
    isSafeModeOn: Boolean,
    onToggleSafeMode: (Boolean) -> Unit,
    isFireShieldOn: Boolean = false,
    isAccidentShieldOn: Boolean = false,
    emergencyState: EmergencyUiState,
    currentLocation: Location?,
    nearestPoliceStation: Pair<PoliceStation, Double>?,
    onTriggerSos: (TriggerType) -> Unit,
    onResolveAlert: () -> Unit,
    onNavigateToJourney: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val meshManager = remember { com.safesignal.app.mesh.BleMeshRelayManager.getInstance(context) }
    val meshStatus by meshManager.meshStatus.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SafeSignal",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                )
                Text(
                    text = "Active Personal Security Shield",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            // Status Indicator Pills
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isSafeModeOn) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = NeonGreen.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonGreen.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Bluetooth, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("BLE MESH", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NeonGreen)
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSafeModeOn) NeonGreen.copy(alpha = 0.15f) else CardStroke,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSafeModeOn) NeonGreen else TextMuted
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isSafeModeOn) NeonGreen else TextMuted)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSafeModeOn) "PROTECTED" else "STANDBY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSafeModeOn) NeonGreen else TextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Emergency Banner (If SOS is streaming)
        AnimatedVisibility(
            visible = emergencyState is EmergencyUiState.ActiveAlert,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            val alert = emergencyState as? EmergencyUiState.ActiveAlert
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrimsonRed.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, CrimsonRed, RoundedCornerShape(16.dp))
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = CrimsonRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LIVE SOS BROADCAST ACTIVE",
                            fontWeight = FontWeight.ExtraBold,
                            color = CrimsonRed,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Alert ID: ${alert?.alertId ?: "ACTIVE"} • Recording evidence chunks & streaming live GPS",
                        fontSize = 12.sp,
                        color = TextWhite
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onResolveAlert,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("MARK EMERGENCY AS RESOLVED", color = DarkBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Safe Mode Protection Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isSafeModeOn) Icons.Default.Shield else Icons.Default.ShieldMoon,
                        contentDescription = null,
                        tint = if (isSafeModeOn) NeonGreen else TextMuted,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Safe Mode",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = if (isSafeModeOn) "Voice trigger & shake sensors active" else "Turn ON when traveling or in danger",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }

                Switch(
                    checked = isSafeModeOn,
                    onCheckedChange = onToggleSafeMode,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NeonGreen,
                        checkedTrackColor = NeonGreen.copy(alpha = 0.3f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Center SOS Button
        EmergencySosButton(
            onClick = { onTriggerSos(TriggerType.BUTTON) }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Quick Triggers Info Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TriggerChip(icon = Icons.Default.Vibration, label = "Shake Phone (3x)")
            TriggerChip(icon = Icons.Default.Mic, label = "Say \"Help Help\"")
            TriggerChip(icon = Icons.Default.BatteryAlert, label = "Auto < 15% Bat")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dual Quick Hazard Action Cards (Fire Brigade & Accident Crash)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Fire Emergency Card
            Button(
                onClick = {
                    if (!isFireShieldOn) {
                        android.widget.Toast.makeText(
                            context,
                            "🔥 Fire Shield is OFF! Turn ON Fire Shield on the Fire tab to activate Fire Emergency response.",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    } else {
                        onTriggerSos(TriggerType.FIRE_ALERT)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E100D)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF5722)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🔥", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text("Fire Alert", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF5722))
                        Text(
                            if (isFireShieldOn) "Auto Call 101" else "Shield OFF",
                            fontSize = 10.sp,
                            color = if (isFireShieldOn) TextMuted else Color(0xFFFF5722)
                        )
                    }
                }
            }

            // Accident Emergency Card
            Button(
                onClick = {
                    if (!isAccidentShieldOn) {
                        android.widget.Toast.makeText(
                            context,
                            "🚗 Accident Shield is OFF! Turn ON Accident Shield on the Crash tab to activate Crash Emergency response.",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    } else {
                        onTriggerSos(TriggerType.ACCIDENT_CRASH)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF141923)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF9800)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🚗", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text("Crash SOS", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF9800))
                        Text(
                            if (isAccidentShieldOn) "Auto Call 108" else "Shield OFF",
                            fontSize = 10.sp,
                            color = if (isAccidentShieldOn) TextMuted else Color(0xFFFF9800)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Safe Walk & Journey Shield Quick Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
                .clickable { onNavigateToJourney() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = CircleShape,
                        color = NeonGreen.copy(alpha = 0.15f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.DirectionsWalk,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Safe Walk & Transit Shield",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = NeonGreen.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = NeonGreen,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Auto-monitors route deviation (>500m) & 3-min unusual stop in cabs/autos",
                            fontSize = 11.sp,
                            color = TextMuted,
                            lineHeight = 14.sp
                        )
                    }
                }

                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "Open Safe Walk",
                    tint = TextMuted,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Offline Nearest Police Station Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocalPolice,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Nearest Police (Offline DB)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }
                    Text(
                        text = "100% OFFLINE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NeonGreen
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (nearestPoliceStation != null) {
                    val (station, dist) = nearestPoliceStation
                    Text(
                        text = station.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Distance: ${"%.1f".format(dist)} km away • Phone: ${station.phoneNumber}",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                } else {
                    Text(
                        text = "Demo Emergency Control Center (8176899218)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite
                    )
                    Text(
                        text = "Instant 8176899218 test fallback & SMS ready",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live GPS Status Bar
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.MyLocation,
                    contentDescription = null,
                    tint = if (currentLocation != null) NeonGreen else AmberGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (currentLocation != null) "GPS Live Location Locked" else "Acquiring GPS Signal...",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite
                    )
                    Text(
                        text = if (currentLocation != null) {
                            "Lat: ${"%.4f".format(currentLocation.latitude)}, Lon: ${"%.4f".format(currentLocation.longitude)} (±${currentLocation.accuracy.toInt()}m)"
                        } else {
                            "Offline breadcrumb caching active"
                        },
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Offline Bluetooth Mesh Radar Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Bluetooth,
                            contentDescription = null,
                            tint = if (meshStatus.isAdvertising) NeonGreen else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "BLE Mesh Relay Node",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = DarkBg
                    ) {
                        Text(
                            text = meshStatus.nodeId,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonGreen,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = meshStatus.statusMessage,
                    fontSize = 11.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardStroke),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text("Peers: ", fontSize = 10.sp, color = TextMuted)
                            Text("${meshStatus.nearbyRelayPeersCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardStroke),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text("Relayed: ", fontSize = 10.sp, color = TextMuted)
                            Text("${meshStatus.packetsRelayedCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (meshStatus.packetsRelayedCount > 0) CrimsonRed else TextWhite)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardStroke),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text("Queue: ", fontSize = 10.sp, color = TextMuted)
                            Text("${meshStatus.pendingOfflinePacketsCount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (meshStatus.pendingOfflinePacketsCount > 0) AmberGold else TextWhite)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun TriggerChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardStroke)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, fontSize = 11.sp, color = TextWhite)
        }
    }
}
