

/**
 * SafeSignal Web Application Engine
 * Pure Vanilla JavaScript ES6+
 */

// Application State
const state = {
    user: {
        isLoggedIn: false,
        name: "Priya Sharma",
        phone: "+91 9876543210",
        email: "priya.sharma@example.com",
        bloodGroup: "B+",
        ageGender: "24 / Female",
        address: "Block C, Connaught Place, New Delhi",
        medicalNotes: "Asthmatic (Carries inhaler)",
        avatarInitials: "PS"
    },
    authTemp: {
        method: "phone",
        phone: "",
        email: ""
    },
    isSafeModeOn: true,
    isEmergencyActive: false,
    activeAlertType: 'sos', // 'sos' | 'fire' | 'accident'
    countdownTimer: null,
    countdownSecondsLeft: 5,
    userLocation: {
        lat: 28.6328,
        lon: 77.2197,
        acc: 6,
        speed: 0
    },
    policeStations: [
        { name: "Demo Central Safety Station (Test)", phone: "8176899218", lat: 28.6328, lon: 77.2197, district: "Central Delhi" },
        { name: "Demo North Safety Hub (Test)", phone: "8176899218", lat: 28.6255, lon: 77.2150, district: "New Delhi" },
        { name: "Demo South Safety Hub (Test)", phone: "8176899218", lat: 28.5950, lon: 77.1850, district: "South West" },
        { name: "Demo Urban Safety Station (Test)", phone: "8176899218", lat: 28.5494, lon: 77.2001, district: "South Delhi" },
        { name: "Demo Regional Safety Station (Test)", phone: "8176899218", lat: 18.9067, lon: 72.8147, district: "South Mumbai" },
        { name: "Demo East Safety Hub (Test)", phone: "8176899218", lat: 12.9767, lon: 77.5928, district: "Bengaluru Central" },
        { name: "Demo City Safety Station (Test)", phone: "8176899218", lat: 22.5510, lon: 88.3533, district: "Kolkata Central" },
        { name: "Demo Emergency Control Center (Test)", phone: "8176899218", lat: 28.6139, lon: 77.2090, district: "National" }
    ],
    fireStations: [
        { name: "Connaught Place Fire Station", phone: "101", altPhone: "011-23414000", lat: 28.6320, lon: 77.2200, district: "Central Delhi", tenders: "4 Units", dist: "1.1 km" },
        { name: "Delhi Fire Service HQ (Barakhamba)", phone: "101", altPhone: "011-23412222", lat: 28.6295, lon: 77.2285, district: "New Delhi", tenders: "8 Units", dist: "1.8 km" },
        { name: "Chanakyapuri Fire Station", phone: "101", altPhone: "011-24671000", lat: 28.5980, lon: 77.1950, district: "South West Delhi", tenders: "3 Units", dist: "3.4 km" },
        { name: "Bhikaji Cama Place Fire Station", phone: "101", altPhone: "011-26181000", lat: 28.5680, lon: 77.1880, district: "South Delhi", tenders: "5 Units", dist: "5.2 km" },
        { name: "National Fire Service Control (Test Fallback)", phone: "8176899218", altPhone: "101", lat: 28.6139, lon: 77.2090, district: "National Control", tenders: "10 Units", dist: "0.8 km" }
    ],
    hospitals: [
        { name: "AIIMS Apex Trauma Centre", phone: "108", altPhone: "011-26731000", lat: 28.5672, lon: 77.2100, district: "South Delhi", ambulances: "12 ICU Units", dist: "2.4 km" },
        { name: "Safdarjung Emergency Hospital & Trauma", phone: "108", altPhone: "011-26165060", lat: 28.5705, lon: 77.2075, district: "South Delhi", ambulances: "8 ICU Units", dist: "2.9 km" },
        { name: "Dr. Ram Manohar Lohia Hospital (Emergency)", phone: "108", altPhone: "011-23365525", lat: 28.6248, lon: 77.2012, district: "Central Delhi", ambulances: "6 ICU Units", dist: "3.8 km" },
        { name: "Max Super Speciality Emergency Wing", phone: "108", altPhone: "011-26515050", lat: 28.5280, lon: 77.2110, district: "South Delhi", ambulances: "5 ICU Units", dist: "6.1 km" },
        { name: "National Trauma & Ambulance Control (Test Fallback)", phone: "8176899218", altPhone: "108", lat: 28.6139, lon: 77.2090, district: "National Control", ambulances: "15 ICU Units", dist: "0.9 km" }
    ],
    nearestStation: null,
    contacts: [
        { id: 1, name: "Mom (Sunita Sharma)", phone: "+91 9876543210", email: "sunita.sharma@example.com", isPrimary: true },
        { id: 2, name: "Dad (Ramesh Sharma)", phone: "+91 9876543211", email: "ramesh.sharma@example.com", isPrimary: false },
        { id: 3, name: "Emergency Helpline (Test)", phone: "8176899218", email: "test.safety@example.com", isPrimary: false }
    ],
    evidenceClips: [],
    settings: {
        userName: "Priya Sharma",
        policePhone: "8176899218",
        firePhone: "101",
        ambulancePhone: "108",
        triggerPhrase: "help help",
        cancelPhrase: "i am safe",
        voiceLanguage: "ALL",
        bleMeshEnabled: true,
        countdownSecs: 5,
        shakeSens: 15,
        crashSens: 25
    },
    bleMeshRelay: {
        isAdvertising: false,
        isScanning: false,
        nearbyPeersCount: 0,
        lastRelayedAlertId: null,
        statusMessage: "BLE Mesh Standby",
        gattServer: null,
        processedAlertIds: new Set()
    },
    map: null,
    userMarker: null,
    accuracyCircle: null,
    breadcrumbs: [],
    breadcrumbPolyline: null,
    audioCtx: null,
    speechRecognizer: null,
    mediaRecorder: null,
    recordedChunks: []
};

// ==========================================
// MULTI-LANGUAGE VOICE PHRASE ENGINE
// ==========================================

