package com.safesignal.app.mesh

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.ParcelUuid
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.safesignal.app.R
import com.safesignal.app.SafeSignalApplication
import com.safesignal.app.data.model.AlertRecord
import com.safesignal.app.data.model.AlertStatus
import com.safesignal.app.data.model.TriggerType
import com.safesignal.app.data.preferences.UserPreferences
import com.safesignal.app.emergency.SmsHelper
import com.safesignal.app.ui.MainActivity
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.charset.StandardCharsets
import java.util.UUID

data class BleSosPacket(
    val alertId: String,
    val userName: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val triggerType: String,
    val emergencyPhone: String,
    val note: String = "Offline SOS relayed via peer Bluetooth mesh",
    val hopCount: Int = 0,
    val maxHops: Int = 3,
    val originatorNodeId: String = "",
    val relayPath: List<String> = emptyList()
)

data class BleMeshStatus(
    val isAdvertising: Boolean = false,
    val isScanning: Boolean = false,
    val nearbyRelayPeersCount: Int = 0,
    val packetsRelayedCount: Int = 0,
    val pendingOfflinePacketsCount: Int = 0,
    val lastRelayedAlertId: String? = null,
    val lastRelayedDetails: String? = null,
    val statusMessage: String = "BLE Mesh Standby",
    val nodeId: String = ""
)

class BleMeshRelayManager(private val context: Context) {

    private val TAG = "BleMeshRelay"
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val gson = Gson()
    private val smsHelper = SmsHelper(context)
    private val prefs = UserPreferences.getInstance(context)
    val localNodeId: String = prefs.getMeshNodeId()

