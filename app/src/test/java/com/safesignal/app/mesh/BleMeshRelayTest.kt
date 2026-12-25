package com.safesignal.app.mesh

import com.google.gson.Gson
import org.junit.Assert.*
import org.junit.Test

class BleMeshRelayTest {

    private val gson = Gson()

    @Test
    fun `test BleSosPacket serialization and deserialization with multi-hop data`() {
        val originalPacket = BleSosPacket(
            alertId = "ALERT-TEST-1234",
            userName = "Trapped Citizen",
            latitude = 28.6139,
            longitude = 77.2090,
            timestamp = 1729560000000L,
            triggerType = "OFFLINE_BLE_RELAY",
            emergencyPhone = "+919876543210",
            note = "Zero-network basement SOS",
            hopCount = 0,
            maxHops = 3,
            originatorNodeId = "SafeNode-1111",
            relayPath = listOf("SafeNode-1111")
        )

        val json = gson.toJson(originalPacket)
        assertNotNull(json)
        assertTrue(json.contains("ALERT-TEST-1234"))
        assertTrue(json.contains("SafeNode-1111"))

        val deserialized = gson.fromJson(json, BleSosPacket::class.java)
        assertEquals(originalPacket.alertId, deserialized.alertId)
        assertEquals(originalPacket.userName, deserialized.userName)
        assertEquals(originalPacket.latitude, deserialized.latitude, 0.0001)
        assertEquals(originalPacket.longitude, deserialized.longitude, 0.0001)
        assertEquals(originalPacket.hopCount, deserialized.hopCount)
        assertEquals(originalPacket.maxHops, deserialized.maxHops)
        assertEquals(1, deserialized.relayPath.size)
        assertEquals("SafeNode-1111", deserialized.relayPath[0])
    }

    @Test
    fun `test multi-hop forwarding and path tracking`() {
        val initialPacket = BleSosPacket(
            alertId = "ALERT-MESH-9999",
            userName = "Pooja Sharma",
            latitude = 28.5355,
            longitude = 77.3910,
            timestamp = System.currentTimeMillis(),
            triggerType = "MANUAL_PANIC_BUTTON",
            emergencyPhone = "8176899218",
            hopCount = 0,
            maxHops = 3,
            originatorNodeId = "SafeNode-Origin",
            relayPath = listOf("SafeNode-Origin")
        )

        // Hop 1: Relayed by Node B
        val hop1Packet = initialPacket.copy(
            hopCount = initialPacket.hopCount + 1,
            relayPath = initialPacket.relayPath + "SafeNode-B",
            note = "Relayed via SafeNode-B (Hop 1/3)"
        )

        assertEquals(1, hop1Packet.hopCount)
        assertEquals(listOf("SafeNode-Origin", "SafeNode-B"), hop1Packet.relayPath)
        assertTrue(hop1Packet.hopCount < hop1Packet.maxHops)

        // Hop 2: Relayed by Node C
        val hop2Packet = hop1Packet.copy(
            hopCount = hop1Packet.hopCount + 1,
            relayPath = hop1Packet.relayPath + "SafeNode-C",
            note = "Relayed via SafeNode-C (Hop 2/3)"
        )

        assertEquals(2, hop2Packet.hopCount)
        assertEquals(listOf("SafeNode-Origin", "SafeNode-B", "SafeNode-C"), hop2Packet.relayPath)

        // Hop 3: Relayed by Node D (Reaches max hops)
        val hop3Packet = hop2Packet.copy(
            hopCount = hop2Packet.hopCount + 1,
            relayPath = hop2Packet.relayPath + "SafeNode-D",
            note = "Relayed via SafeNode-D (Hop 3/3)"
        )

        assertEquals(3, hop3Packet.hopCount)
        assertFalse(hop3Packet.hopCount < hop3Packet.maxHops)
    }

    @Test
    fun `test loop prevention duplicate filter logic`() {
        val processedIds = mutableSetOf<String>()
        val alertId = "ALERT-LOOP-001"

        // First arrival
        val shouldProcessFirst = !processedIds.contains(alertId)
        assertTrue(shouldProcessFirst)
        processedIds.add(alertId)

        // Duplicate arrival (loop back from neighbor node)
        val shouldProcessSecond = !processedIds.contains(alertId)
        assertFalse("Duplicate alert packet must be dropped to prevent broadcast storms", shouldProcessSecond)
    }

    @Test
    fun `test Store-and-Forward queue serialization`() {
        val queue = listOf(
            BleSosPacket(
                alertId = "OFFLINE-1",
                userName = "User 1",
                latitude = 28.0,
                longitude = 77.0,
                timestamp = 1000L,
                triggerType = "OFFLINE_BLE_RELAY",
                emergencyPhone = "100"
            ),
            BleSosPacket(
                alertId = "OFFLINE-2",
                userName = "User 2",
                latitude = 28.1,
                longitude = 77.1,
                timestamp = 2000L,
                triggerType = "OFFLINE_BLE_RELAY",
                emergencyPhone = "112"
            )
        )

        val json = gson.toJson(queue)
        assertNotNull(json)

        val deserializedType = object : com.google.gson.reflect.TypeToken<List<BleSosPacket>>() {}.type
        val restoredList: List<BleSosPacket> = gson.fromJson(json, deserializedType)

        assertEquals(2, restoredList.size)
        assertEquals("OFFLINE-1", restoredList[0].alertId)
        assertEquals("OFFLINE-2", restoredList[1].alertId)
    }
}