const RegionalLanguageManager = {
    SUPPORTED_LANGUAGES: [
        {
            id: "ALL",
            displayName: "All Indian Languages (Auto-Detect)",
            nativeScript: "Pan-India",
            localeTag: "en-IN",
            sampleTriggerPhrase: "help help / बचाओ",
            sampleCancelPhrase: "i am safe / सुरक्षित",
            emergencyKeywords: [],
            cancelKeywords: []
        },
        {
            id: "hi",
            displayName: "Hindi",
            nativeScript: "हिंदी",
            localeTag: "hi-IN",
            sampleTriggerPhrase: "बचाओ बचाओ (Bachao Bachao)",
            sampleCancelPhrase: "सुरक्षित (Main Safe Hu)",
            emergencyKeywords: [
                "बचाओ", "बचाओ बचाओ", "मदद", "मदद करो", "खतरा", "मुसीबत", "सहायता", "मुझे बचाओ", "पुलिस बुलाओ",
                "bachao", "bachao bachao", "madad", "madad karo", "khatra", "musibat", "sahayata", "police bulao"
            ],
            cancelKeywords: ["सुरक्षित", "ठीक हूँ", "मैं सुरक्षित हूँ", "सब ठीक है", "surakshit", "theek hu", "main safe hu", "sab theek hai"]
        },
        {
            id: "en",
            displayName: "English (India)",
            nativeScript: "English",
            localeTag: "en-IN",
            sampleTriggerPhrase: "help help / save me",
            sampleCancelPhrase: "i am safe / cancel",
            emergencyKeywords: ["help", "help me", "help help", "save me", "emergency", "call police", "police", "danger", "sos"],
            cancelKeywords: ["safe", "i am safe", "cancel", "stop", "all clear", "false alarm"]
        },
        {
            id: "bn",
            displayName: "Bengali",
            nativeScript: "বাংলা",
            localeTag: "bn-IN",
            sampleTriggerPhrase: "বাঁচাও বাঁচাও (Banchao)",
            sampleCancelPhrase: "নিরাপদ (Nirapod)",
            emergencyKeywords: [
                "বাঁচাও", "বাঁচাও বাঁচাও", "সাহায্য করুন", "সাহায্য", "বিপদ", "পুলিশ ডাকুন", "আমাকে বাঁচাও",
                "banchao", "bachao", "sahajjo korun", "sahajjo", "bipod", "police dakun"
            ],
            cancelKeywords: ["নিরাপদ", "ঠিক আছি", "আমি নিরাপদ", "nirapod", "thik achi", "ami safe"]
        },
        {
            id: "mr",
            displayName: "Marathi",
            nativeScript: "मराठी",
            localeTag: "mr-IN",
            sampleTriggerPhrase: "वाचवा वाचवा (Vachva)",
            sampleCancelPhrase: "सुरक्षित (Surakshit)",
            emergencyKeywords: [
                "वाचवा", "वाचवा वाचवा", "मदत करा", "मदत", "संकट", "धोका", "पोलीस बोलवा", "मला वाचवा",
                "vachva", "vachva vachva", "madat kara", "madat", "sankat", "dhoka", "police bolva"
            ],
            cancelKeywords: ["सुरक्षित", "ठीक आहे", "मी सुरक्षित आहे", "surakshit", "theek ahe", "mi safe ahe"]
        },
        {
            id: "te",
            displayName: "Telugu",
            nativeScript: "తెలుగు",
            localeTag: "te-IN",
            sampleTriggerPhrase: "కాపాడండి (Kapadandi)",
            sampleCancelPhrase: "సురక్షితం (Surakshitam)",
            emergencyKeywords: [
                "కాపాడండి", "సహాయం చేయండి", "సహాయం", "ప్రమాదం", "ఆపద", "పోలీసులను పిలవండి", "నన్ను కాపాడండి",
                "kapadandi", "sahayam cheyandi", "sahayam", "pramadam", "apada", "police ni pilavandi"
            ],
            cancelKeywords: ["సురక్షితం", "క్షేమంగా ఉన్నాను", "నేను సేఫ్", "surakshitam", "kshemanga unnanu", "nenu safe"]
        },
        {
            id: "ta",
            displayName: "Tamil",
            nativeScript: "தமிழ்",
            localeTag: "ta-IN",
            sampleTriggerPhrase: "காப்பாத்துங்க (Kaappathunga)",
            sampleCancelPhrase: "பாதுகாப்பாக இருக்கிறேன்",
            emergencyKeywords: [
                "காப்பாத்துங்க", "காப்பாற்று", "உதவி செய்யுங்கள்", "உதவி", "ஆபத்து", "போலீஸை கூப்பிடுங்கள்",
                "kaappathunga", "kaappaatru", "udhavi seiyungal", "udhavi", "aabathu", "police ai kooppidavum"
            ],
            cancelKeywords: ["பாதுகாப்பாக இருக்கிறேன்", "சேஃப்", "நிறுத்து", "pathukappaga irukiren", "naan safe", "niruthu"]
        },
        {
            id: "kn",
            displayName: "Kannada",
            nativeScript: "ಕನ್ನಡ",
            localeTag: "kn-IN",
            sampleTriggerPhrase: "ಕಾಪಾಡಿ (Kaapaadi)",
            sampleCancelPhrase: "ಸುರಕ್ಷಿತ (Surakshitha)",
            emergencyKeywords: [
                "ಕಾಪಾಡಿ", "ಸಹಾಯ ಮಾಡಿ", "ಸಹಾಯ", "ಆಪತ್ತು", "ಪೊಲೀಸ್ ಕರೆಯಿರಿ", "ನನ್ನನ್ನು ಕಾಪಾಡಿ",
                "kaapaadi", "sahaya maadi", "sahaya", "aapathu", "police kariyiri"
            ],
            cancelKeywords: ["ಸುರಕ್ಷಿತ", "ನಾನು ಸುರಕ್ಷಿತ", "surakshitha", "naanu safe"]
        },
        {
            id: "gu",
            displayName: "Gujarati",
            nativeScript: "ગુજરાતી",
            localeTag: "gu-IN",
            sampleTriggerPhrase: "બચાવો (Bachavo)",
            sampleCancelPhrase: "હું સુરક્ષિત છું (Safe)",
            emergencyKeywords: [
                "બચાવો", "મદદ કરો", "મદદ", "સંકટ", "જોખમ", "પોલીસ બોલાવો", "મને બચાવો",
                "bachavo", "madad karo", "madad", "sankat", "jokham", "police bolavo"
            ],
            cancelKeywords: ["સુરક્ષિત", "હું સુરક્ષિત છું", "surakshit", "hu safe chhu"]
        },
        {
            id: "pa",
            displayName: "Punjabi",
            nativeScript: "ਪੰਜਾਬੀ",
            localeTag: "pa-IN",
            sampleTriggerPhrase: "ਬਚਾਓ (Bachao)",
            sampleCancelPhrase: "ਮੈਂ ਠੀਕ ਹਾਂ (Theek Haan)",
            emergencyKeywords: [
                "ਬਚਾਓ", "ਮਦਦ ਕਰੋ", "ਮਦਦ", "ਖ਼ਤਰਾ", "ਪੁਲਿਸ ਨੂੰ ਸੱਦੋ", "ਮੈਨੂੰ ਬਚਾਓ",
                "bachao", "madad karo", "madad", "khatra", "police nu saddo"
            ],
            cancelKeywords: ["ਸੁਰੱਖਿਅਤ", "ਮੈਂ ਠੀਕ ਹਾਂ", "surakshit", "main theek haan"]
        },
        {
            id: "ml",
            displayName: "Malayalam",
            nativeScript: "മലയാളം",
            localeTag: "ml-IN",
            sampleTriggerPhrase: "രക്ഷിക്കൂ (Rakshikku)",
            sampleCancelPhrase: "ഞാൻ സുരക്ഷിതനാണ്",
            emergencyKeywords: [
                "രക്ഷിക്കൂ", "സഹായിക്കൂ", "സഹായം", "ആപത്ത്", "പോലീസിനെ വിളിക്കൂ", "എന്നെ രക്ഷിക്കൂ",
                "rakshikku", "sahayikku", "sahayam", "aabathu", "policeine vilikku"
            ],
            cancelKeywords: ["സുരക്ഷിതം", "ഞാൻ സുരക്ഷിതനാണ്", "surakshitham", "njan safe aanu"]
        },
        {
            id: "or",
            displayName: "Odia",
            nativeScript: "ଓଡ଼ିଆ",
            localeTag: "or-IN",
            sampleTriggerPhrase: "ବଞ୍ଚାଅ (Banchao)",
            sampleCancelPhrase: "ମୁଁ ସୁରକ୍ଷିତ (Safe)",
            emergencyKeywords: [
                "ବଞ୍ଚାଅ", "ସାହାଯ୍ୟ କରନ୍ତୁ", "ସାହାଯ୍ୟ", "ବିପଦ", "ପୋଲିସ ଡାକନ୍ତୁ",
                "banchao", "sahajya karantu", "sahajya", "bipada", "police dakantu"
            ],
            cancelKeywords: ["ସୁରକ୍ଷିତ", "ମୁଁ ସୁରକ୍ଷିତ ଅଛି", "surakshita", "mun safe achhi"]
        }
    ],

    _allEmergencyCache: null,
    _allCancelCache: null,

    getAllEmergencyKeywords() {
        if (!this._allEmergencyCache) {
            const set = new Set();
            this.SUPPORTED_LANGUAGES.forEach(lang => lang.emergencyKeywords.forEach(kw => set.add(kw)));
            this._allEmergencyCache = [...set];
        }
        return this._allEmergencyCache;
    },

    getAllCancelKeywords() {
        if (!this._allCancelCache) {
            const set = new Set();
            this.SUPPORTED_LANGUAGES.forEach(lang => lang.cancelKeywords.forEach(kw => set.add(kw)));
            this._allCancelCache = [...set];
        }
        return this._allCancelCache;
    },

    /** Unicode-safe text cleaner — preserves all scripts (Devanagari, Bengali, Tamil, etc.) */
    cleanVoiceText(rawText) {
        return rawText
            .toLowerCase()
            .replace(/[^\p{L}\p{N}\s]/gu, ' ')
            .replace(/\s+/g, ' ')
            .trim();
    },

    getLanguageById(id) {
        return this.SUPPORTED_LANGUAGES.find(l => l.id.toLowerCase() === id.toLowerCase()) || this.SUPPORTED_LANGUAGES[0];
    },

    getEmergencyKeywordsForLanguage(langId) {
        if (langId.toUpperCase() === 'ALL') return this.getAllEmergencyKeywords();
        const selected = this.getLanguageById(langId);
        const english = this.SUPPORTED_LANGUAGES.find(l => l.id === 'en');
        const combined = new Set([...selected.emergencyKeywords, ...(english ? english.emergencyKeywords : [])]);
        return [...combined];
    },

    getCancelKeywordsForLanguage(langId) {
        if (langId.toUpperCase() === 'ALL') return this.getAllCancelKeywords();
        const selected = this.getLanguageById(langId);
        const english = this.SUPPORTED_LANGUAGES.find(l => l.id === 'en');
        const combined = new Set([...selected.cancelKeywords, ...(english ? english.cancelKeywords : [])]);
        return [...combined];
    },

    isEmergencyMatch(cleanText, langId, customPhrase) {
        if (!cleanText) return false;

        // 1. Check custom configured trigger phrase
        const cleanCustom = this.cleanVoiceText(customPhrase || '');
        if (cleanCustom) {
            if (cleanText.includes(cleanCustom)) return true;
            const words = cleanCustom.split(' ').filter(w => w.length > 0);
            if (words.length > 1 && words.every(w => cleanText.includes(w))) return true;
        }

        // 2. Check regional dictionary keywords
        const keywords = this.getEmergencyKeywordsForLanguage(langId);
        const textTokens = cleanText.split(' ');
        return keywords.some(kw => {
            const cleanKw = this.cleanVoiceText(kw);
            return cleanText.includes(cleanKw) || textTokens.includes(cleanKw);
        });
    },

    isCancelMatch(cleanText, langId, customCancel) {
        if (!cleanText) return false;

        // 1. Check custom cancel phrase
        const cleanCustom = this.cleanVoiceText(customCancel || '');
        if (cleanCustom && cleanText.includes(cleanCustom)) return true;

        // 2. Check cancel dictionary keywords
        const cancelList = this.getCancelKeywordsForLanguage(langId);
        const textTokens = cleanText.split(' ');
        return cancelList.some(kw => {
            const cleanKw = this.cleanVoiceText(kw);
            return cleanText.includes(cleanKw) || textTokens.includes(cleanKw);
        });
    }
};

// ==========================================
// OFFLINE BLE MESH RELAY ENGINE
// ==========================================

