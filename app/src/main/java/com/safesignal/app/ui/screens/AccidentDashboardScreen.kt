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
import com.safesignal.app.data.preferences.UserPreferences
import com.safesignal.app.ui.theme.*

private val CrashAmber = Color(0xFFFF9800)
private val CrashCyan = Color(0xFF00E5FF)
private val CrashDark = Color(0xFF141923)

@Composable
fun AccidentDashboardScreen(
    isSafeModeOn: Boolean,
    onToggleSafeMode: (Boolean) -> Unit,
    onTriggerAccidentEmergency: () -> Unit,
    prefs: UserPreferences
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val ambulanceHelpline = remember { prefs.getAmbulanceHelpline() }
    var crashDetectionEnabled by remember { mutableStateOf(prefs.isCrashDetectionEnabled()) }
    var sensitivity by remember { mutableStateOf(prefs.getCrashSensitivity()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Accident Dashboard Header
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
                        text = "🚗 Accident & Crash Portal",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CrashAmber
                    )
                }
                Text(
                    text = "High-G Impact Collision & Medical Trauma Dispatch",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isSafeModeOn) CrashAmber.copy(alpha = 0.2f) else CardStroke,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isSafeModeOn) CrashAmber else TextMuted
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
                            .background(if (isSafeModeOn) CrashAmber else TextMuted)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSafeModeOn) "CRASH MONITOR ON" else "MONITOR OFF",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSafeModeOn) CrashAmber else TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Safe Mode Warning or Status Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSafeModeOn) CrashDark else CardSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (isSafeModeOn) CrashAmber.copy(alpha = 0.6f) else CrimsonRed,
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
                        tint = if (isSafeModeOn) CrashAmber else CrimsonRed,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isSafeModeOn) "Crash Protection Active" else "Safe Mode is OFF",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = if (isSafeModeOn) {
                                "Accelerometer monitoring >${sensitivity.toInt()} m/s² impact. Auto-calling $ambulanceHelpline"
                            } else {
                                "⚠️ Warning: Turn ON Safe Mode to activate vehicular crash sensing and auto-calling!"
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
                        checkedThumbColor = CrashAmber,
                        checkedTrackColor = CrashAmber.copy(alpha = 0.3f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Accident Trigger Button
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CrashDark),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, CrashAmber, RoundedCornerShape(24.dp))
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
                            Brush.radialGradient(listOf(CrashAmber, Color(0xFFE65100)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🚗",
                        fontSize = 44.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "CRITICAL ACCIDENT SOS",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = CrashAmber,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Calls Ambulance ($ambulanceHelpline) + Sends Live GPS & Medical Profile",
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
                                "⚠️ Safe Mode is OFF! Turn ON Safe Mode to activate crash emergency response.",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            onTriggerAccidentEmergency()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSafeModeOn) CrashAmber else TextMuted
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
                        text = if (isSafeModeOn) "REPORT ACCIDENT / CALL 108" else "SAFE MODE REQUIRED TO TRIGGER",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Real-time Vehicle Impact & G-Force Monitor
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
                        text = "Telemetry & Impact Sensing",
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
                    CrashTelemetryItem(title = "G-Force", value = "1.04 G", status = "Normal")
                    CrashTelemetryItem(title = "Tilt / Roll", value = "2.8°", status = "Level")
                    CrashTelemetryItem(title = "Threshold", value = "${sensitivity.toInt()} m/s²", status = "Calibrated")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Crash Sensitivity Settings Slider
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Crash Impact Sensitivity Calibration",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Current Trigger Threshold: ${sensitivity.toInt()} m/s² (Approx ${"%.1f".format(sensitivity / 9.8f)} G)",
                    fontSize = 12.sp,
                    color = TextMuted
                )

                Slider(
                    value = sensitivity,
                    onValueChange = {
                        sensitivity = it
                        prefs.setCrashSensitivity(it)
                    },
                    valueRange = 16f..35f,
                    steps = 19,
                    colors = SliderDefaults.colors(
                        thumbColor = CrashAmber,
                        activeTrackColor = CrashAmber
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("High Sensitivity (16 m/s²)", fontSize = 10.sp, color = TextMuted)
                    Text("Low Sensitivity (35 m/s²)", fontSize = 10.sp, color = TextMuted)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Nearest Trauma Centers & Hospital Directory
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Nearest Trauma Centers & Hospitals",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                Spacer(modifier = Modifier.height(12.dp))

                TraumaCenterItem(
                    name = "King George Trauma Emergency",
                    phone = ambulanceHelpline,
                    dist = "2.1 km",
                    onCall = { dialEmergencyNumber(context, ambulanceHelpline) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                TraumaCenterItem(
                    name = "Apollo Emergency Medical Care",
                    phone = "0522-6789000",
                    dist = "3.8 km",
                    onCall = { dialEmergencyNumber(context, "05226789000") }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Emergency Medical Card Broadcast Summary
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MedicalServices, contentDescription = null, tint = CrashCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Live Medical Card Broadcast",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CrashCyan
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "When an accident SOS triggers, this data is automatically transmitted with your GPS coordinates to paramedics:",
                    fontSize = 12.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "• Blood Type: O+ Positive\n" +
                            "• Emergency Contacts: Synchronized via Room DB\n" +
                            "• Known Allergies: Penicillin (None reported)\n" +
                            "• Realtime Tracking: Direct Web Portal URL",
                    fontSize = 12.sp,
                    color = TextWhite,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun CrashTelemetryItem(title: String, value: String, status: String) {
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
private fun TraumaCenterItem(name: String, phone: String, dist: String, onCall: () -> Unit) {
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
            Text("Distance: $dist • Ambulance: $phone", fontSize = 11.sp, color = TextMuted)
        }

        Button(
            onClick = onCall,
            colors = ButtonDefaults.buttonColors(containerColor = CrashAmber),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
            Spacer(modifier = Modifier.width(4.dp))
            Text("CALL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

private fun dialEmergencyNumber(context: Context, number: String) {
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Cannot open dialer: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
