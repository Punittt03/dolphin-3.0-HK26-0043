package com.safesignal.app.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safesignal.app.data.model.TriggerType
import com.safesignal.app.data.preferences.UserPreferences
import com.safesignal.app.ui.theme.*

private val FireOrange = Color(0xFFFF5722)
private val FireFlame = Color(0xFFFF7043)
private val FireDark = Color(0xFF1E100D)

@Composable
fun FireDashboardScreen(
    isSafeModeOn: Boolean,
    onToggleSafeMode: (Boolean) -> Unit,
    onTriggerFireEmergency: () -> Unit,
    prefs: UserPreferences
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val fireHelpline = remember { prefs.getFireHelpline() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Fire Dashboard Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🔥 Fire Emergency Portal",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FireOrange
                    )
                }
                Text(
                    text = "Automated Fire Brigade Dispatch & Escape Hub",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isSafeModeOn) FireOrange.copy(alpha = 0.2f) else CardStroke,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isSafeModeOn) FireOrange else TextMuted
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isSafeModeOn) FireOrange else TextMuted)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSafeModeOn) "FIRE SHIELD ON" else "SHIELD OFF",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSafeModeOn) FireOrange else TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Safe Mode Warning or Status Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSafeModeOn) FireDark else CardSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (isSafeModeOn) FireOrange.copy(alpha = 0.6f) else CrimsonRed,
                    RoundedCornerShape(16.dp)
                )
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
                        imageVector = if (isSafeModeOn) Icons.Default.Shield else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (isSafeModeOn) FireOrange else CrimsonRed,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isSafeModeOn) "Safe Mode is Active" else "Safe Mode is OFF",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = if (isSafeModeOn) {
                                "Automated Fire Brigade calling ($fireHelpline) & live location enabled"
                            } else {
                                "⚠️ Warning: Turn ON Safe Mode for automated fire emergency triggering!"
                            },
                            fontSize = 12.sp,
                            color = if (isSafeModeOn) TextMuted else CrimsonRed
                        )
                    }
                }

                Switch(
                    checked = isSafeModeOn,
                    onCheckedChange = onToggleSafeMode,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = FireOrange,
                        checkedTrackColor = FireOrange.copy(alpha = 0.3f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Fire Emergency Trigger Button
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = FireDark),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, FireOrange, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(FireOrange, Color(0xFFD84315)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🔥",
                        fontSize = 44.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "FIRE EMERGENCY SOS",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = FireOrange,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Calls Fire Brigade ($fireHelpline) + Broadcasts Live GPS to Contacts",
                    fontSize = 12.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (!isSafeModeOn) {
                            Toast.makeText(
                                context,
                                "⚠️ Safe Mode is OFF! Turn ON Safe Mode to activate emergency response.",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            onTriggerFireEmergency()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSafeModeOn) FireOrange else TextMuted
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSafeModeOn) "TRIGGER FIRE BRIGADE SOS" else "SAFE MODE REQUIRED TO TRIGGER",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Environmental Telemetry Monitor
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
                    Text(
                        text = "Thermal & Smoke Telemetry",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    Text(
                        text = if (isSafeModeOn) "SENSING ACTIVE" else "PAUSED (SAFE MODE OFF)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSafeModeOn) NeonGreen else CrimsonRed
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TelemetryItem(title = "Ambient Temp", value = "28.4°C", status = "Normal")
                    TelemetryItem(title = "Smoke PPM", value = "18 ppm", status = "Clear")
                    TelemetryItem(title = "CO Level", value = "2.1 ppm", status = "Safe")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Nearest Fire Brigade Stations Directory
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Nearest Fire Brigade Stations",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                Spacer(modifier = Modifier.height(12.dp))

                FireStationItem(
                    name = "Central Fire Brigade HQ",
                    phone = fireHelpline,
                    dist = "1.8 km",
                    onCall = { dialNumber(context, fireHelpline) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                FireStationItem(
                    name = "Sub-Station Hazartganj",
                    phone = "0522-2287234",
                    dist = "3.4 km",
                    onCall = { dialNumber(context, "05222287234") }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Fire Evacuation Protocol
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🚨 Fire Evacuation Protocol (R.A.C.E)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = FireOrange
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "1. Rescue: Evacuate persons in immediate danger.\n" +
                            "2. Alarm: Pull alarm & trigger SafeSignal Fire SOS.\n" +
                            "3. Confine: Close doors to slow smoke and fire spread.\n" +
                            "4. Evacuate: Crawl low under smoke and head for emergency exit.",
                    fontSize = 12.sp,
                    color = TextMuted,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun TelemetryItem(title: String, value: String, status: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, CardStroke),
        modifier = Modifier.width(100.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 11.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextWhite)
            Spacer(modifier = Modifier.height(2.dp))
            Text(status, fontSize = 10.sp, color = NeonGreen)
        }
    }
}

@Composable
private fun FireStationItem(name: String, phone: String, dist: String, onCall: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DarkBg)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
            Text("Distance: $dist • Helpline: $phone", fontSize = 11.sp, color = TextMuted)
        }

        Button(
            onClick = onCall,
            colors = ButtonDefaults.buttonColors(containerColor = FireOrange),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
            Spacer(modifier = Modifier.width(4.dp))
            Text("CALL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

private fun dialNumber(context: Context, number: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Cannot open dialer: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