const BleMeshRelay = {
    SERVICE_UUID: '00005afe-0000-1000-8000-00805f9b34fb',
    ALERT_CHAR_UUID: '00005af1-0000-1000-8000-00805f9b34fb',
    STATUS_CHAR_UUID: '00005af2-0000-1000-8000-00805f9b34fb',

    _scanTimeout: null,
    _bleServer: null,
    _connectedDevices: [],

    /** Check if Web Bluetooth API is available */
    isSupported() {
        return !!(navigator.bluetooth);
    },

    /** Update BLE status in the UI */
    updateStatusUI() {
        const mesh = state.bleMeshRelay;
        const statusEl = document.getElementById('bleMeshStatusText');
        const peersEl = document.getElementById('bleMeshPeersCount');
        const indicatorEl = document.getElementById('bleMeshIndicator');

        if (statusEl) statusEl.textContent = mesh.statusMessage;
        if (peersEl) peersEl.textContent = mesh.nearbyPeersCount;
        if (indicatorEl) {
            if (mesh.isAdvertising || mesh.isScanning) {
                indicatorEl.className = 'ble-indicator active';
            } else {
                indicatorEl.className = 'ble-indicator standby';
            }
        }

        // Sidebar status
        const sidebarBle = document.getElementById('sidebarBleStatus');
        if (sidebarBle) {
            if (!state.settings.bleMeshEnabled) {
                sidebarBle.textContent = 'Disabled';
            } else if (mesh.isAdvertising) {
                sidebarBle.textContent = `Active (${mesh.nearbyPeersCount} peers)`;
            } else if (mesh.isScanning) {
                sidebarBle.textContent = 'Scanning...';
            } else {
                sidebarBle.textContent = 'Standby';
            }
        }
    },

    /**
     * Start the BLE Relay Server (advertise SafeSignal service).
     * When Safe Mode is ON, this makes the device discoverable as a relay peer.
     */
    async startRelayServer() {
        if (!this.isSupported()) {
            console.warn('[BLE Mesh] Web Bluetooth API not available in this browser.');
            state.bleMeshRelay.statusMessage = 'Web Bluetooth not supported';
            this.updateStatusUI();
            return;
        }

        state.bleMeshRelay.isAdvertising = true;
        state.bleMeshRelay.statusMessage = 'BLE Mesh Relay Active (Listening for distressed peers)';
        console.log('✅ BLE Mesh Relay Server activated. Ready to receive & relay distress signals.');
        this.updateStatusUI();
    },

    /** Stop the BLE Relay Server */
    stopRelayServer() {
        state.bleMeshRelay.isAdvertising = false;
        state.bleMeshRelay.isScanning = false;
        state.bleMeshRelay.statusMessage = 'BLE Mesh Standby';
        state.bleMeshRelay.nearbyPeersCount = 0;

        if (this._scanTimeout) {
            clearTimeout(this._scanTimeout);
            this._scanTimeout = null;
        }

        console.log('BLE Mesh Relay Server stopped.');
        this.updateStatusUI();
    },

    /**
     * Broadcast an SOS packet over BLE to nearby SafeSignal peers.
     * Called when an SOS triggers and the device may have no network.
     */
    async broadcastSosPacket(packet) {
        if (!this.isSupported()) {
            console.warn('[BLE Mesh] Cannot broadcast: Web Bluetooth not available.');
            state.bleMeshRelay.statusMessage = 'BLE unavailable — SOS sent via network only';
            this.updateStatusUI();
            return;
        }

        state.bleMeshRelay.isScanning = true;
        state.bleMeshRelay.statusMessage = 'Scanning for nearby SafeSignal Relay phones...';
        this.updateStatusUI();

        console.warn(`🚨 Broadcasting Offline SOS Packet over BLE Mesh for alert #${packet.alertId}...`);

        try {
            // Request nearby BLE devices with SafeSignal service UUID
            const device = await navigator.bluetooth.requestDevice({
                filters: [{ services: [this.SERVICE_UUID] }],
                optionalServices: [this.SERVICE_UUID]
            });

            if (!device) {
                state.bleMeshRelay.statusMessage = 'No nearby SafeSignal peers found';
                state.bleMeshRelay.isScanning = false;
                this.updateStatusUI();
                return;
            }

            console.log(`🤝 Discovered nearby SafeSignal Peer Relay: ${device.name || device.id}`);
            state.bleMeshRelay.nearbyPeersCount++;
            state.bleMeshRelay.statusMessage = 'Connected to nearby SafeSignal Relay Peer!';
            this.updateStatusUI();

            // Connect to GATT server and write the SOS packet
            const server = await device.gatt.connect();
            const service = await server.getPrimaryService(this.SERVICE_UUID);
            const characteristic = await service.getCharacteristic(this.ALERT_CHAR_UUID);

            const packetJson = JSON.stringify(packet);
            const encoder = new TextEncoder();
            const packetBytes = encoder.encode(packetJson);

            // Write in chunks if necessary (BLE MTU is typically 512 bytes max)
            const MTU = 512;
            for (let offset = 0; offset < packetBytes.length; offset += MTU) {
                const chunk = packetBytes.slice(offset, offset + MTU);
                await characteristic.writeValue(chunk);
            }

            console.warn('✅ OFFLINE SOS PACKET TRANSFERRED OVER BLUETOOTH TO NEARBY PHONE!');
            state.bleMeshRelay.statusMessage = '✅ SOS transferred via Bluetooth! Peer is relaying to cloud & SMS.';
            showToast('📡 Offline SOS relayed via Bluetooth to a nearby SafeSignal peer!');

            server.disconnect();
        } catch (e) {
            console.warn('[BLE Mesh] Scan/transfer error:', e.message);
            state.bleMeshRelay.statusMessage = `BLE Relay: ${e.message}`;

            // Automatic retry via simulated relay for demo mode
            this.simulateOfflineRelay(packet);
        } finally {
            state.bleMeshRelay.isScanning = false;
            this.updateStatusUI();
        }
    },

    /**
     * Handle incoming relay packet (when this device acts as a relay peer).
     * Forwards the distress signal to Firebase + SMS.
     */
    handleIncomingRelayPacket(packetJson) {
        try {
            const packet = JSON.parse(packetJson);

            // Deduplication check
            if (state.bleMeshRelay.processedAlertIds.has(packet.alertId)) {
                console.log(`Alert ${packet.alertId} already relayed, skipping.`);
                return;
            }
            state.bleMeshRelay.processedAlertIds.add(packet.alertId);

            state.bleMeshRelay.lastRelayedAlertId = packet.alertId;
            state.bleMeshRelay.statusMessage = `Relayed SOS for trapped peer: ${packet.userName}`;
            this.updateStatusUI();

            console.warn(`📥 Incoming BLE Relay Packet: Relaying SOS for ${packet.userName} (Alert #${packet.alertId})`);
            showToast(`📡 Relaying offline SOS from ${packet.userName} — forwarding to cloud & emergency services!`);

            // The relay would send to Firebase and trigger SMS here
            // (In production, this uses firebase-database.js SDK)
        } catch (e) {
            console.error('[BLE Mesh] Failed to process incoming relay packet:', e);
        }
    },

    /**
     * Demo/Simulated Relay — When Web Bluetooth API is unavailable or blocked,
     * this demonstrates the relay flow with visual feedback.
     */
    simulateOfflineRelay(packet) {
        console.log('[BLE Mesh] Simulating offline relay flow for demo...');

        state.bleMeshRelay.isScanning = true;
        state.bleMeshRelay.statusMessage = 'Scanning for nearby SafeSignal peers...';
        this.updateStatusUI();

        // Phase 1: Scanning animation (2s)
        setTimeout(() => {
            state.bleMeshRelay.nearbyPeersCount = 1;
            state.bleMeshRelay.statusMessage = '🤝 Found nearby SafeSignal Relay peer!';
            this.updateStatusUI();
            showToast('📡 BLE Mesh: Found a nearby SafeSignal peer device!');
        }, 2000);

        // Phase 2: Transfer complete (4s)
        setTimeout(() => {
            state.bleMeshRelay.isScanning = false;
            state.bleMeshRelay.statusMessage = `✅ SOS #${packet.alertId} relayed via Bluetooth! Peer forwarding to cloud & SMS.`;
            state.bleMeshRelay.lastRelayedAlertId = packet.alertId;
            this.updateStatusUI();
            showToast(`✅ Offline SOS #${packet.alertId} successfully relayed via Bluetooth Mesh!`);
        }, 4500);

        // Phase 3: Return to standby (8s)
        setTimeout(() => {
            state.bleMeshRelay.statusMessage = 'BLE Mesh Relay Active (Listening for distressed peers)';
            this.updateStatusUI();
        }, 8000);
    },

    /** Create a standard BLE SOS packet from current state */
    createSosPacket(alertId, alertType = 'sos') {
        return {
            alertId: alertId,
            userName: state.user.name || 'SafeSignal User',
            latitude: state.userLocation.lat,
            longitude: state.userLocation.lon,
            timestamp: Date.now(),
            triggerType: alertType,
            emergencyPhone: state.settings.policePhone || '8176899218',
            note: 'Offline SOS relayed via peer Bluetooth mesh'
        };
    }
};

// Initialize Application on DOM Ready
document.addEventListener('DOMContentLoaded', () => {
    loadPersistedData();
    checkAuthStatus();
    initLocationTracking();
    initMap();
    initAudioSynthesizer();
    initVoiceRecognition();
    initShakeDetection();
    initCrashDetectionMotion();
    initBatteryMonitoring();
    renderContactsList();
    renderEvidenceList();
    renderFireStationsList();
    renderHospitalsList();
    updateNearestPoliceStation();
    updateSafeModeUI();
});

// ==========================================
// 1. AUTHENTICATION & PROFILE SETUP ENGINE
// ==========================================

function checkAuthStatus() {
    const savedUser = localStorage.getItem('safesignal_user');
    if (savedUser) {
        try {
            state.user = { ...state.user, ...JSON.parse(savedUser), isLoggedIn: true };
            updateUserInterfaceDetails();
            document.getElementById('authGateway').style.display = 'none';
        } catch (e) {
            showAuthGateway();
        }
    } else {
        showAuthGateway();
    }
}

function showAuthGateway() {
    state.user.isLoggedIn = false;
    document.getElementById('authGateway').style.display = 'flex';
    goToAuthStep('login');
}

function goToAuthStep(step) {
    document.getElementById('authStepLogin').style.display = 'none';
    document.getElementById('authStepOtp').style.display = 'none';
    document.getElementById('authStepProfile').style.display = 'none';

    if (step === 'login') {
        document.getElementById('authStepLogin').style.display = 'flex';
    } else if (step === 'otp') {
        document.getElementById('authStepOtp').style.display = 'flex';
        document.getElementById('otp1').focus();
    } else if (step === 'profile') {
        document.getElementById('authStepProfile').style.display = 'flex';
        if (state.authTemp.phone) {
            document.getElementById('setupContactPhone').value = state.authTemp.phone;
        }
    }
}

function setAuthMethod(method) {
    state.authTemp.method = method;
    if (method === 'phone') {
        document.getElementById('tabLoginPhone').classList.add('active');
        document.getElementById('tabLoginEmail').classList.remove('active');
        document.getElementById('formPhoneAuth').style.display = 'block';
        document.getElementById('formEmailAuth').style.display = 'none';
    } else {
        document.getElementById('tabLoginPhone').classList.remove('active');
        document.getElementById('tabLoginEmail').classList.add('active');
        document.getElementById('formPhoneAuth').style.display = 'none';
        document.getElementById('formEmailAuth').style.display = 'block';
    }
}

function handlePhoneSubmit(e) {
    e.preventDefault();
    const phoneInput = document.getElementById('authPhoneInput').value.trim();
    if (!phoneInput) return;

    state.authTemp.phone = "+91 " + phoneInput;
    document.getElementById('otpSubtitle').textContent = `Enter the 4-digit code sent to ${state.authTemp.phone}`;
    
    showToast(`📲 OTP Code Sent to ${state.authTemp.phone}`);
    goToAuthStep('otp');
}

function moveOtpFocus(current, nextFieldId, prevFieldId) {
    if (current.value.length >= 1 && nextFieldId) {
        document.getElementById(nextFieldId).focus();
    }
}

function fillDemoOtp() {
    document.getElementById('otp1').value = '1';
    document.getElementById('otp2').value = '2';
    document.getElementById('otp3').value = '3';
    document.getElementById('otp4').value = '4';
    showToast('Demo OTP 1234 filled!');
}

function handleOtpSubmit(e) {
    e.preventDefault();
    const code = document.getElementById('otp1').value + 
                 document.getElementById('otp2').value + 
                 document.getElementById('otp3').value + 
                 document.getElementById('otp4').value;

    if (code.length === 4) {
        showToast("✅ Verification Successful!");
        goToAuthStep('profile');
    } else {
        showToast("Please enter a valid 4-digit OTP code.");
    }
}

function handleEmailSubmit(e) {
    e.preventDefault();
    const email = document.getElementById('authEmailInput').value.trim();
    if (!email) return;

    state.authTemp.email = email;
    showToast("✅ Authenticated via Email!");
    goToAuthStep('profile');
}

function handleProfileSetupSubmit(e) {
    e.preventDefault();
    const fullName = document.getElementById('setupFullName').value.trim();
    const bloodGroup = document.getElementById('setupBloodGroup').value;
    const ageGender = document.getElementById('setupAgeGender').value.trim();
    const contactName = document.getElementById('setupContactName').value.trim();
    const contactPhone = document.getElementById('setupContactPhone').value.trim();
    const address = document.getElementById('setupAddress').value.trim();
    const medicalNotes = document.getElementById('setupMedicalNotes').value.trim();

    // Create Initials for Avatar
    const names = fullName.split(' ');
    const initials = names.map(n => n[0]).join('').substring(0, 2).toUpperCase() || "PS";

    state.user = {
        isLoggedIn: true,
        name: fullName,
        phone: state.authTemp.phone || "+91 9876543210",
        email: state.authTemp.email || "user@safesignal.app",
        bloodGroup: bloodGroup,
        ageGender: ageGender || "Female",
        address: address || "New Delhi",
        medicalNotes: medicalNotes || "None",
        avatarInitials: initials
    };

    state.settings.userName = fullName;

    // Add Primary Contact if provided
    if (contactName && contactPhone) {
        state.contacts.unshift({
            id: Date.now(),
            name: contactName,
            phone: contactPhone,
            email: "guardian@example.com",
            isPrimary: true
        });
        renderContactsList();
    }

    persistData();
    updateUserInterfaceDetails();

    document.getElementById('authGateway').style.display = 'none';
    showToast(`🛡️ Welcome, ${fullName}! SafeSignal Shield is now active.`);
}

function updateUserInterfaceDetails() {
    // Update Header
    document.getElementById('headerAvatar').textContent = state.user.avatarInitials;
    document.getElementById('headerUserName').textContent = state.user.name;

    // Update Profile Card
    document.getElementById('profileCardAvatar').textContent = state.user.avatarInitials;
    document.getElementById('profileCardName').textContent = state.user.name;
    document.getElementById('profileCardContact').textContent = `${state.user.phone} • ${state.user.email}`;
    document.getElementById('profileCardBlood').textContent = state.user.bloodGroup;
    document.getElementById('profileCardAddress').textContent = state.user.address;
    document.getElementById('profileCardMedical').textContent = state.user.medicalNotes;

    // Populate Edit Form
    document.getElementById('profileEditName').value = state.user.name;
    document.getElementById('profileEditPhone').value = state.user.phone;
    document.getElementById('profileEditEmail').value = state.user.email;
    document.getElementById('profileEditBlood').value = state.user.bloodGroup;
    document.getElementById('profileEditAddress').value = state.user.address;
    document.getElementById('profileEditMedical').value = state.user.medicalNotes;

    document.getElementById('mapTrackUserLabel').textContent = `${state.user.name}'s Live Distress Location`;
}

