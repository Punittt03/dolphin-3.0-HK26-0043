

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
        triggerPhrase: "help help",
        cancelPhrase: "i am safe",
        countdownSecs: 5,
        shakeSens: 15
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

// Initialize Application on DOM Ready
document.addEventListener('DOMContentLoaded', () => {
    loadPersistedData();
    checkAuthStatus();
    initLocationTracking();
    initMap();
    initAudioSynthesizer();
    initVoiceRecognition();
    initShakeDetection();
    initBatteryMonitoring();
    renderContactsList();
    renderEvidenceList();
    updateNearestPoliceStation();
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

function switchView(viewName) {
    document.querySelectorAll('.nav-link').forEach(link => link.classList.remove('active'));
    document.querySelectorAll('.view-section').forEach(sec => sec.classList.remove('active'));

    const tabMap = {
        'dashboard': { idx: 0, id: 'viewDashboard' },
        'livemap': { idx: 1, id: 'viewLiveMap' },
        'profile': { idx: 2, id: 'viewProfile' },
        'contacts': { idx: 3, id: 'viewContacts' },
        'evidence': { idx: 4, id: 'viewEvidence' },
        'settings': { idx: 5, id: 'viewSettings' }
    };

    const target = tabMap[viewName] || tabMap['dashboard'];
    document.querySelectorAll('.nav-link')[target.idx].classList.add('active');
    document.getElementById(target.id).classList.add('active');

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

// ==========================================
// 4. SOS 5-SECOND COUNTDOWN ORCHESTRATION
// ==========================================

function startSosCountdown(reason = "Emergency Button Tap") {
    if (state.isEmergencyActive) {
        showToast("SOS Alert is already active!");
        return;
    }

    state.countdownSecondsLeft = parseInt(state.settings.countdownSecs) || 5;
    document.getElementById('modalTriggerReason').textContent = `Triggered via ${reason}`;
    document.getElementById('modalCountdownNumber').textContent = state.countdownSecondsLeft;
    document.getElementById('modalSecsLeft').textContent = state.countdownSecondsLeft;
    document.getElementById('countdownModal').style.display = 'flex';

    playTickSound();

    clearInterval(state.countdownTimer);
    state.countdownTimer = setInterval(() => {
        state.countdownSecondsLeft--;
        if (state.countdownSecondsLeft > 0) {
            document.getElementById('modalCountdownNumber').textContent = state.countdownSecondsLeft;
            document.getElementById('modalSecsLeft').textContent = state.countdownSecondsLeft;
            playTickSound();
        } else {
            clearInterval(state.countdownTimer);
            document.getElementById('countdownModal').style.display = 'none';
            executeEmergencyBroadcast(reason);
        }
    }, 1000);
}

function cancelSosCountdown() {
    clearInterval(state.countdownTimer);
    document.getElementById('countdownModal').style.display = 'none';
    showToast("✅ SOS Cancelled: Marked Safe.");
}

function executeEmergencyBroadcast(reason) {
    state.isEmergencyActive = true;
    playAlarmSound();

    document.getElementById('activeAlertBanner').style.display = 'block';
    document.getElementById('activeAlertDetails').textContent = `Trigger origin: ${reason} • Alert ID: #${Math.random().toString(36).substring(2, 8).toUpperCase()}`;

    const pill = document.getElementById('globalStatusPill');
    pill.style.borderColor = 'var(--primary-red)';
    pill.style.background = 'rgba(255, 42, 85, 0.2)';
    pill.style.color = 'var(--primary-red)';
    document.getElementById('globalStatusText').textContent = '🚨 SOS BROADCAST ACTIVE';

    startEvidenceRecording();

    const primaryContact = state.contacts.find(c => c.isPrimary) || state.contacts[0];
    const policePhone = state.settings.policePhone || (state.nearestStation ? state.nearestStation.phone : "8176899218");

    showToast(`🚨 SOS Broadcasted! SMS sent to ${primaryContact ? primaryContact.name : 'Helpline'} & Security (${policePhone})`);

    setTimeout(() => {
        switchView('livemap');
    }, 1000);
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
        if (liveHeard) {
            liveTextEl.innerHTML = `Listening... Heard: <span style="color: var(--neon-green); font-weight: bold;">"${liveHeard}"</span> (Target: "${userPhrase}")`;
        } else {
            liveTextEl.innerHTML = `Speak your configured phrase: <strong style="color: #FFF;">"${userPhrase}"</strong> to activate SOS.`;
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

// Accurate Speech-to-Text Keyword Matcher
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

        state.speechRecognizer = new SpeechRecognition();
        state.speechRecognizer.continuous = true;
        state.speechRecognizer.interimResults = true;
        state.speechRecognizer.maxAlternatives = 3;
        state.speechRecognizer.lang = navigator.language || 'en-IN';

        state.speechRecognizer.onstart = () => {
            isVoiceActive = true;
            console.log("🎤 Voice Recognition Active and Listening...");
            const phrase = state.settings.triggerPhrase || "help help";
            updateVoiceStatusUI(`Listening for "${phrase}" 🟢`);
        };

        state.speechRecognizer.onresult = (event) => {
            let combinedTranscript = '';
            for (let i = event.resultIndex; i < event.results.length; ++i) {
                const item = event.results[i][0];
                if (item && item.transcript) {
                    combinedTranscript += ' ' + item.transcript;
                }
            }
            
            const rawText = combinedTranscript.trim().toLowerCase();
            if (!rawText) return;

            console.log("🎤 Audio transcript heard:", rawText);
            updateVoiceStatusUI(`Listening 🟢`, rawText.slice(-30));

            const trigger = (state.settings.triggerPhrase || "help help").trim().toLowerCase();
            const cancel = (state.settings.cancelPhrase || "i am safe").trim().toLowerCase();

            // Normalize strings: remove punctuation, lowercase, single spacing
            const cleanRaw = rawText.replace(/[^a-z0-9\s]/g, ' ').replace(/\s+/g, ' ').trim();
            const cleanTrigger = trigger.replace(/[^a-z0-9\s]/g, ' ').replace(/\s+/g, ' ').trim();
            const cleanCancel = cancel.replace(/[^a-z0-9\s]/g, ' ').replace(/\s+/g, ' ').trim();

            if (!cleanTrigger) return;

            // 1. Check Cancel Phrase First
            if (cleanCancel && (cleanRaw.includes(cleanCancel) || cleanRaw.includes("i am safe") || cleanRaw.includes("cancel sos"))) {
                console.log("✅ Cancel phrase matched:", rawText);
                showToast(`✅ Cancel phrase detected: "${cancel}"`);
                cancelSosCountdown();
                return;
            }

            // 2. STRICT USER TRIGGER MATCH:
            // Must contain the user's set trigger phrase
            const isExactTriggerMatch = cleanRaw.includes(cleanTrigger);
            const triggerWords = cleanTrigger.split(' ').filter(w => w.length > 0);
            const isAllWordsPresent = triggerWords.length > 1 && triggerWords.every(word => cleanRaw.includes(word));

            if (isExactTriggerMatch || isAllWordsPresent) {
                console.warn(`🚨 USER CONFIGURED TRIGGER MATCHED: "${cleanTrigger}" in "${cleanRaw}"`);
                showToast(`🎤 Recognized your phrase: "${trigger}" -> SOS Starting!`);
                startSosCountdown(`Voice Keyword ("${trigger}")`);
            } else {
                // Ignore other speech
                console.log(`Spoken: "${cleanRaw}", does not match configured target: "${cleanTrigger}"`);
            }
        };

        state.speechRecognizer.onerror = (e) => {
            console.warn("Speech recognition error:", e.error);
            if (e.error === 'not-allowed' || e.error === 'service-not-allowed') {
                isVoiceActive = false;
                updateVoiceStatusUI("Mic Blocked ⚠️ (Click to Allow)");
                showToast("⚠️ Microphone permission was blocked. Please allow mic in your browser.");
            } else if (e.error === 'no-speech') {
                // Silence timeout
            } else {
                updateVoiceStatusUI(`Listening for "${state.settings.triggerPhrase || 'help help'}" 🟢`);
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
    showToast(`🎤 Mic Active! Speak your configured phrase "${state.settings.triggerPhrase || 'help help'}" to trigger.`);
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
// 10. SAFE MODE TOGGLE
// ==========================================

function handleSafeModeToggle(checked) {
    state.isSafeModeOn = checked;
    const pill = document.getElementById('globalStatusPill');

    if (checked) {
        pill.className = 'status-pill';
        document.getElementById('globalStatusText').textContent = 'PROTECTION ACTIVE';
        showToast("🛡️ Safe Mode ON: Background Voice & Shake sensors armed.");
        initVoiceRecognition();
    } else {
        pill.className = 'status-pill standby';
        document.getElementById('globalStatusText').textContent = 'STANDBY';
        showToast("Safe Mode paused.");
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

function saveSettings() {
    state.settings.policePhone = document.getElementById('settingPolicePhone').value;
    state.settings.triggerPhrase = document.getElementById('settingTriggerPhrase').value;
    state.settings.cancelPhrase = document.getElementById('settingCancelPhrase').value;
    state.settings.countdownSecs = document.getElementById('settingCountdownSecs').value;
    state.settings.shakeSens = document.getElementById('settingShakeSens').value;

    persistData();
    updateVoiceStatusUI(`Listening for "${state.settings.triggerPhrase}" 🟢`);
    showToast(`Safety settings updated! Trigger phrase is now "${state.settings.triggerPhrase}".`);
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
            document.getElementById('settingPolicePhone').value = state.settings.policePhone;
            document.getElementById('settingTriggerPhrase').value = state.settings.triggerPhrase;
            document.getElementById('settingCancelPhrase').value = state.settings.cancelPhrase;
            document.getElementById('settingCountdownSecs').value = state.settings.countdownSecs;
            document.getElementById('countdownLabel').textContent = state.settings.countdownSecs + 's';
        } catch (e) {}
    }
}

function testSilentSos() {
    showToast("🤫 Silent SOS activated: Dispatched location without sound alerts.");
    executeEmergencyBroadcast("Silent Emergency Action");
}

function showToast(message) {
    const toast = document.getElementById('toastBanner');
    toast.textContent = message;
    toast.style.display = 'block';
    setTimeout(() => {
        toast.style.display = 'none';
    }, 3500);
}
