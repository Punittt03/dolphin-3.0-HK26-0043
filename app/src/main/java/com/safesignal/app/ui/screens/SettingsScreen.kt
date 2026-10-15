package com.safesignal.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.safesignal.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    contacts: List<EmergencyContact>,
    onAddContact: (EmergencyContact) -> Unit,
    onDeleteContact: (EmergencyContact) -> Unit
) {
    var showAddContactDialog by remember { mutableStateOf(false) }

    var userName by remember { mutableStateOf(prefs.getUserName()) }
    var triggerPhrase by remember { mutableStateOf(prefs.getTriggerPhrase()) }
    var cancelPhrase by remember { mutableStateOf(prefs.getCancelPhrase()) }
    var shakeEnabled by remember { mutableStateOf(prefs.isShakeDetectionEnabled()) }
    var voiceEnabled by remember { mutableStateOf(prefs.isVoiceDetectionEnabled()) }
    var lowBatteryAlertEnabled by remember { mutableStateOf(prefs.isLowBatteryAlertEnabled()) }
    var countdownSecs by remember { mutableStateOf(prefs.getCountdownSeconds()) }
    var defaultPolicePhone by remember { mutableStateOf(prefs.getDefaultPolicePhone()) }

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
                        label = { Text("Emergency / Police Helpline Number (Default)") },
                        placeholder = { Text("8176899218") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrimsonRed,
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

        // Section 3: Voice Phrase Settings (Vosk)
        item {
            SectionHeader(title = "Offline Voice Trigger (Vosk)", icon = Icons.Default.Mic)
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
                        Text("Enable Voice Keyword Trigger", color = TextWhite, fontSize = 14.sp)
                        Switch(
                            checked = voiceEnabled,
                            onCheckedChange = {
                                voiceEnabled = it
                                prefs.setVoiceDetectionEnabled(it)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = NeonGreen)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = triggerPhrase,
                        onValueChange = {
                            triggerPhrase = it
                            prefs.setTriggerPhrase(it)
                        },
                        label = { Text("Custom Trigger Phrase (e.g. \"help help\")") },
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
                        label = { Text("Cancel Phrase (e.g. \"i am safe\")") },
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