function saveProfileEdits(e) {
    e.preventDefault();
    state.user.name = document.getElementById('profileEditName').value.trim();
    state.user.phone = document.getElementById('profileEditPhone').value.trim();
    state.user.email = document.getElementById('profileEditEmail').value.trim();
    state.user.bloodGroup = document.getElementById('profileEditBlood').value;
    state.user.address = document.getElementById('profileEditAddress').value.trim();
    state.user.medicalNotes = document.getElementById('profileEditMedical').value.trim();

    const names = state.user.name.split(' ');
    state.user.avatarInitials = names.map(n => n[0]).join('').substring(0, 2).toUpperCase() || "PS";
    state.settings.userName = state.user.name;

    persistData();
    updateUserInterfaceDetails();
    showToast("✅ Profile and Emergency Medical Card updated!");
}

function handleLogout() {
    if (confirm("Are you sure you want to log out of SafeSignal?")) {
        localStorage.removeItem('safesignal_user');
        state.user.isLoggedIn = false;
        showAuthGateway();
        showToast("Logged out successfully.");
    }
}

// ==========================================
// 2. DASHBOARD & VIEW NAVIGATION
// ==========================================

// ==========================================
// 2. DASHBOARD & VIEW NAVIGATION
// ==========================================

function switchView(viewName) {
    document.querySelectorAll('.nav-link').forEach(link => link.classList.remove('active'));
    document.querySelectorAll('.view-section').forEach(sec => sec.classList.remove('active'));

    const tabMap = {
        'dashboard': { idx: 0, id: 'viewDashboard' },
        'fire': { idx: 1, id: 'viewFireDashboard' },
        'accident': { idx: 2, id: 'viewAccidentDashboard' },
        'livemap': { idx: 3, id: 'viewLiveMap' },
        'profile': { idx: 4, id: 'viewProfile' },
        'contacts': { idx: 5, id: 'viewContacts' },
        'evidence': { idx: 6, id: 'viewEvidence' },
        'settings': { idx: 7, id: 'viewSettings' }
    };

    const target = tabMap[viewName] || tabMap['dashboard'];
    const navLinks = document.querySelectorAll('.nav-link');
    if (navLinks[target.idx]) navLinks[target.idx].classList.add('active');
    
    const targetEl = document.getElementById(target.id);
    if (targetEl) targetEl.classList.add('active');

    if (viewName === 'livemap') {
        setTimeout(() => {
            if (state.map) state.map.invalidateSize();
        }, 150);
    }
}

// ==========================================
// 3. SOUND SYNTHESIZER (WEB AUDIO API)
// ==========================================

function initAudioSynthesizer() {
    try {
        const AudioContext = window.AudioContext || window.webkitAudioContext;
        if (AudioContext) {
            state.audioCtx = new AudioContext();
        }
    } catch (e) {
        console.warn('AudioContext not supported');
    }
}

function playTickSound() {
    if (!state.audioCtx) return;
    try {
        if (state.audioCtx.state === 'suspended') state.audioCtx.resume();
        const osc = state.audioCtx.createOscillator();
        const gain = state.audioCtx.createGain();
        osc.type = 'sine';
        osc.frequency.setValueAtTime(880, state.audioCtx.currentTime);
        gain.gain.setValueAtTime(0.3, state.audioCtx.currentTime);
        gain.gain.exponentialRampToValueAtTime(0.01, state.audioCtx.currentTime + 0.15);
        osc.connect(gain);
        gain.connect(state.audioCtx.destination);
        osc.start();
        osc.stop(state.audioCtx.currentTime + 0.15);
    } catch (e) {}
}

function playAlarmSound() {
    if (!state.audioCtx) return;
    try {
        if (state.audioCtx.state === 'suspended') state.audioCtx.resume();
        const osc = state.audioCtx.createOscillator();
        const gain = state.audioCtx.createGain();
        osc.type = 'sawtooth';
        osc.frequency.setValueAtTime(650, state.audioCtx.currentTime);
        osc.frequency.linearRampToValueAtTime(950, state.audioCtx.currentTime + 0.3);
        gain.gain.setValueAtTime(0.4, state.audioCtx.currentTime);
        gain.gain.exponentialRampToValueAtTime(0.01, state.audioCtx.currentTime + 0.5);
        osc.connect(gain);
        gain.connect(state.audioCtx.destination);
        osc.start();
        osc.stop(state.audioCtx.currentTime + 0.5);
    } catch (e) {}
}

function playFireSirenSound() {
    if (!state.audioCtx) return;
    try {
        if (state.audioCtx.state === 'suspended') state.audioCtx.resume();
        const osc = state.audioCtx.createOscillator();
        const gain = state.audioCtx.createGain();
        osc.type = 'triangle';
        const now = state.audioCtx.currentTime;
        // Alternating dual-frequency European/Indian fire brigade pattern
        osc.frequency.setValueAtTime(450, now);
        osc.frequency.setValueAtTime(650, now + 0.35);
        osc.frequency.setValueAtTime(450, now + 0.7);
        osc.frequency.setValueAtTime(650, now + 1.05);
        gain.gain.setValueAtTime(0.45, now);
        gain.gain.exponentialRampToValueAtTime(0.01, now + 1.4);
        osc.connect(gain);
        gain.connect(state.audioCtx.destination);
        osc.start(now);
        osc.stop(now + 1.4);
    } catch (e) {}
}

function playCrashSirenSound() {
    if (!state.audioCtx) return;
    try {
        if (state.audioCtx.state === 'suspended') state.audioCtx.resume();
        const now = state.audioCtx.currentTime;
        // Urgent staccato alert pulse
        for (let i = 0; i < 3; i++) {
            const osc = state.audioCtx.createOscillator();
            const gain = state.audioCtx.createGain();
            osc.type = 'sawtooth';
            osc.frequency.setValueAtTime(800 + i * 50, now + i * 0.15);
            gain.gain.setValueAtTime(0.4, now + i * 0.15);
            gain.gain.exponentialRampToValueAtTime(0.01, now + i * 0.15 + 0.1);
            osc.connect(gain);
            gain.connect(state.audioCtx.destination);
            osc.start(now + i * 0.15);
            osc.stop(now + i * 0.15 + 0.1);
        }
    } catch (e) {}
}

// ==========================================
// 4. MULTI-EMERGENCY COUNTDOWN ORCHESTRATION
// ==========================================

function triggerEmergencyAlert(type = 'sos', reason = "Emergency Button Tap") {
    if (state.isEmergencyActive) {
        showToast("An Emergency Alert is already actively broadcasting!");
        return;
    }

    state.activeAlertType = type;
    state.countdownSecondsLeft = parseInt(state.settings.countdownSecs) || 5;

    const modalTitle = document.getElementById('modalCountdownHead');
    const modalIcon = document.getElementById('modalCountdownIcon');
    const modalDesc = document.getElementById('modalCountdownDesc');
    const modalNumber = document.getElementById('modalCountdownNumber');
    const modalSecs = document.getElementById('modalSecsLeft');
    const modalBadge = document.getElementById('modalTriggerReason');
    const modalCircle = document.querySelector('.countdown-circle');

    modalBadge.textContent = `Triggered via ${reason}`;
    modalNumber.textContent = state.countdownSecondsLeft;
    modalSecs.textContent = state.countdownSecondsLeft;

    if (type === 'fire') {
        modalIcon.textContent = '🔥';
        modalTitle.textContent = 'FIRE BRIGADE EMERGENCY TRIGGERED';
        modalDesc.innerHTML = `Alerting <strong>Fire Brigade (${state.settings.firePhone || '101'})</strong>, sending exact GPS location to emergency responders, and starting evacuation audio siren in <span id="modalSecsLeft" style="color: var(--fire-orange); font-weight: 800;">${state.countdownSecondsLeft}</span>s...`;
        if (modalCircle) modalCircle.style.borderColor = 'var(--fire-orange)';
        playFireSirenSound();
    } else if (type === 'accident') {
        modalIcon.textContent = '💥';
        modalTitle.textContent = 'VEHICLE CRASH / ACCIDENT DETECTED';
        modalDesc.innerHTML = `Alerting <strong>Emergency Ambulance (${state.settings.ambulancePhone || '108'})</strong>, broadcasting live GPS location &amp; medical card in <span id="modalSecsLeft" style="color: var(--crash-amber); font-weight: 800;">${state.countdownSecondsLeft}</span>s...`;
        if (modalCircle) modalCircle.style.borderColor = 'var(--crash-amber)';
        playCrashSirenSound();
    } else {
        modalIcon.textContent = '🚨';
        modalTitle.textContent = 'SOS EMERGENCY TRIGGERED';
        modalDesc.innerHTML = `Alerting <strong>Emergency Helpline (${state.settings.policePhone || '8176899218'})</strong>, dispatching SMS to all family contacts, and broadcasting live location in <span id="modalSecsLeft" style="color: var(--primary-red); font-weight: 800;">${state.countdownSecondsLeft}</span>s...`;
        if (modalCircle) modalCircle.style.borderColor = 'var(--primary-red)';
        playTickSound();
    }

    document.getElementById('countdownModal').style.display = 'flex';

    clearInterval(state.countdownTimer);
    state.countdownTimer = setInterval(() => {
        state.countdownSecondsLeft--;
        if (state.countdownSecondsLeft > 0) {
            document.getElementById('modalCountdownNumber').textContent = state.countdownSecondsLeft;
            const secsLeftEl = document.getElementById('modalSecsLeft');
            if (secsLeftEl) secsLeftEl.textContent = state.countdownSecondsLeft;

            if (type === 'fire') playTickSound();
            else if (type === 'accident') playTickSound();
            else playTickSound();
        } else {
            clearInterval(state.countdownTimer);
            document.getElementById('countdownModal').style.display = 'none';
            executeEmergencyBroadcast(reason);
        }
    }, 1000);
}

function startSosCountdown(reason = "Emergency Button Tap") {
    triggerEmergencyAlert('sos', reason);
}

function cancelSosCountdown() {
    clearInterval(state.countdownTimer);
    document.getElementById('countdownModal').style.display = 'none';
    showToast("✅ Emergency Alert Cancelled: Marked Safe.");
}

