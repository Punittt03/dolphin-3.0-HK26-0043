package com.safesignal.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safesignal.app.data.model.TriggerType
import com.safesignal.app.ui.theme.AmberGold
import com.safesignal.app.ui.theme.CrimsonRed
import com.safesignal.app.ui.theme.DarkBg
import com.safesignal.app.ui.theme.NeonGreen

@Composable
fun CountdownOverlay(
    secondsRemaining: Int,
    triggerType: TriggerType,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg.copy(alpha = 0.95f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            val headerTitle = when (triggerType) {
                TriggerType.FIRE_ALERT -> "🔥 FIRE EMERGENCY"
                TriggerType.ACCIDENT_CRASH -> "🚗 ACCIDENT / CRASH"
                else -> "🚨 SOS TRIGGERED"
            }

            val themeColor = when (triggerType) {
                TriggerType.FIRE_ALERT -> Color(0xFFFF5722)
                TriggerType.ACCIDENT_CRASH -> Color(0xFFFF9800)
                else -> CrimsonRed
            }

            Text(
                text = headerTitle,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = themeColor,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            val triggerText = when (triggerType) {
                TriggerType.BUTTON -> "Triggered via Emergency Button"
                TriggerType.SHAKE -> "Triggered via Shake Gesture"
                TriggerType.VOICE_PHRASE -> "Triggered via Voice Keyword"
                TriggerType.LOW_BATTERY_AUTO -> "Triggered via Low Battery Protection"
                TriggerType.FIRE_ALERT -> "Fire Hazard Detected • Evacuate Area Immediately"
                TriggerType.ACCIDENT_CRASH -> "High-G Vehicular Impact Collision Detected"
                TriggerType.ROUTE_DEVIATION -> "Safe Walk Route Deviation Detected"
                TriggerType.UNUSUAL_STOP -> "Safe Walk In-Transit Stationary Stop Detected"
                TriggerType.OFFLINE_BLE_RELAY -> "Offline SOS Relayed via Nearby Peer"
                TriggerType.TEST_MODE -> "Test Mode Triggered"
            }

            Text(
                text = triggerText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = AmberGold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Animated Countdown Circle
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(themeColor.copy(alpha = 0.3f), Color.Transparent)
                        )
                    )
                    .border(4.dp, themeColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = secondsRemaining.toString(),
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            val dispatchDesc = when (triggerType) {
                TriggerType.FIRE_ALERT -> "Dialing Fire Brigade (101), broadcasting live GPS coordinates & dispatching SMS in $secondsRemaining seconds..."
                TriggerType.ACCIDENT_CRASH -> "Calling Ambulance / Trauma Services (108), broadcasting live GPS & medical profile in $secondsRemaining seconds..."
                else -> "Alerting Emergency Police (112), Family & starting Camera Evidence in $secondsRemaining seconds..."
            }

            Text(
                text = dispatchDesc,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Large Cancel Button
            Button(
                onClick = onCancel,
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {
                Text(
                    text = "I AM SAFE • CANCEL SOS",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBg
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "💡 You can also say \"I am safe\" to cancel",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}