    companion object {
        val SERVICE_UUID: UUID = UUID.fromString("00005AFE-0000-1000-8000-00805F9B34FB")
        val ALERT_CHAR_UUID: UUID = UUID.fromString("00005AF1-0000-1000-8000-00805F9B34FB")
        val STATUS_CHAR_UUID: UUID = UUID.fromString("00005AF2-0000-1000-8000-00805F9B34FB")

        private const val PREFS_NAME = "safesignal_mesh_storage"
        private const val KEY_PENDING_QUEUE = "key_pending_offline_packets"

        @Volatile
        private var INSTANCE: BleMeshRelayManager? = null

        fun getInstance(context: Context): BleMeshRelayManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: BleMeshRelayManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private var gattServer: BluetoothGattServer? = null
    private var advertiser: BluetoothLeAdvertiser? = null
    private var scanner: BluetoothLeScanner? = null

    private val _meshStatus = MutableStateFlow(
        BleMeshStatus(
            nodeId = localNodeId,
            pendingOfflinePacketsCount = getOfflineQueue().size
        )
    )
    val meshStatus: StateFlow<BleMeshStatus> = _meshStatus.asStateFlow()

    private val processedAlertIds = mutableSetOf<String>()
    private val contactedDeviceAddresses = mutableSetOf<String>() // prevent duplicate GATT connections to same peer
    private var pendingOutgoingPacket: BleSosPacket? = null
    private var isNetworkCallbackRegistered = false

    init {
        setupNetworkMonitoring()
    }

    private fun setupNetworkMonitoring() {
        try {
            val connectivityManager =
                context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()

            connectivityManager.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    super.onAvailable(network)
                    Log.i(TAG, "🌐 Network became available. Checking offline mesh queue for store-and-forward...")
                    flushOfflineQueue()
                }
            })
            isNetworkCallbackRegistered = true
        } catch (e: Exception) {
            Log.w(TAG, "Could not register network callback: ${e.message}")
        }
    }

    fun isNetworkAvailable(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
            val active = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(active) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            false
        }
    }

    private fun hasBluetoothPermissions(): Boolean {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.BLUETOOTH_ADMIN) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    fun startRelayServer() {
        if (!hasBluetoothPermissions()) {
            Log.w(TAG, "Bluetooth permissions not granted or BT disabled; BLE Relay Server standby.")
            _meshStatus.value = _meshStatus.value.copy(
                statusMessage = "BLE Disabled or Permissions Needed",
                isAdvertising = false
            )
            return
        }

        try {
            stopRelayServer()

            // 1. Setup GATT Server
            val callback = object : BluetoothGattServerCallback() {
                override fun onMtuChanged(device: BluetoothDevice?, mtu: Int) {
                    Log.d(TAG, "GATT Server MTU negotiated with peer ${device?.address}: $mtu")
                }

                override fun onCharacteristicWriteRequest(
                    device: BluetoothDevice?,
                    requestId: Int,
                    characteristic: BluetoothGattCharacteristic?,
                    preparedWrite: Boolean,
                    responseNeeded: Boolean,
                    offset: Int,
                    value: ByteArray?
                ) {
                    super.onCharacteristicWriteRequest(device, requestId, characteristic, preparedWrite, responseNeeded, offset, value)

                    if (responseNeeded) {
                        gattServer?.sendResponse(device, requestId, BluetoothGatt.GATT_SUCCESS, offset, value)
                    }

                    if (characteristic?.uuid == ALERT_CHAR_UUID && value != null) {
                        val json = String(value, StandardCharsets.UTF_8)
                        Log.w(TAG, "📥 BLE SOS PACKET RECEIVED FROM NEARBY PHONE: $json")
                        handleIncomingRelayPacket(json)
                    }
                }
            }

            gattServer = bluetoothManager?.openGattServer(context, callback)

            val service = BluetoothGattService(SERVICE_UUID, BluetoothGattService.SERVICE_TYPE_PRIMARY)
            val alertChar = BluetoothGattCharacteristic(
                ALERT_CHAR_UUID,
                BluetoothGattCharacteristic.PROPERTY_WRITE or BluetoothGattCharacteristic.PROPERTY_READ,
                BluetoothGattCharacteristic.PERMISSION_WRITE or BluetoothGattCharacteristic.PERMISSION_READ
            )
            val statusChar = BluetoothGattCharacteristic(
                STATUS_CHAR_UUID,
                BluetoothGattCharacteristic.PROPERTY_READ or BluetoothGattCharacteristic.PROPERTY_NOTIFY,
                BluetoothGattCharacteristic.PERMISSION_READ
            )

            service.addCharacteristic(alertChar)
            service.addCharacteristic(statusChar)
            gattServer?.addService(service)

            // 2. Start BLE Advertising
            advertiser = bluetoothAdapter?.bluetoothLeAdvertiser
            val settings = AdvertiseSettings.Builder()
                .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_BALANCED)
                .setConnectable(true)
                .setTimeout(0)
                .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
                .build()

            val data = AdvertiseData.Builder()
                .setIncludeDeviceName(false)
                .addServiceUuid(ParcelUuid(SERVICE_UUID))
                .build()

            advertiser?.startAdvertising(settings, data, advertiseCallback)

            _meshStatus.value = _meshStatus.value.copy(
                isAdvertising = true,
                statusMessage = "BLE Mesh Relay Active (Listening for distressed peers)",
                nodeId = localNodeId
            )
            Log.i(TAG, "✅ BLE Mesh Relay Server & Advertiser started on node $localNodeId.")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting BLE relay server: ${e.message}")
        }
    }

    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
            Log.d(TAG, "BLE Advertising started successfully on $localNodeId.")
        }

        override fun onStartFailure(errorCode: Int) {
            Log.e(TAG, "BLE Advertising failed: $errorCode")
            _meshStatus.value = _meshStatus.value.copy(isAdvertising = false)
        }
    }

    @SuppressLint("MissingPermission")
    fun broadcastSosPacket(packet: BleSosPacket) {
        val outgoingPacket = if (packet.originatorNodeId.isBlank()) {
            packet.copy(
                originatorNodeId = localNodeId,
                relayPath = if (packet.relayPath.isEmpty()) listOf(localNodeId) else packet.relayPath
            )
        } else {
            packet
        }

        pendingOutgoingPacket = outgoingPacket
        contactedDeviceAddresses.clear() // reset dedup set for fresh scan session
        Log.w(TAG, "🚨 Broadcasting Offline SOS Packet over BLE Mesh for alert #${outgoingPacket.alertId} (Hop ${outgoingPacket.hopCount})...")

        if (!hasBluetoothPermissions()) {
            Log.e(TAG, "Cannot broadcast BLE SOS: Bluetooth permission missing. Storing in offline queue.")
            saveToOfflineQueue(outgoingPacket)
            return
        }

        scanner = bluetoothAdapter?.bluetoothLeScanner
        val scanFilter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(SERVICE_UUID))
            .build()

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        try {
            scanner?.startScan(listOf(scanFilter), settings, scanCallback)
            _meshStatus.value = _meshStatus.value.copy(
                isScanning = true,
                statusMessage = "Scanning for nearby SafeSignal Relay nodes..."
            )

            // Auto-stop scanning after 45 seconds if no peer found (conserves battery)
            scope.launch {
                delay(45_000L)
                if (_meshStatus.value.isScanning) {
                    stopScanning()
                    // No peer found within timeout — save to offline queue for store-and-forward
                    if (contactedDeviceAddresses.isEmpty()) {
                        Log.w(TAG, "No relay peers found after 45s timeout. Saving to store-and-forward queue.")
                        saveToOfflineQueue(outgoingPacket)
                        _meshStatus.value = _meshStatus.value.copy(
                            statusMessage = "No relay peers found. SOS cached in Store-and-Forward queue."
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting BLE scan for distress relay: ${e.message}")
        }
    }

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            val device = result?.device ?: return

            // BLE advertisements repeat continuously — only contact each unique device ONCE per broadcast session
            if (contactedDeviceAddresses.contains(device.address)) return
            contactedDeviceAddresses.add(device.address)

            Log.i(TAG, "🤝 Discovered new SafeSignal Peer Relay: ${device.address}")

            _meshStatus.value = _meshStatus.value.copy(
                nearbyRelayPeersCount = contactedDeviceAddresses.size,
                statusMessage = "Found relay peer: ${device.address}. Connecting..."
            )

            val packet = pendingOutgoingPacket ?: return
            // Stop scanning once we have a valid target to connect to (saves battery)
            stopScanning()
            connectAndSendDistressPacket(device, packet)
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "BLE Scan for relay peers failed: $errorCode")
            _meshStatus.value = _meshStatus.value.copy(isScanning = false)
        }
    }

    @SuppressLint("MissingPermission")
    private fun connectAndSendDistressPacket(device: BluetoothDevice, packet: BleSosPacket) {
        device.connectGatt(context, false, object : BluetoothGattCallback() {
            override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    Log.i(TAG, "GATT connected to peer. Requesting 512 MTU...")
                    val mtuRequested = gatt?.requestMtu(512)
                    if (mtuRequested != true) {
                        gatt?.discoverServices()
                    }
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    gatt?.close()
                }
            }

            override fun onMtuChanged(gatt: BluetoothGatt?, mtu: Int, status: Int) {
                super.onMtuChanged(gatt, mtu, status)
                Log.i(TAG, "GATT MTU negotiated to $mtu. Discovering services...")
                gatt?.discoverServices()
            }

            override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    val service = gatt?.getService(SERVICE_UUID)
                    val characteristic = service?.getCharacteristic(ALERT_CHAR_UUID)
                    if (characteristic != null) {
                        val jsonBytes = gson.toJson(packet).toByteArray(StandardCharsets.UTF_8)
                        val success = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            // API 33+: use new non-deprecated write API
                            gatt?.writeCharacteristic(
                                characteristic,
                                jsonBytes,
                                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                            ) == BluetoothStatusCodes.SUCCESS
                        } else {
                            @Suppress("DEPRECATION")
                            characteristic.value = jsonBytes
                            characteristic.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                            gatt?.writeCharacteristic(characteristic) ?: false
                        }
                        Log.i(TAG, "Writing SOS packet to peer characteristic: success=$success")
                    }
                }
            }

            override fun onCharacteristicWrite(
                gatt: BluetoothGatt?,
                characteristic: BluetoothGattCharacteristic?,
                status: Int
            ) {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    Log.w(TAG, "\u2705 OFFLINE SOS PACKET TRANSFERRED OVER BLUETOOTH TO NEARBY PHONE!")
                    _meshStatus.value = _meshStatus.value.copy(
                        statusMessage = "\u2705 SOS transferred via Bluetooth! Peer node is relaying to cloud & SMS."
                    )
                } else {
                    Log.e(TAG, "GATT characteristic write FAILED with status: $status")
                    _meshStatus.value = _meshStatus.value.copy(
                        statusMessage = "BLE transfer failed (GATT status: $status). SOS cached for retry."
                    )
                    // Write failed — ensure packet is saved to offline queue
                    saveToOfflineQueue(packet)
                }
                gatt?.disconnect()
                gatt?.close()
            }
        })
    }

    fun handleIncomingRelayPacket(json: String) {
        scope.launch {
            try {
                val packet = gson.fromJson(json, BleSosPacket::class.java) ?: return@launch
                if (processedAlertIds.contains(packet.alertId)) {
                    Log.d(TAG, "Alert #${packet.alertId} already relayed by this node, dropping duplicate.")
                    return@launch
                }
                processedAlertIds.add(packet.alertId)

                val updatedRelayPath = packet.relayPath + localNodeId
                val newRelayCount = _meshStatus.value.packetsRelayedCount + 1
                val lastDetails = "${packet.userName} (Hop ${packet.hopCount} → ${packet.hopCount + 1})"

                _meshStatus.value = _meshStatus.value.copy(
                    packetsRelayedCount = newRelayCount,
                    lastRelayedAlertId = packet.alertId,
                    lastRelayedDetails = lastDetails,
                    statusMessage = "Relayed SOS for trapped peer: ${packet.userName}"
                )

                // 1. Post a high-priority Samaritan Notification
                showRelayHeadsUpNotification(packet)

                // 2. Insert into Local Room Database as an OFFLINE_BLE_RELAY record
                try {
                    val alertRecord = AlertRecord(
                        alertId = packet.alertId,
                        timestamp = packet.timestamp,
                        triggerType = TriggerType.OFFLINE_BLE_RELAY,
                        latitude = packet.latitude,
                        longitude = packet.longitude,
                        accuracy = 10f,
                        status = AlertStatus.ACTIVE_STREAMING,
                        smsSentCount = 1,
                        callPlacedTo = packet.emergencyPhone,
                        evidenceChunksRecorded = 0,
                        liveTrackingUrl = "https://safesignal-mesh.web.app/?alertId=${packet.alertId}",
                        nearestPoliceStationName = "Relayed via $localNodeId",
                        batteryPercent = 100
                    )
                    SafeSignalApplication.instance.database.alertDao().insertAlert(alertRecord)
                } catch (e: Exception) {
                    Log.w(TAG, "Could not insert relayed alert into Room: ${e.message}")
                }

                // 3. Process delivery based on Internet connectivity
                val hasInternet = isNetworkAvailable()
                if (hasInternet) {
                    dispatchToCloudAndSms(packet, updatedRelayPath)
                } else {
                    Log.w(TAG, "Device currently OFFLINE! Storing packet #${packet.alertId} in Store-and-Forward queue.")
                    saveToOfflineQueue(packet.copy(relayPath = updatedRelayPath))
                }

                // 4. Multi-hop Mesh Propagation: If not at max hops, forward to next mesh neighbor
                if (packet.hopCount < packet.maxHops) {
                    val nextHopPacket = packet.copy(
                        hopCount = packet.hopCount + 1,
                        relayPath = updatedRelayPath,
                        note = "Relayed via $localNodeId (Hop ${packet.hopCount + 1}/${packet.maxHops})"
                    )
                    Log.i(TAG, "📡 Multi-hop Mesh: Forwarding to next hop (${nextHopPacket.hopCount}/${nextHopPacket.maxHops})...")
                    delay(1500L) // brief jitter to prevent collision
                    broadcastSosPacket(nextHopPacket)
                } else {
                    Log.i(TAG, "Packet #${packet.alertId} reached maximum hops (${packet.maxHops}). Halting mesh broadcast.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to relay incoming BLE packet: ${e.message}")
            }
        }
    }

    private fun dispatchToCloudAndSms(packet: BleSosPacket, relayPath: List<String>) {
        val mapsUrl = "https://maps.google.com/?q=${packet.latitude},${packet.longitude}"
        val pathStr = relayPath.joinToString(" ➔ ")

        // 1. Relay to Firebase Cloud
        try {
            val alertData = hashMapOf(
                "alertId" to packet.alertId,
                "userName" to "${packet.userName} [OFFLINE BLE MESH]",
                "timestamp" to packet.timestamp,
                "latitude" to packet.latitude,
                "longitude" to packet.longitude,
                "status" to "RELAYED_OFFLINE_MESH",
                "hopCount" to packet.hopCount,
                "relayPath" to pathStr,
                "relayedByNode" to localNodeId,
                "note" to "Transferred via Bluetooth Mesh from a zero-connectivity zone to this relay node.",
                "mapsUrl" to mapsUrl
            )
            FirebaseDatabase.getInstance().reference
                .child("active_alerts")
                .child(packet.alertId)
                .setValue(alertData)
            Log.i(TAG, "✅ Dispatched packet #${packet.alertId} to Firebase active_alerts.")
        } catch (e: Exception) {
            Log.e(TAG, "Firebase relay error: ${e.message}")
        }

        // 2. Relay via SMS to trapped user's emergency helpline / police
        if (packet.emergencyPhone.isNotBlank()) {
            val relaySms = "🚨 [OFFLINE BLUETOOTH MESH] ${packet.userName} is trapped in a zero-network zone and triggered SOS! Forwarded by SafeSignal Node $localNodeId ($pathStr). Location: $mapsUrl | Alert ID: #${packet.alertId}"
            smsHelper.sendSms(
                recipientNumber = packet.emergencyPhone,
                message = relaySms,
                onSuccess = { Log.i(TAG, "Relay SMS dispatched to ${packet.emergencyPhone}") },
                onFailure = { Log.w(TAG, "Relay SMS failed to send") }
            )
        }
    }

    private fun showRelayHeadsUpNotification(packet: BleSosPacket) {
        try {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                packet.alertId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, SafeSignalApplication.SOS_ALERT_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("🚨 Relayed Peer Distress Call!")
                .setContentText("${packet.userName} trapped in dead-zone. Signal forwarded via Bluetooth Mesh.")
                .setStyle(
                    NotificationCompat.BigTextStyle().bigText(
                        "SafeSignal Bluetooth Mesh intercepted an offline SOS from ${packet.userName}. " +
                        "Location: ${packet.latitude}, ${packet.longitude}. Your phone successfully forwarded the alert to Emergency Cloud & SMS!"
                    )
                )
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            notificationManager.notify(packet.alertId.hashCode(), notification)
        } catch (e: Exception) {
            Log.w(TAG, "Notification warning: ${e.message}")
        }
    }

    // --- STORE AND FORWARD QUEUE (Offline Caching) ---

    @Synchronized
    fun saveToOfflineQueue(packet: BleSosPacket) {
        val currentQueue = getOfflineQueue().toMutableList()
        if (currentQueue.none { it.alertId == packet.alertId }) {
            currentQueue.add(packet)
            val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            sharedPrefs.edit().putString(KEY_PENDING_QUEUE, gson.toJson(currentQueue)).apply()
            _meshStatus.value = _meshStatus.value.copy(
                pendingOfflinePacketsCount = currentQueue.size,
                statusMessage = "Cached ${currentQueue.size} offline SOS in Store-and-Forward queue."
            )
            Log.i(TAG, "Saved packet #${packet.alertId} to offline queue. Total: ${currentQueue.size}")
        }
    }

    @Synchronized
    fun getOfflineQueue(): List<BleSosPacket> {
        val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = sharedPrefs.getString(KEY_PENDING_QUEUE, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<BleSosPacket>>() {}.type
            gson.fromJson<List<BleSosPacket>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun clearOfflineQueue() {
        val sharedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sharedPrefs.edit().remove(KEY_PENDING_QUEUE).apply()
        _meshStatus.value = _meshStatus.value.copy(pendingOfflinePacketsCount = 0)
    }

    fun flushOfflineQueue() {
        scope.launch {
            val queue = getOfflineQueue()
            if (queue.isEmpty()) return@launch

            if (!isNetworkAvailable()) {
                Log.d(TAG, "Cannot flush queue yet: Network still unavailable.")
                return@launch
            }

            Log.i(TAG, "🚀 Flushing ${queue.size} stored offline mesh packets to Cloud & SMS...")
            for (packet in queue) {
                dispatchToCloudAndSms(packet, packet.relayPath)
            }
            clearOfflineQueue()
            _meshStatus.value = _meshStatus.value.copy(
                statusMessage = "✅ Successfully flushed ${queue.size} cached distress packets to Emergency Cloud!"
            )
        }
    }

    // --- TEST SIMULATION API ---

    fun simulateDistressRelay(
        userName: String = "Pooja Sharma (Trapped in Basement)",
        emergencyPhone: String = "8176899218",
        latitude: Double = 28.6139,
        longitude: Double = 77.2090
    ): BleSosPacket {
        val testPacket = BleSosPacket(
            alertId = "SIM-BLE-" + (1000..9999).random(),
            userName = userName,
            latitude = latitude,
            longitude = longitude,
            timestamp = System.currentTimeMillis(),
            triggerType = "OFFLINE_BLE_RELAY",
            emergencyPhone = emergencyPhone,
            note = "Simulated offline distress packet from dead-zone peer",
            hopCount = 0,
            maxHops = 3,
            originatorNodeId = "PeerNode-" + (1000..9999).random(),
            relayPath = listOf("PeerNode-Orig")
        )
        val json = gson.toJson(testPacket)
        handleIncomingRelayPacket(json)
        return testPacket
    }

    @SuppressLint("MissingPermission")
    fun stopScanning() {
        try {
            scanner?.stopScan(scanCallback)
            _meshStatus.value = _meshStatus.value.copy(isScanning = false)
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping BLE scan: ${e.message}")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopRelayServer() {
        try {
            advertiser?.stopAdvertising(advertiseCallback)
            gattServer?.close()
            gattServer = null
            _meshStatus.value = _meshStatus.value.copy(isAdvertising = false)
            Log.i(TAG, "BLE Relay Server stopped.")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping BLE server: ${e.message}")
        }
    }
}