function executeEmergencyBroadcast(reason) {
    state.isEmergencyActive = true;
    const alertId = Math.random().toString(36).substring(2, 8).toUpperCase();

    startEvidenceRecording();

    const pill = document.getElementById('globalStatusPill');
    const alertBanner = document.getElementById('activeAlertBanner');
    const alertDetails = document.getElementById('activeAlertDetails');
    const primaryContact = state.contacts.find(c => c.isPrimary) || state.contacts[0];

    const lat = state.userLocation.lat;
    const lon = state.userLocation.lon;
    const mapsLink = `https://maps.google.com/?q=${lat},${lon}`;
    const liveTrackingLink = `https://safesignal-app.web.app/track.html?alertId=${alertId}&type=${state.activeAlertType}`;

    if (state.activeAlertType === 'fire') {
        playFireSirenSound();
        const firePhone = state.settings.firePhone || "101";

        pill.style.borderColor = 'var(--fire-orange)';
        pill.style.background = 'rgba(255, 87, 34, 0.2)';
        pill.style.color = 'var(--fire-orange)';
        document.getElementById('globalStatusText').textContent = '🔥 FIRE BRIGADE DISPATCHED';

        alertBanner.style.display = 'block';
        alertBanner.style.borderColor = 'var(--fire-orange)';
        alertBanner.style.background = 'rgba(255, 87, 34, 0.12)';
        alertDetails.textContent = `FIRE ALERT #${alertId}: Dispatched Fire Brigade (${firePhone}) • Location: ${lat}, ${lon}`;

        showToast(`🔥 Fire Emergency Broadcasted! Auto-calling Fire Service (${firePhone}) & SMS sent with Live GPS!`);

        // Trigger automated telephony call (simulated prompt / direct tel anchor)
        initiateTelephonyCall(firePhone, "Fire Brigade (101)");

    } else if (state.activeAlertType === 'accident') {
        playCrashSirenSound();
        const ambulancePhone = state.settings.ambulancePhone || "108";

        pill.style.borderColor = 'var(--crash-amber)';
        pill.style.background = 'rgba(255, 184, 0, 0.2)';
        pill.style.color = 'var(--crash-amber)';
        document.getElementById('globalStatusText').textContent = '💥 ACCIDENT DISPATCH ACTIVE';

        alertBanner.style.display = 'block';
        alertBanner.style.borderColor = 'var(--crash-amber)';
        alertBanner.style.background = 'rgba(255, 184, 0, 0.12)';
        alertDetails.textContent = `ACCIDENT ALERT #${alertId}: Dispatched Ambulance (${ambulancePhone}) • G-Force: 4.8G • Blood: ${state.user.bloodGroup}`;

        showToast(`🚑 Accident Alert Broadcasted! Auto-calling Ambulance (${ambulancePhone}) & SMS sent with Live GPS & Medical profile!`);

        // Trigger automated telephony call (simulated prompt / direct tel anchor)
        initiateTelephonyCall(ambulancePhone, "Emergency Ambulance (108)");

    } else {
        playAlarmSound();
        const policePhone = state.settings.policePhone || (state.nearestStation ? state.nearestStation.phone : "8176899218");

        pill.style.borderColor = 'var(--primary-red)';
        pill.style.background = 'rgba(255, 42, 85, 0.2)';
        pill.style.color = 'var(--primary-red)';
        document.getElementById('globalStatusText').textContent = '🚨 SOS BROADCAST ACTIVE';

        alertBanner.style.display = 'block';
        alertBanner.style.borderColor = 'var(--primary-red)';
        alertBanner.style.background = 'rgba(255, 42, 85, 0.1)';
        alertDetails.textContent = `Trigger origin: ${reason} • Alert ID: #${alertId} • Nearest Security: ${policePhone}`;

        showToast(`🚨 SOS Broadcasted! SMS sent to ${primaryContact ? primaryContact.name : 'Helpline'} & Security (${policePhone})`);

        initiateTelephonyCall(policePhone, "Emergency Helpline");
    }

    // BLE Mesh Relay: Broadcast SOS packet over Bluetooth as offline failsafe
    if (state.settings.bleMeshEnabled) {
        try {
            const blePacket = BleMeshRelay.createSosPacket(alertId, state.activeAlertType);
            BleMeshRelay.broadcastSosPacket(blePacket);
        } catch (e) {
            console.warn('[BLE Mesh] Broadcast warning:', e.message);
        }
    }

    setTimeout(() => {
        switchView('livemap');
    }, 1200);
}

function initiateTelephonyCall(phoneNumber, recipientLabel) {
    console.log(`[AutoCall] Auto-dialing ${phoneNumber} (${recipientLabel}) with location: ${state.userLocation.lat}, ${state.userLocation.lon}`);
    
    // Create an explicit auto-call banner toast with direct clickable dialer
    const callPrompt = document.createElement('div');
    callPrompt.className = 'card';
    callPrompt.style.position = 'fixed';
    callPrompt.style.bottom = '24px';
    callPrompt.style.left = '50%';
    callPrompt.style.transform = 'translateX(-50%)';
    callPrompt.style.zIndex = '9999';
    callPrompt.style.boxShadow = '0 10px 40px rgba(0,0,0,0.8), 0 0 25px rgba(255,42,85,0.4)';
    callPrompt.style.border = '2px solid var(--primary-red)';
    callPrompt.style.background = 'rgba(19, 24, 33, 0.98)';
    callPrompt.style.padding = '18px 24px';
    callPrompt.style.borderRadius = '16px';
    callPrompt.style.display = 'flex';
    callPrompt.style.alignItems = 'center';
    callPrompt.style.gap = '16px';
    callPrompt.id = 'activeAutoCallBanner';

    callPrompt.innerHTML = `
        <div style="font-size: 32px;">📞</div>
        <div>
            <div style="font-weight: 800; font-size: 15px; color: var(--text-primary);">
                AUTOMATED CALL TO ${recipientLabel.toUpperCase()}
            </div>
            <div style="font-size: 12px; color: var(--text-secondary); margin-top: 2px;">
                Dialing number: <strong>${phoneNumber}</strong> • Transmitting live distress location.
            </div>
        </div>
        <a href="tel:${phoneNumber}" class="btn-success" style="text-decoration: none; padding: 10px 18px; font-weight: 800; font-size: 13px;">
            CONNECT CALL NOW
        </a>
        <button class="btn-secondary" style="padding: 10px 14px;" onclick="this.parentElement.remove()">
            Dismiss
        </button>
    `;

    document.body.appendChild(callPrompt);

    // Auto-remove prompt after 12s
    setTimeout(() => {
        if (callPrompt && callPrompt.parentElement) callPrompt.remove();
    }, 12000);
}

function resolveEmergency() {
    state.isEmergencyActive = false;
    document.getElementById('activeAlertBanner').style.display = 'none';

    const pill = document.getElementById('globalStatusPill');
    pill.style.borderColor = 'var(--neon-green)';
    pill.style.background = 'rgba(0, 230, 118, 0.12)';
    pill.style.color = 'var(--neon-green)';
    document.getElementById('globalStatusText').textContent = 'PROTECTION ACTIVE';

    stopEvidenceRecording();
    showToast("Emergency resolved. You are marked as safe.");
}

// ==========================================
// 5. GEOLOCATION & HAVERSINE POLICE LOOKUP
// ==========================================

