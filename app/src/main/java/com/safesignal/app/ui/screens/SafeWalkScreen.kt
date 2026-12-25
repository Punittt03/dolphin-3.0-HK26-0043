package com.safesignal.app.ui.screens

import android.location.Location
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.safesignal.app.data.preferences.UserPreferences
import com.safesignal.app.journey.*
import com.safesignal.app.ui.theme.*

@Composable
fun SafeWalkScreen(
    currentLocation: Location?,
    journeyEngine: JourneyMonitoringEngine,
    prefs: UserPreferences,
    onTriggerEmergencySos: () -> Unit
) {
    val journeyStatus by journeyEngine.status.collectAsState()
    val scrollState = rememberScrollState()

    var customDestName by remember { mutableStateOf("") }
    var customDestAddress by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableStateOf<JourneyDestination?>(null) }

    val presetDestinations = remember(currentLocation) {
        val lat = currentLocation?.latitude ?: 28.6139
        val lon = currentLocation?.longitude ?: 77.2090
        listOf(
            JourneyDestination(
                name = "Home",
                address = "Primary Residence",
                point = GeoPoint(lat + 0.018, lon + 0.012),
                iconName = "Home"
            ),
            JourneyDestination(
                name = "Metro Station",
                address = "City Transit Hub Line 1",
                point = GeoPoint(lat - 0.015, lon + 0.008),
                iconName = "Train"
            ),
            JourneyDestination(
                name = "College / Office",
                address = "Central Tech Campus",
                point = GeoPoint(lat + 0.025, lon - 0.015),
                iconName = "Work"
            ),
            JourneyDestination(
                name = "City Mall / Market",
                address = "Commercial District",
                point = GeoPoint(lat - 0.020, lon - 0.018),
                iconName = "ShoppingBag"
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Screen Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Safe Walk & Journey Mode",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                )
                Text(
                    text = "Cab, auto & walking route deviation + stationary stop watch",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (journeyStatus.isActive) NeonGreen.copy(alpha = 0.15f) else CardStroke,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (journeyStatus.isActive) NeonGreen else TextMuted
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (journeyStatus.isActive) NeonGreen else TextMuted)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (journeyStatus.isActive) "TRACKING ON" else "STANDBY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (journeyStatus.isActive) NeonGreen else TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Anomaly Warning Banner (Route Deviation or Unusual Stop)
        AnimatedVisibility(
            visible = journeyStatus.activeAnomaly != AnomalyType.NONE && journeyStatus.activeAnomaly != AnomalyType.DESTINATION_ARRIVED,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrimsonRed.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, CrimsonRed, RoundedCornerShape(16.dp))
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = CrimsonRed,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (journeyStatus.activeAnomaly == AnomalyType.ROUTE_DEVIATION)
                                    "ROUTE DEVIATION DETECTED!"
                                else
                                    "UNUSUAL STATIONARY STOP DETECTED!",
                                color = CrimsonRed,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Auto-SOS will trigger in ${journeyStatus.secondsUntilAutoSos} seconds if not dismissed.",
                                color = TextWhite,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = journeyStatus.statusMessage,
                        color = TextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { journeyEngine.dismissActiveAnomaly() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("I AM SAFE (DISMISS)", color = DarkBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { journeyEngine.escalateImmediateSos() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("TRIGGER SOS NOW", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Active Journey HUD or Destination Setup
        if (journeyStatus.isActive) {
            // HUD when Journey is IN PROGRESS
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
                        Column {
                            Text("Destination", color = TextMuted, fontSize = 11.sp)
                            Text(
                                text = journeyStatus.destinationName,
                                color = TextWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = journeyStatus.destinationAddress,
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = "Nav",
                            tint = NeonGreen,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Progress bar
                    LinearProgressIndicator(
                        progress = { journeyStatus.progressPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = NeonGreen,
                        trackColor = DarkBg,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Metric Chips Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Metric 1: Remaining Distance
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkBg,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Remaining", color = TextMuted, fontSize = 11.sp)
                                Text(
                                    text = "${String.format("%.1f", journeyStatus.distanceRemainingKm)} km",
                                    color = TextWhite,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Metric 2: Route Deviation
                        val dev = journeyStatus.currentDeviationMeters.toInt()
                        val devColor = if (dev > prefs.getRouteDeviationThreshold()) CrimsonRed else NeonGreen
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkBg,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Route Deviation", color = TextMuted, fontSize = 11.sp)
                                Text(
                                    text = "${dev}m",
                                    color = devColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Metric 3: Movement / Stop Watch
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkBg,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Transit State", color = TextMuted, fontSize = 11.sp)
                                Text(
                                    text = if (journeyStatus.isStationary)
                                        "Stopped ${journeyStatus.stationaryDurationSeconds}s"
                                    else
                                        "Moving",
                                    color = if (journeyStatus.isStationary) Color(0xFFFFB800) else NeonGreen,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Rules Reminder
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkBg.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Thresholds: Alert if off route >${prefs.getRouteDeviationThreshold().toInt()}m or stopped >${prefs.getUnusualStopMinutes()} min.",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { journeyEngine.stopJourney() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("End Safe Walk")
                        }

                        Button(
                            onClick = { onTriggerEmergencySos() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Sos, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Instant SOS")
                        }
                    }
                }
            }
        } else {
            // Setup & Start Journey View
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Set Destination to Monitor",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Text(
                        text = "SafeSignal will compute expected route coordinates and monitor for unauthorized detours or suspicious prolonged stops.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Quick Presets:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(presetDestinations) { dest ->
                            val isSelected = selectedPreset?.name == dest.name
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) CrimsonRed.copy(alpha = 0.2f) else DarkBg,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) CrimsonRed else CardStroke
                                ),
                                modifier = Modifier.clickable {
                                    selectedPreset = dest
                                    customDestName = dest.name
                                    customDestAddress = dest.address
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when (dest.iconName) {
                                            "Home" -> Icons.Default.Home
                                            "Train" -> Icons.Default.DirectionsTransit
                                            "Work" -> Icons.Default.Work
                                            else -> Icons.Default.Place
                                        },
                                        contentDescription = null,
                                        tint = if (isSelected) CrimsonRed else TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = dest.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) TextWhite else TextMuted
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = customDestName,
                        onValueChange = { customDestName = it },
                        label = { Text("Destination Name (e.g. Hostels / Connaught Place)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = customDestAddress,
                        onValueChange = { customDestAddress = it },
                        label = { Text("Address / Landmark") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonRed,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Safety Guarantee Features list
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkBg, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text("Active Journey Shield Protections:", color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Automatic Route Deviation Alert (>500m threshold)", color = TextMuted, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Suspicious 3-Minute Stationary Stop Detection", color = TextMuted, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Auto-dispatch Emergency SOS with live route link to family", color = TextMuted, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val targetDest = selectedPreset ?: JourneyDestination(
                                name = customDestName.ifBlank { "Destination" },
                                address = customDestAddress.ifBlank { "Route In Transit" },
                                point = GeoPoint(
                                    (currentLocation?.latitude ?: 28.6139) + 0.02,
                                    (currentLocation?.longitude ?: 77.2090) + 0.015
                                )
                            )
                            journeyEngine.startJourney(targetDest, currentLocation)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = DarkBg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "START SAFE WALK JOURNEY",
                            color = DarkBg,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