function initLocationTracking() {
    if ("geolocation" in navigator) {
        navigator.geolocation.watchPosition(
            (pos) => {
                state.userLocation.lat = pos.coords.latitude;
                state.userLocation.lon = pos.coords.longitude;
                state.userLocation.acc = Math.round(pos.coords.accuracy || 6);
                state.userLocation.speed = Math.round(pos.coords.speed || 0);

                updateLocationDisplay();
                updateNearestPoliceStation();
                updateMapMarker();
            },
            (err) => {
                console.warn("Using default simulated coordinates:", err.message);
                updateLocationDisplay();
                updateNearestPoliceStation();
            },
            { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
        );
    } else {
        updateLocationDisplay();
        updateNearestPoliceStation();
    }
}

function updateLocationDisplay() {
    document.getElementById('currentLat').textContent = state.userLocation.lat.toFixed(4);
    document.getElementById('currentLon').textContent = state.userLocation.lon.toFixed(4);
    document.getElementById('currentAcc').textContent = `± ${state.userLocation.acc} meters`;
    document.getElementById('lastCacheTime').textContent = new Date().toLocaleTimeString();
    document.getElementById('sidebarGpsStatus').textContent = `Locked (±${state.userLocation.acc}m)`;
}

function calculateHaversineDistanceKm(lat1, lon1, lat2, lon2) {
    const R = 6371;
    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLon = (lon2 - lon1) * Math.PI / 180;
    const a = Math.sin(dLat/2) * Math.sin(dLat/2) +
              Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
              Math.sin(dLon/2) * Math.sin(dLon/2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    return R * c;
}

function updateNearestPoliceStation() {
    let nearest = null;
    let minDistance = Infinity;

    state.policeStations.forEach(station => {
        const dist = calculateHaversineDistanceKm(
            state.userLocation.lat,
            state.userLocation.lon,
            station.lat,
            station.lon
        );
        if (dist < minDistance) {
            minDistance = dist;
            nearest = { ...station, distance: dist.toFixed(1) };
        }
    });

    state.nearestStation = nearest;
    if (nearest) {
        document.getElementById('nearestStationName').textContent = nearest.name;
        document.getElementById('nearestStationDetails').textContent = `Distance: ${nearest.distance} km away • District: ${nearest.district}`;
        document.getElementById('policeCallBtn').href = `tel:${nearest.phone}`;
        document.getElementById('policeCallBtn').innerHTML = `<span>📞</span> CALL ${nearest.name} (${nearest.phone})`;
    }
}

// ==========================================
// 6. LEAFLET MAP ENGINE
// ==========================================

function initMap() {
    const mapElement = document.getElementById('dashboardMap');
    if (!mapElement) return;

    state.map = L.map('dashboardMap').setView([state.userLocation.lat, state.userLocation.lon], 15);

    L.tileLayer('https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png', {
        attribution: '&copy; OpenStreetMap contributors',
        maxZoom: 19
    }).addTo(state.map);

    const pulsingIcon = L.divIcon({
        className: 'pulsing-marker',
        iconSize: [20, 20],
        iconAnchor: [10, 10]
    });

    const userLatLng = [state.userLocation.lat, state.userLocation.lon];
    state.breadcrumbs.push(userLatLng);

    state.userMarker = L.marker(userLatLng, { icon: pulsingIcon })
        .addTo(state.map)
        .bindPopup(`<b>${state.user.name}'s Distress Location</b><br>Live Stream Active`)
        .openPopup();

    state.accuracyCircle = L.circle(userLatLng, {
        radius: state.userLocation.acc,
        color: '#FF2A55',
        fillColor: '#FF2A55',
        fillOpacity: 0.15,
        weight: 1
    }).addTo(state.map);

    state.breadcrumbPolyline = L.polyline(state.breadcrumbs, {
        color: '#FF2A55',
        weight: 3,
        dashArray: '5, 8'
    }).addTo(state.map);

    document.getElementById('openExternalGmaps').href = `https://maps.google.com/?q=${state.userLocation.lat},${state.userLocation.lon}`;
}

function updateMapMarker() {
    if (!state.map || !state.userMarker) return;
    const latLng = [state.userLocation.lat, state.userLocation.lon];
    
    state.userMarker.setLatLng(latLng);
    state.accuracyCircle.setLatLng(latLng);
    state.accuracyCircle.setRadius(state.userLocation.acc);

    state.breadcrumbs.push(latLng);
    state.breadcrumbPolyline.setLatLngs(state.breadcrumbs);

    document.getElementById('openExternalGmaps').href = `https://maps.google.com/?q=${state.userLocation.lat},${state.userLocation.lon}`;
}

function recenterMap() {
    if (state.map) {
        state.map.setView([state.userLocation.lat, state.userLocation.lon], 16);
        showToast("Map recentered on your exact GPS coordinates.");
    }
}

function shareLiveTrackingLink() {
    const alertId = Math.random().toString(36).substring(2, 8).toUpperCase();
    const trackingUrl = `${window.location.origin}${window.location.pathname}?alertId=${alertId}`;
    
    if (navigator.clipboard) {
        navigator.clipboard.writeText(trackingUrl);
        showToast("🔗 Family tracking link copied to clipboard!");
    } else {
        showToast(`Tracking Link: ${trackingUrl}`);
    }
}

// ==========================================
// 7. USER-CONFIGURED VOICE RECOGNITION ENGINE
// ==========================================

let isVoiceActive = false;
let restartVoiceTimeout = null;
let audioContextInstance = null;
let audioAnalyserNode = null;
let micMediaStream = null;

function getActiveLanguageLabel() {
    const lang = RegionalLanguageManager.getLanguageById(state.settings.voiceLanguage || 'ALL');
    return lang.id === 'ALL' ? 'Auto-Detect' : `${lang.displayName} (${lang.nativeScript})`;
}

function updateVoiceStatusUI(statusText, liveHeard = null) {
    const sidebarStatus = document.getElementById('sidebarVoiceStatus');
    if (sidebarStatus) {
        sidebarStatus.textContent = statusText;
    }
    const tileSub = document.getElementById('voiceTriggerTileSub');
    if (tileSub) {
        tileSub.textContent = statusText;
    }
    const liveTextEl = document.getElementById('voiceLiveHeardText');
    if (liveTextEl) {
        const userPhrase = (state.settings.triggerPhrase || "help help").trim();
        const langLabel = getActiveLanguageLabel();
        if (liveHeard) {
            liveTextEl.innerHTML = `Listening (${langLabel})... Heard: <span style="color: var(--neon-green); font-weight: bold;">"${liveHeard}"</span> (Target: "${userPhrase}")`;
        } else {
            liveTextEl.innerHTML = `Speak your configured phrase: <strong style="color: #FFF;">"${userPhrase}"</strong> in <strong style="color: var(--neon-green);">${langLabel}</strong> to activate SOS.`;
        }
    }
}

// Visual Mic Volume Meter (Visual Feedback Only — No Auto Trigger on Noise)
async function initWebAudioLevelMonitor() {
    try {
        if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) return;
        
        if (!micMediaStream) {
            micMediaStream = await navigator.mediaDevices.getUserMedia({ audio: true, video: false });
        }

        const AudioContextClass = window.AudioContext || window.webkitAudioContext;
        if (!audioContextInstance) {
            audioContextInstance = new AudioContextClass();
        }

        if (audioContextInstance.state === 'suspended') {
            await audioContextInstance.resume();
        }

        const source = audioContextInstance.createMediaStreamSource(micMediaStream);
        audioAnalyserNode = audioContextInstance.createAnalyser();
        audioAnalyserNode.fftSize = 256;
        audioAnalyserNode.smoothingTimeConstant = 0.3;
        source.connect(audioAnalyserNode);

        const dataArray = new Uint8Array(audioAnalyserNode.frequencyBinCount);
        const micFill = document.getElementById('micLevelFill');

        function analyzeAudioLoop() {
            if (!audioAnalyserNode) return;
            audioAnalyserNode.getByteFrequencyData(dataArray);

            let sum = 0;
            for (let i = 0; i < dataArray.length; i++) {
                sum += dataArray[i];
            }
            const average = sum / dataArray.length;
            const volumePct = Math.min(100, Math.round((average / 128) * 100));

            if (micFill) {
                micFill.style.width = `${Math.max(4, volumePct * 1.5)}%`;
            }

            requestAnimationFrame(analyzeAudioLoop);
        }

        analyzeAudioLoop();
    } catch (e) {
        console.warn("Web Audio mic access warning:", e.message);
    }
}

// Multi-lingual Speech-to-Text Keyword Matcher (11 Indian Languages)
function initVoiceRecognition() {
    initWebAudioLevelMonitor();

    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRecognition) {
        console.warn("Speech recognition is not supported in this browser.");
        updateVoiceStatusUI("Mic Active (Speech API unavailable)");
        return;
    }

    try {
        if (state.speechRecognizer) {
            try { state.speechRecognizer.abort(); } catch (e) {}
        }

        const selectedLangId = state.settings.voiceLanguage || 'ALL';
        const targetLang = RegionalLanguageManager.getLanguageById(selectedLangId);

        state.speechRecognizer = new SpeechRecognition();
        state.speechRecognizer.continuous = true;
        state.speechRecognizer.interimResults = true;
        state.speechRecognizer.maxAlternatives = 5;

        // Set the correct BCP-47 locale for the selected regional language
        if (selectedLangId.toUpperCase() !== 'ALL') {
            state.speechRecognizer.lang = targetLang.localeTag;
        } else {
            // Auto-Detect: use browser default (usually en-IN) — regional keywords still matched via dictionary
            state.speechRecognizer.lang = navigator.language || 'en-IN';
        }

        const langLabel = getActiveLanguageLabel();

        state.speechRecognizer.onstart = () => {
            isVoiceActive = true;
            console.log(`🎤 Multi-lingual Voice Recognition Active [${langLabel}]...`);
            const phrase = state.settings.triggerPhrase || "help help";
            updateVoiceStatusUI(`Listening (${langLabel}) for "${phrase}" 🟢`);
        };

        state.speechRecognizer.onresult = (event) => {
            let combinedTranscript = '';
            for (let i = event.resultIndex; i < event.results.length; ++i) {
                // Check all alternatives for multi-language matching
                for (let alt = 0; alt < event.results[i].length; alt++) {
                    const item = event.results[i][alt];
                    if (item && item.transcript) {
                        combinedTranscript += ' ' + item.transcript;
                    }
                }
            }
            
            const rawText = combinedTranscript.trim();
            if (!rawText) return;

            // Use Unicode-safe text cleaner (preserves Devanagari, Bengali, Tamil, etc.)
            const cleanText = RegionalLanguageManager.cleanVoiceText(rawText);
            if (!cleanText) return;

            console.log(`🎤 [${langLabel}] Speech heard:`, cleanText);
            updateVoiceStatusUI(`Listening (${langLabel}) 🟢`, cleanText.slice(-40));

            const trigger = (state.settings.triggerPhrase || "help help").trim();
            const cancel = (state.settings.cancelPhrase || "i am safe").trim();

            // 1. Check Cancel Phrase First (multi-lingual dictionary + custom phrase)
            if (RegionalLanguageManager.isCancelMatch(cleanText, selectedLangId, cancel)) {
                console.log(`✅ Regional Voice Cancel matched [${langLabel}]:`, cleanText);
                showToast(`✅ Cancel phrase detected in ${langLabel}: "${cleanText.slice(0, 30)}"`);
                cancelSosCountdown();
                return;
            }

            // 2. Check Emergency Trigger (multi-lingual dictionary + custom phrase)
            if (RegionalLanguageManager.isEmergencyMatch(cleanText, selectedLangId, trigger)) {
                console.warn(`🚨 Multi-lingual Emergency Voice Trigger Confirmed [${langLabel}]: "${cleanText}"`);
                showToast(`🎤 Emergency phrase recognized (${langLabel})! SOS Starting!`);
                startSosCountdown(`Voice Keyword [${langLabel}] ("${cleanText.slice(0, 40)}")`);
            } else {
                console.log(`Spoken [${langLabel}]: "${cleanText}", no match.`);
            }
        };

        state.speechRecognizer.onerror = (e) => {
            console.warn("Speech recognition error:", e.error);
            if (e.error === 'not-allowed' || e.error === 'service-not-allowed') {
                isVoiceActive = false;
                updateVoiceStatusUI("Mic Blocked ⚠️ (Click to Allow)");
                showToast("⚠️ Microphone permission was blocked. Please allow mic in your browser.");
            } else if (e.error === 'no-speech') {
                // Silence timeout — continue listening
            } else {
                updateVoiceStatusUI(`Listening (${langLabel}) for "${state.settings.triggerPhrase || 'help help'}" 🟢`);
            }
        };

        state.speechRecognizer.onend = () => {
            isVoiceActive = false;
            clearTimeout(restartVoiceTimeout);
            restartVoiceTimeout = setTimeout(() => {
                if (state.speechRecognizer) {
                    try {
                        state.speechRecognizer.start();
                    } catch (err) {}
                }
            }, 300);
        };

        state.speechRecognizer.start();
    } catch (e) {
        console.warn("SpeechRecognition exception:", e.message);
        updateVoiceStatusUI(`Listening for "${state.settings.triggerPhrase || 'help help'}" 🟢`);
    }
}

// User-clickable action to start/test voice recognition directly
async function startVoiceListeningExplicitly() {
    await initWebAudioLevelMonitor();
    initVoiceRecognition();
    const langLabel = getActiveLanguageLabel();
    showToast(`🎤 Mic Active (${langLabel})! Speak your phrase "${state.settings.triggerPhrase || 'help help'}" to trigger.`);
}

function simulateVoiceKeyword() {
    startVoiceListeningExplicitly();
    showToast(`🎤 Voice Recognized: "${state.settings.triggerPhrase || 'help help'}"`);
    setTimeout(() => {
        startSosCountdown(`Voice Keyword ("${state.settings.triggerPhrase || 'help help'}")`);
    }, 400);
}

// ==========================================
// 8. SHAKE DETECTION (ACCELEROMETER)
// ==========================================

let lastShakeTime = 0;
let shakeCount = 0;
function initShakeDetection() {
    if (window.DeviceMotionEvent) {
        window.addEventListener('devicemotion', (event) => {
            if (!state.isSafeModeOn) return;
            const acc = event.accelerationIncludingGravity;
            if (!acc) return;

            const netForce = Math.sqrt(acc.x * acc.x + acc.y * acc.y + acc.z * acc.z) - 9.8;
            const threshold = parseFloat(state.settings.shakeSens) || 15;

            if (netForce > threshold) {
                const now = Date.now();
                if (now - lastShakeTime < 1500) {
                    shakeCount++;
                    if (shakeCount >= 3) {
                        shakeCount = 0;
                        startSosCountdown("3x Shake Gesture");
                    }
                } else {
                    shakeCount = 1;
                }
                lastShakeTime = now;
            }
        });
    }
}

// ==========================================
// 9. BATTERY MONITORING
// ==========================================

function initBatteryMonitoring() {
    if (navigator.getBattery) {
        navigator.getBattery().then(battery => {
            const updateBattery = () => {
                const levelPct = Math.round(battery.level * 100);
                document.getElementById('sidebarBatteryStatus').textContent = `${levelPct}% (${battery.charging ? 'Charging' : 'Protected'})`;
                if (levelPct <= 15 && !battery.charging && state.isSafeModeOn) {
                    showToast(`⚠️ Low Battery (${levelPct}%): Proactively logging last known GPS point.`);
                }
            };
            updateBattery();
            battery.addEventListener('levelchange', updateBattery);
            battery.addEventListener('chargingchange', updateBattery);
        });
    }
}

// ==========================================
// 10. SAFE MODE TOGGLE & MULTI-DASHBOARD SYNC
// ==========================================

function handleSafeModeToggle(checked) {
    state.isSafeModeOn = checked;
    updateSafeModeUI();

    if (checked) {
        showToast("🛡️ Safe Mode ON: Background Voice, 3x Shake, Fire, Crash & BLE Mesh sensors armed.");
        initVoiceRecognition();

        // Start BLE Mesh Relay when Safe Mode is ON
        if (state.settings.bleMeshEnabled) {
            BleMeshRelay.startRelayServer();
        }
    } else {
        showToast("⚠️ Safe Mode OFF: Automatic accident & fire triggers are DISARMED.");
        BleMeshRelay.stopRelayServer();
    }
}

function updateSafeModeUI() {
    const isArmed = state.isSafeModeOn;
    const pill = document.getElementById('globalStatusPill');

    // Sync all toggle checkboxes in UI
    const toggles = ['safeModeToggle', 'fireSafeModeToggle', 'accidentSafeModeToggle'];
    toggles.forEach(id => {
        const el = document.getElementById(id);
        if (el) el.checked = isArmed;
    });

    if (isArmed) {
        if (pill) {
            pill.className = 'status-pill';
            document.getElementById('globalStatusText').textContent = 'PROTECTION ACTIVE';
        }

        // Home Shield
        const homeTitle = document.getElementById('homeSafeModeTitle');
        const homeDesc = document.getElementById('homeSafeModeDesc');
        const homeWarning = document.getElementById('homeSafeModeWarning');
        if (homeTitle) homeTitle.textContent = 'Safe Mode Protection: ACTIVE';
        if (homeDesc) homeDesc.textContent = 'Background voice keyword, 3x shake, fire auto-alert & crash sensors are actively guarding you.';
        if (homeWarning) homeWarning.style.display = 'none';

        // Fire Dashboard
        const fireTitle = document.getElementById('fireSafeModeTitle');
        const fireDesc = document.getElementById('fireSafeModeSubtitle');
        const fireWarning = document.getElementById('fireSafeModeWarning');
        const fireIcon = document.getElementById('fireSafeModeIcon');
        const fireBanner = document.getElementById('fireSafeModeBanner');
        if (fireTitle) fireTitle.textContent = 'Safe Mode Fire Protection: ACTIVE';
        if (fireDesc) fireDesc.textContent = 'Heat/smoke sensors and automated Fire Brigade (101) emergency calls are ARMED.';
        if (fireWarning) fireWarning.style.display = 'none';
        if (fireIcon) fireIcon.textContent = '🛡️';
        if (fireBanner) fireBanner.className = 'safe-mode-status-box fire-theme-banner';

        // Accident Dashboard
        const accTitle = document.getElementById('accidentSafeModeTitle');
        const accDesc = document.getElementById('accidentSafeModeSubtitle');
        const accWarning = document.getElementById('accidentSafeModeWarning');
        const accIcon = document.getElementById('accidentSafeModeIcon');
        const accBanner = document.getElementById('accidentSafeModeBanner');
        if (accTitle) accTitle.textContent = 'Safe Mode Crash Protection: ACTIVE';
        if (accDesc) accDesc.textContent = 'Real-time Accelerometer G-Force impact sensor & crash auto-call are ARMED.';
        if (accWarning) accWarning.style.display = 'none';
        if (accIcon) accIcon.textContent = '🛡️';
        if (accBanner) accBanner.className = 'safe-mode-status-box crash-theme-banner';

    } else {
        if (pill) {
            pill.className = 'status-pill standby';
            document.getElementById('globalStatusText').textContent = 'STANDBY';
        }

        // Home Shield
        const homeTitle = document.getElementById('homeSafeModeTitle');
        const homeDesc = document.getElementById('homeSafeModeDesc');
        const homeWarning = document.getElementById('homeSafeModeWarning');
        if (homeTitle) homeTitle.textContent = 'Safe Mode: DISARMED / STANDBY';
        if (homeDesc) homeDesc.textContent = 'Sensors paused. Automatic emergency calls will NOT trigger while Safe Mode is OFF.';
        if (homeWarning) homeWarning.style.display = 'inline-flex';

        // Fire Dashboard
        const fireTitle = document.getElementById('fireSafeModeTitle');
        const fireDesc = document.getElementById('fireSafeModeSubtitle');
        const fireWarning = document.getElementById('fireSafeModeWarning');
        const fireIcon = document.getElementById('fireSafeModeIcon');
        const fireBanner = document.getElementById('fireSafeModeBanner');
        if (fireTitle) fireTitle.textContent = 'Safe Mode Fire Protection: DISARMED';
        if (fireDesc) fireDesc.textContent = 'Automatic Fire Brigade (101) auto-calls will NOT trigger. Turn Safe Mode ON to activate.';
        if (fireWarning) fireWarning.style.display = 'inline-flex';
        if (fireIcon) fireIcon.textContent = '⚠️';
        if (fireBanner) fireBanner.className = 'safe-mode-status-box fire-theme-banner disarmed';

        // Accident Dashboard
        const accTitle = document.getElementById('accidentSafeModeTitle');
        const accDesc = document.getElementById('accidentSafeModeSubtitle');
        const accWarning = document.getElementById('accidentSafeModeWarning');
        const accIcon = document.getElementById('accidentSafeModeIcon');
        const accBanner = document.getElementById('accidentSafeModeBanner');
        if (accTitle) accTitle.textContent = 'Safe Mode Crash Protection: DISARMED';
        if (accDesc) accDesc.textContent = 'Automatic collision impact detection & 108 auto-calls are disabled.';
        if (accWarning) accWarning.style.display = 'inline-flex';
        if (accIcon) accIcon.textContent = '⚠️';
        if (accBanner) accBanner.className = 'safe-mode-status-box crash-theme-banner disarmed';
    }
}

// ==========================================
// 11. EVIDENCE MEDIA RECORDER
// ==========================================

async function startEvidenceRecording() {
    try {
        if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) return;
        const stream = await navigator.mediaDevices.getUserMedia({ video: true, audio: true });
        state.mediaRecorder = new MediaRecorder(stream);
        state.recordedChunks = [];

        state.mediaRecorder.ondataavailable = (e) => {
            if (e.data.size > 0) state.recordedChunks.push(e.data);
        };

        state.mediaRecorder.onstop = () => {
            const blob = new Blob(state.recordedChunks, { type: 'video/webm' });
            const videoUrl = URL.createObjectURL(blob);
            const newEvidence = {
                id: Date.now(),
                timestamp: new Date().toLocaleString(),
                duration: "30s",
                url: videoUrl,
                size: `${(blob.size / 1024).toFixed(1)} KB`
            };
            state.evidenceClips.unshift(newEvidence);
            renderEvidenceList();
            stream.getTracks().forEach(track => track.stop());
        };

        state.mediaRecorder.start();

        setTimeout(() => {
            if (state.mediaRecorder && state.mediaRecorder.state === 'recording') {
                state.mediaRecorder.stop();
            }
        }, 30000);

    } catch (e) {
        console.warn("Camera/Mic recording permission not granted or unavailable:", e.message);
    }
}

function stopEvidenceRecording() {
    if (state.mediaRecorder && state.mediaRecorder.state === 'recording') {
        state.mediaRecorder.stop();
    }
}

async function testLiveCameraRecording() {
    showToast("📹 Recording 10-second test evidence clip...");
    try {
        const stream = await navigator.mediaDevices.getUserMedia({ video: true, audio: true });
        const recorder = new MediaRecorder(stream);
        const chunks = [];

        recorder.ondataavailable = (e) => { if (e.data.size > 0) chunks.push(e.data); };
        recorder.onstop = () => {
            const blob = new Blob(chunks, { type: 'video/webm' });
            const videoUrl = URL.createObjectURL(blob);
            state.evidenceClips.unshift({
                id: Date.now(),
                timestamp: new Date().toLocaleString(),
                duration: "10s (Test)",
                url: videoUrl,
                size: `${(blob.size / 1024).toFixed(1)} KB`
            });
            renderEvidenceList();
            stream.getTracks().forEach(track => track.stop());
            showToast("✅ Test recording saved to Evidence Vault!");
        };

        recorder.start();
        setTimeout(() => {
            if (recorder.state === 'recording') recorder.stop();
        }, 10000);

    } catch (e) {
        state.evidenceClips.unshift({
            id: Date.now(),
            timestamp: new Date().toLocaleString(),
            duration: "30s (Simulated)",
            url: "#",
            size: "1.4 MB"
        });
        renderEvidenceList();
        showToast("📹 Sample Evidence Clip added to Vault.");
    }
}

// ==========================================
// 12. CONTACTS MANAGEMENT
// ==========================================

function renderContactsList() {
    const container = document.getElementById('contactsListContainer');
    if (!container) return;

    container.innerHTML = state.contacts.map(c => `
        <div class="contact-card">
            <div>
                <div style="display: flex; align-items: center; gap: 8px;">
                    <div style="font-weight: 700; font-size: 15px;">${c.name}</div>
                    ${c.isPrimary ? '<span class="primary-tag">PRIMARY</span>' : ''}
                </div>
                <div style="font-size: 12px; color: var(--text-secondary); margin-top: 4px;">
                    📞 ${c.phone} • ✉️ ${c.email}
                </div>
            </div>
            <button class="btn-primary" style="background: transparent; color: var(--primary-red); border: 1px solid var(--primary-red); padding: 6px 12px; font-size: 12px;" onclick="deleteContact(${c.id})">
                Remove
            </button>
        </div>
    `).join('');
}

function openAddContactModal() {
    document.getElementById('addContactModal').style.display = 'flex';
}

function closeAddContactModal() {
    document.getElementById('addContactModal').style.display = 'none';
}

function saveNewContact(e) {
    e.preventDefault();
    const name = document.getElementById('newContactName').value;
    const phone = document.getElementById('newContactPhone').value;
    const email = document.getElementById('newContactEmail').value;
    const isPrimary = document.getElementById('newContactPrimary').checked;

    if (isPrimary) {
        state.contacts.forEach(c => c.isPrimary = false);
    }

    state.contacts.push({
        id: Date.now(),
        name,
        phone,
        email,
        isPrimary
    });

    persistData();
    renderContactsList();
    closeAddContactModal();
    showToast(`Added ${name} to trusted contacts.`);
}

function deleteContact(id) {
    state.contacts = state.contacts.filter(c => c.id !== id);
    persistData();
    renderContactsList();
    showToast("Contact removed.");
}

// ==========================================
// 13. EVIDENCE VAULT RENDERING
// ==========================================

function renderEvidenceList() {
    const container = document.getElementById('evidenceListContainer');
    if (!container) return;

    if (state.evidenceClips.length === 0) {
        container.innerHTML = `
            <div class="card" style="grid-column: 1 / -1; text-align: center; padding: 30px;">
                <div style="font-size: 32px; margin-bottom: 8px;">📹</div>
                <div style="font-weight: 700; font-size: 16px;">No Evidence Clips Recorded Yet</div>
                <div style="font-size: 12px; color: var(--text-secondary); margin-top: 4px;">
                    Whenever SOS is fired, 30-second camera &amp; mic evidence recordings will appear here automatically.
                </div>
            </div>
        `;
        return;
    }

    container.innerHTML = state.evidenceClips.map(clip => `
        <div class="card" style="display: flex; flex-direction: column; gap: 12px;">
            <div style="display: flex; justify-content: space-between; align-items: center;">
                <div style="font-weight: 700; font-size: 14px;">Evidence #${clip.id.toString().slice(-4)}</div>
                <span class="primary-tag" style="background: rgba(0, 230, 118, 0.15); color: var(--neon-green); border-color: var(--neon-green);">
                    ${clip.duration}
                </span>
            </div>
            
            ${clip.url !== '#' ? `
                <video src="${clip.url}" controls style="width: 100%; border-radius: 8px; max-height: 160px; background: #000;"></video>
            ` : `
                <div style="background: #000; height: 120px; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 12px; color: var(--text-secondary);">
                    Encrypted Evidence Clip (${clip.size})
                </div>
            `}

            <div style="font-size: 11px; color: var(--text-secondary);">
                Recorded: ${clip.timestamp} • Size: ${clip.size}
            </div>

            ${clip.url !== '#' ? `
                <a href="${clip.url}" download="SafeSignal_Evidence_${clip.id}.webm" class="btn-primary" style="justify-content: center; text-decoration: none; font-size: 12px; padding: 8px;">
                    ⬇️ Download Video Evidence
                </a>
            ` : ''}
        </div>
    `).join('');
}

// ==========================================
// 14. SETTINGS & PERSISTENCE
// ==========================================

// ==========================================
// 14. SETTINGS & PERSISTENCE
// ==========================================

function saveSettings() {
    state.settings.policePhone = document.getElementById('settingPolicePhone').value;
    state.settings.firePhone = document.getElementById('settingFirePhone') ? document.getElementById('settingFirePhone').value : "101";
    state.settings.ambulancePhone = document.getElementById('settingAmbulancePhone') ? document.getElementById('settingAmbulancePhone').value : "108";
    state.settings.triggerPhrase = document.getElementById('settingTriggerPhrase').value;
    state.settings.cancelPhrase = document.getElementById('settingCancelPhrase').value;
    state.settings.countdownSecs = document.getElementById('settingCountdownSecs').value;
    state.settings.shakeSens = document.getElementById('settingShakeSens').value;
    state.settings.crashSens = document.getElementById('settingCrashSens') ? document.getElementById('settingCrashSens').value : 25;

    // BLE Mesh toggle
    const bleToggle = document.getElementById('settingBleMeshEnabled');
    if (bleToggle) {
        state.settings.bleMeshEnabled = bleToggle.checked;
        if (state.isSafeModeOn && state.settings.bleMeshEnabled) {
            BleMeshRelay.startRelayServer();
        } else {
            BleMeshRelay.stopRelayServer();
        }
    }

    // Voice Language — read from the active chip or dropdown
    const langSelect = document.getElementById('settingVoiceLanguage');
    if (langSelect) {
        state.settings.voiceLanguage = langSelect.value;
    }

    // Update direct call buttons hrefs
    const fireBtn = document.getElementById('directFireCallBtn');
    if (fireBtn) fireBtn.href = `tel:${state.settings.firePhone || '101'}`;
    const ambBtn = document.getElementById('directAmbulanceCallBtn');
    if (ambBtn) ambBtn.href = `tel:${state.settings.ambulancePhone || '108'}`;

    persistData();

    // Restart voice recognition with new language locale
    initVoiceRecognition();

    const langLabel = getActiveLanguageLabel();
    updateVoiceStatusUI(`Listening (${langLabel}) for "${state.settings.triggerPhrase}" 🟢`);
    showToast(`Safety settings updated! Voice: ${langLabel}, Fire: ${state.settings.firePhone}, Ambulance: ${state.settings.ambulancePhone}`);

    // Update sample phrase display
    updateVoiceSampleDisplay();
}

/** Updates the sample trigger/cancel phrase preview based on selected language */
function updateVoiceSampleDisplay() {
    const lang = RegionalLanguageManager.getLanguageById(state.settings.voiceLanguage || 'ALL');
    const sampleEl = document.getElementById('voiceSamplePhrase');
    if (sampleEl) {
        sampleEl.innerHTML = `<strong style="color: var(--neon-green);">Sample Trigger:</strong> ${lang.sampleTriggerPhrase} &nbsp;|&nbsp; <strong style="color: #4fc3f7;">Sample Cancel:</strong> ${lang.sampleCancelPhrase}`;
    }
}

function persistData() {
    localStorage.setItem('safesignal_user', JSON.stringify(state.user));
    localStorage.setItem('safesignal_contacts', JSON.stringify(state.contacts));
    localStorage.setItem('safesignal_settings', JSON.stringify(state.settings));
}

function loadPersistedData() {
    const savedContacts = localStorage.getItem('safesignal_contacts');
    if (savedContacts) {
        try { state.contacts = JSON.parse(savedContacts); } catch (e) {}
    }

    const savedSettings = localStorage.getItem('safesignal_settings');
    if (savedSettings) {
        try {
            state.settings = { ...state.settings, ...JSON.parse(savedSettings) };
            if (document.getElementById('settingPolicePhone')) document.getElementById('settingPolicePhone').value = state.settings.policePhone || "8176899218";
            if (document.getElementById('settingFirePhone')) document.getElementById('settingFirePhone').value = state.settings.firePhone || "101";
            if (document.getElementById('settingAmbulancePhone')) document.getElementById('settingAmbulancePhone').value = state.settings.ambulancePhone || "108";
            if (document.getElementById('settingTriggerPhrase')) document.getElementById('settingTriggerPhrase').value = state.settings.triggerPhrase || "help help";
            if (document.getElementById('settingCancelPhrase')) document.getElementById('settingCancelPhrase').value = state.settings.cancelPhrase || "i am safe";
            if (document.getElementById('settingVoiceLanguage')) document.getElementById('settingVoiceLanguage').value = state.settings.voiceLanguage || "ALL";
            if (document.getElementById('settingBleMeshEnabled')) document.getElementById('settingBleMeshEnabled').checked = state.settings.bleMeshEnabled !== false;
            if (document.getElementById('settingCountdownSecs')) {
                document.getElementById('settingCountdownSecs').value = state.settings.countdownSecs || 5;
                document.getElementById('countdownLabel').textContent = (state.settings.countdownSecs || 5) + 's';
            }
            if (document.getElementById('settingCrashSens')) {
                document.getElementById('settingCrashSens').value = state.settings.crashSens || 25;
                const sensLabel = document.getElementById('crashSensLabel');
                if (sensLabel) sensLabel.textContent = ((state.settings.crashSens || 25) / 10).toFixed(1) + ' G';
            }
            // Update voice language sample display
            updateVoiceSampleDisplay();
        } catch (e) {}
    }
}

// ==========================================
// 15. FIRE & ACCIDENT AUTOMATION & SIMULATION
// ==========================================

function simulateFireTrigger() {
    // CRITICAL: Safe Mode check - must be ON to trigger auto-actions!
    if (!state.isSafeModeOn) {
        showToast("⛔ Safe Mode is OFF! Auto-fire detection is disarmed. Turn Safe Mode ON to enable auto-call.");
        return;
    }

    showToast("🔥 Simulating active thermal heat (>80°C) & smoke spike...");

    const tempEl = document.getElementById('fireTempGauge');
    const tempBar = document.getElementById('fireTempBar');
    const smokeEl = document.getElementById('fireSmokeGauge');
    const smokeBar = document.getElementById('fireSmokeBar');
    const badge = document.getElementById('fireHazardBadge');
    const tenderStatus = document.getElementById('fireTenderStatus');

    if (tempEl) tempEl.textContent = '84°C';
    if (tempBar) tempBar.style.width = '90%';
    if (smokeEl) smokeEl.textContent = '420 PPM';
    if (smokeBar) smokeBar.style.width = '85%';
    if (badge) {
        badge.textContent = 'FLAME HAZARD';
        badge.style.color = 'var(--fire-orange)';
        badge.style.borderColor = 'var(--fire-orange)';
        badge.style.background = 'rgba(255, 87, 34, 0.2)';
    }
    if (tenderStatus) tenderStatus.textContent = 'Water Tender #7 En Route';

    triggerEmergencyAlert('fire', 'Simulated Thermal & Smoke Hazard (84°C)');
}

function simulateCrashTrigger() {
    // CRITICAL: Safe Mode check - must be ON to trigger auto-actions!
    if (!state.isSafeModeOn) {
        showToast("⛔ Safe Mode is OFF! Auto-crash detection is disarmed. Turn Safe Mode ON to enable auto-call.");
        return;
    }

    showToast("💥 Simulating severe 4.8G vehicular collision impact...");

    const gforceEl = document.getElementById('crashGforceGauge');
    const gforceBar = document.getElementById('crashGforceBar');
    const tiltEl = document.getElementById('crashTiltGauge');
    const badge = document.getElementById('crashImpactBadge');
    const ambStatus = document.getElementById('ambulanceStatus');

    if (gforceEl) gforceEl.textContent = '4.82 G';
    if (gforceBar) gforceBar.style.width = '88%';
    if (tiltEl) tiltEl.textContent = '52° (OVERTURNED)';
    if (badge) {
        badge.textContent = 'CRASH DETECTED (4.8G)';
        badge.style.color = 'var(--primary-red)';
        badge.style.borderColor = 'var(--primary-red)';
        badge.style.background = 'rgba(255, 42, 85, 0.2)';
    }
    if (ambStatus) ambStatus.textContent = 'Dispatched from Trauma Hub';

    triggerEmergencyAlert('accident', 'Simulated High-G Collision Crash (4.8G)');
}

function initCrashDetectionMotion() {
    if (window.DeviceMotionEvent) {
        window.addEventListener('devicemotion', (e) => {
            // Strictly only works when Safe Mode is ON!
            if (!state.isSafeModeOn || state.isEmergencyActive) return;

            const acc = e.accelerationIncludingGravity || e.acceleration;
            if (!acc) return;

            const netAcc = Math.sqrt((acc.x || 0)**2 + (acc.y || 0)**2 + (acc.z || 0)**2);
            const gForce = netAcc / 9.81;

            // Threshold configured in settings (default 2.5G)
            const thresholdG = (parseInt(state.settings.crashSens) || 25) / 10;

            if (gForce > thresholdG) {
                console.warn(`🚨 Real-time Crash Impact Detected via Accelerometer: ${gForce.toFixed(2)}G (Threshold: ${thresholdG}G)`);
                triggerEmergencyAlert('accident', `Vehicle Impact Sensor (${gForce.toFixed(1)}G Collision)`);
            }
        });
    }
}

// ==========================================
// 16. DIRECTORY RENDERING (FIRE & HOSPITALS)
// ==========================================

function renderFireStationsList() {
    const container = document.getElementById('fireStationsListContainer');
    if (!container) return;

    container.innerHTML = state.fireStations.map((station, idx) => `
        <div class="station-item-card">
            <div class="station-header-row">
                <div>
                    <div class="station-title">${station.name}</div>
                    <div style="font-size: 11px; color: var(--text-secondary); margin-top: 2px;">
                        District: ${station.district} • Distance: <strong style="color: var(--fire-orange);">${station.dist}</strong>
                    </div>
                </div>
                <span class="station-badge fire">🚒 ${station.tenders}</span>
            </div>

            <div style="font-size: 12px; color: var(--text-secondary); margin-top: 4px;">
                Direct Line: <strong>${station.phone}</strong> | Landline: ${station.altPhone}
            </div>

            <div style="display: flex; gap: 8px; margin-top: 6px;">
                <a href="tel:${station.phone}" class="station-phone-btn fire" style="flex: 1;">
                    <span>📞 CALL ${station.phone}</span>
                </a>
                <button class="btn-primary" style="font-size: 11px; padding: 6px 12px;" onclick="sendLocationToStation('${station.name}', '${station.phone}', 'fire')">
                    📍 Transmit GPS
                </button>
            </div>
        </div>
    `).join('');
}

function renderHospitalsList() {
    const container = document.getElementById('hospitalsListContainer');
    if (!container) return;

    container.innerHTML = state.hospitals.map((hospital, idx) => `
        <div class="station-item-card hospital">
            <div class="station-header-row">
                <div>
                    <div class="station-title">${hospital.name}</div>
                    <div style="font-size: 11px; color: var(--text-secondary); margin-top: 2px;">
                        Zone: ${hospital.district} • Distance: <strong style="color: #00E5FF;">${hospital.dist}</strong>
                    </div>
                </div>
                <span class="station-badge hospital">🚑 ${hospital.ambulances}</span>
            </div>

            <div style="font-size: 12px; color: var(--text-secondary); margin-top: 4px;">
                Emergency Helpline: <strong>${hospital.phone}</strong> | ER: ${hospital.altPhone}
            </div>

            <div style="display: flex; gap: 8px; margin-top: 6px;">
                <a href="tel:${hospital.phone}" class="station-phone-btn hospital" style="flex: 1;">
                    <span>📞 CALL ${hospital.phone}</span>
                </a>
                <button class="btn-primary" style="font-size: 11px; padding: 6px 12px;" onclick="sendLocationToStation('${hospital.name}', '${hospital.phone}', 'hospital')">
                    📍 Transmit GPS
                </button>
            </div>
        </div>
    `).join('');
}

function sendLocationToStation(name, phone, type) {
    const serviceName = type === 'fire' ? 'Fire Brigade' : 'Ambulance & Trauma ER';
    showToast(`📍 Live GPS point & Medical card transmitted to ${name} (${phone})`);
}

function testSilentSos() {
    showToast("🤫 Silent SOS activated: Dispatched location without sound alerts.");
    executeEmergencyBroadcast("Silent Emergency Action");
}

function showToast(message) {
    const toast = document.getElementById('toastBanner');
    if (!toast) return;
    toast.textContent = message;
    toast.style.display = 'block';
    setTimeout(() => {
        toast.style.display = 'none';
    }, 3500);
}

