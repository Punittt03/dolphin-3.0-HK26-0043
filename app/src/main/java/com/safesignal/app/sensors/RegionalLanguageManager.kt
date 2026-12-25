package com.safesignal.app.sensors

data class RegionalLanguage(
    val id: String,
    val displayName: String,
    val nativeScript: String,
    val localeTag: String,
    val sampleTriggerPhrase: String,
    val sampleCancelPhrase: String,
    val emergencyKeywords: List<String>,
    val cancelKeywords: List<String>
)

object RegionalLanguageManager {

    val SUPPORTED_LANGUAGES = listOf(
        RegionalLanguage(
            id = "ALL",
            displayName = "All Indian Languages (Auto-Detect)",
            nativeScript = "Pan-India",
            localeTag = "en-IN",
            sampleTriggerPhrase = "help help / बचाओ",
            sampleCancelPhrase = "i am safe / सुरक्षित",
            emergencyKeywords = emptyList(), // aggregated dynamically
            cancelKeywords = emptyList()
        ),
        RegionalLanguage(
            id = "hi",
            displayName = "Hindi",
            nativeScript = "हिंदी",
            localeTag = "hi-IN",
            sampleTriggerPhrase = "बचाओ बचाओ (Bachao Bachao)",
            sampleCancelPhrase = "सुरक्षित (Main Safe Hu)",
            emergencyKeywords = listOf(
                "बचाओ", "बचाओ बचाओ", "मदद", "मदद करो", "खतरा", "मुसीबत", "सहायता", "मुझे बचाओ", "पुलिस बुलाओ",
                "bachao", "bachao bachao", "madad", "madad karo", "khatra", "musibat", "sahayata", "police bulao"
            ),
            cancelKeywords = listOf("सुरक्षित", "ठीक हूँ", "मैं सुरक्षित हूँ", "सब ठीक है", "surakshit", "theek hu", "main safe hu", "sab theek hai")
        ),
        RegionalLanguage(
            id = "en",
            displayName = "English (India)",
            nativeScript = "English",
            localeTag = "en-IN",
            sampleTriggerPhrase = "help help / save me",
            sampleCancelPhrase = "i am safe / cancel",
            emergencyKeywords = listOf("help", "help me", "help help", "save me", "emergency", "call police", "police", "danger", "sos"),
            cancelKeywords = listOf("safe", "i am safe", "cancel", "stop", "all clear", "false alarm")
        ),
        RegionalLanguage(
            id = "bn",
            displayName = "Bengali",
            nativeScript = "বাংলা",
            localeTag = "bn-IN",
            sampleTriggerPhrase = "বাঁচাও বাঁচাও (Banchao)",
            sampleCancelPhrase = "নিরাপদ (Nirapod)",
            emergencyKeywords = listOf(
                "বাঁচাও", "বাঁচাও বাঁচাও", "সাহায্য করুন", "সাহায্য", "বিপদ", "পুলিশ ডাকুন", "আমাকে বাঁচাও",
                "banchao", "bachao", "sahajjo korun", "sahajjo", "bipod", "police dakun"
            ),
            cancelKeywords = listOf("নিরাপদ", "ঠিক আছি", "আমি নিরাপদ", "nirapod", "thik achi", "ami safe")
        ),
        RegionalLanguage(
            id = "mr",
            displayName = "Marathi",
            nativeScript = "मराठी",
            localeTag = "mr-IN",
            sampleTriggerPhrase = "वाचवा वाचवा (Vachva)",
            sampleCancelPhrase = "सुरक्षित (Surakshit)",
            emergencyKeywords = listOf(
                "वाचवा", "वाचवा वाचवा", "मदत करा", "मदत", "संकट", "धोका", "पोलीस बोलवा", "मला वाचवा",
                "vachva", "vachva vachva", "madat kara", "madat", "sankat", "dhoka", "police bolva"
            ),
            cancelKeywords = listOf("सुरक्षित", "ठीक आहे", "मी सुरक्षित आहे", "surakshit", "theek ahe", "mi safe ahe")
        ),
        RegionalLanguage(
            id = "te",
            displayName = "Telugu",
            nativeScript = "తెలుగు",
            localeTag = "te-IN",
            sampleTriggerPhrase = "కాపాడండి (Kapadandi)",
            sampleCancelPhrase = "సురక్షితం (Surakshitam)",
            emergencyKeywords = listOf(
                "కాపాడండి", "సహాయం చేయండి", "సహాయం", "ప్రమాదం", "ఆపద", "పోలీసులను పిలవండి", "నన్ను కాపాడండి",
                "kapadandi", "sahayam cheyandi", "sahayam", "pramadam", "apada", "police ni pilavandi"
            ),
            cancelKeywords = listOf("సురక్షితం", "క్షేమంగా ఉన్నాను", "నేను సేఫ్", "surakshitam", "kshemanga unnanu", "nenu safe")
        ),
        RegionalLanguage(
            id = "ta",
            displayName = "Tamil",
            nativeScript = "தமிழ்",
            localeTag = "ta-IN",
            sampleTriggerPhrase = "காப்பாத்துங்க (Kaappathunga)",
            sampleCancelPhrase = "பாதுகாப்பாக இருக்கிறேன்",
            emergencyKeywords = listOf(
                "காப்பாத்துங்க", "காப்பாற்று", "உதவி செய்யுங்கள்", "உதவி", "ஆபத்து", "போலீஸை கூப்பிடுங்கள்",
                "kaappathunga", "kaappaatru", "udhavi seiyungal", "udhavi", "aabathu", "police ai kooppidavum"
            ),
            cancelKeywords = listOf("பாதுகாப்பாக இருக்கிறேன்", "சேஃப்", "நிறுத்து", "pathukappaga irukiren", "naan safe", "niruthu")
        ),
        RegionalLanguage(
            id = "kn",
            displayName = "Kannada",
            nativeScript = "ಕನ್ನಡ",
            localeTag = "kn-IN",
            sampleTriggerPhrase = "ಕಾಪಾಡಿ (Kaapaadi)",
            sampleCancelPhrase = "ಸುರಕ್ಷಿತ (Surakshitha)",
            emergencyKeywords = listOf(
                "ಕಾಪಾಡಿ", "ಸಹಾಯ ಮಾಡಿ", "ಸಹಾಯ", "ಆಪತ್ತು", "ಪೊಲೀಸ್ ಕರೆಯಿರಿ", "ನನ್ನನ್ನು ಕಾಪಾಡಿ",
                "kaapaadi", "sahaya maadi", "sahaya", "aapathu", "police kariyiri"
            ),
            cancelKeywords = listOf("ಸುರಕ್ಷಿತ", "ನಾನು ಸುರಕ್ಷಿತ", "surakshitha", "naanu safe")
        ),
        RegionalLanguage(
            id = "gu",
            displayName = "Gujarati",
            nativeScript = "ગુજરાતી",
            localeTag = "gu-IN",
            sampleTriggerPhrase = "બચાવો (Bachavo)",
            sampleCancelPhrase = "હું સુરક્ષિત છું (Safe)",
            emergencyKeywords = listOf(
                "બચાવો", "મદદ કરો", "મદદ", "સંકટ", "જોખમ", "પોલીસ બોલાવો", "મને બચાવો",
                "bachavo", "madad karo", "madad", "sankat", "jokham", "police bolavo"
            ),
            cancelKeywords = listOf("સુરક્ષિત", "હું સુરક્ષિત છું", "surakshit", "hu safe chhu")
        ),
        RegionalLanguage(
            id = "pa",
            displayName = "Punjabi",
            nativeScript = "ਪੰਜਾਬੀ",
            localeTag = "pa-IN",
            sampleTriggerPhrase = "ਬਚਾਓ (Bachao)",
            sampleCancelPhrase = "ਮੈਂ ਠੀਕ ਹਾਂ (Theek Haan)",
            emergencyKeywords = listOf(
                "ਬਚਾਓ", "ਮਦਦ ਕਰੋ", "ਮਦਦ", "ਖ਼ਤਰਾ", "ਪੁਲਿਸ ਨੂੰ ਸੱਦੋ", "ਮੈਨੂੰ ਬਚਾਓ",
                "bachao", "madad karo", "madad", "khatra", "police nu saddo"
            ),
            cancelKeywords = listOf("ਸੁਰੱਖਿਅਤ", "ਮੈਂ ਠੀਕ ਹਾਂ", "surakshit", "main theek haan")
        ),
        RegionalLanguage(
            id = "ml",
            displayName = "Malayalam",
            nativeScript = "മലയാളം",
            localeTag = "ml-IN",
            sampleTriggerPhrase = "രക്ഷിക്കൂ (Rakshikku)",
            sampleCancelPhrase = "ഞാൻ സുരക്ഷിതനാണ്",
            emergencyKeywords = listOf(
                "രക്ഷിക്കൂ", "സഹായിക്കൂ", "സഹായം", "ആപത്ത്", "പോലീസിനെ വിളിക്കൂ", "എന്നെ രക്ഷിക്കൂ",
                "rakshikku", "sahayikku", "sahayam", "aabathu", "policeine vilikku"
            ),
            cancelKeywords = listOf("സുരക്ഷിതം", "ഞാൻ സുരക്ഷിതനാണ്", "surakshitham", "njan safe aanu")
        ),
        RegionalLanguage(
            id = "or",
            displayName = "Odia",
            nativeScript = "ଓଡ଼ିଆ",
            localeTag = "or-IN",
            sampleTriggerPhrase = "ବଞ୍ଚାଅ (Banchao)",
            sampleCancelPhrase = "ମୁଁ ସୁରକ୍ଷିତ (Safe)",
            emergencyKeywords = listOf(
                "ବଞ୍ଚାଅ", "ସାହାଯ୍ୟ କରନ୍ତୁ", "ସାହାଯ୍ୟ", "ବିପଦ", "ପୋଲିସ ଡାକନ୍ତୁ",
                "banchao", "sahajya karantu", "sahajya", "bipada", "police dakantu"
            ),
            cancelKeywords = listOf("ସୁରକ୍ଷିତ", "ମୁଁ ସୁରକ୍ଷିତ ଅଛି", "surakshita", "mun safe achhi")
        )
    )

    private val allEmergencyKeywords: List<String> by lazy {
        SUPPORTED_LANGUAGES.flatMap { it.emergencyKeywords }.distinct()
    }

    private val allCancelKeywords: List<String> by lazy {
        SUPPORTED_LANGUAGES.flatMap { it.cancelKeywords }.distinct()
    }

    /**
     * Cleans voice tokens preserving all international Unicode letters (\p{L}),
     * digits (\p{N}), and standard whitespace. Strips emojis and punctuation.
     */
    fun cleanVoiceText(rawText: String): String {
        return rawText.lowercase()
            .replace("[^\\p{L}\\p{N}\\s]".toRegex(), " ")
            .replace("\\s+".toRegex(), " ")
            .trim()
    }

    fun getLanguageById(id: String): RegionalLanguage {
        return SUPPORTED_LANGUAGES.find { it.id.equals(id, ignoreCase = true) }
            ?: SUPPORTED_LANGUAGES[0]
    }

    fun getTargetKeywordsForLanguage(languageId: String): List<String> {
        return if (languageId.equals("ALL", ignoreCase = true)) {
            allEmergencyKeywords
        } else {
            val selected = getLanguageById(languageId)
            (selected.emergencyKeywords + SUPPORTED_LANGUAGES.find { it.id == "en" }!!.emergencyKeywords).distinct()
        }
    }

    fun getCancelKeywordsForLanguage(languageId: String): List<String> {
        return if (languageId.equals("ALL", ignoreCase = true)) {
            allCancelKeywords
        } else {
            val selected = getLanguageById(languageId)
            (selected.cancelKeywords + SUPPORTED_LANGUAGES.find { it.id == "en" }!!.cancelKeywords).distinct()
        }
    }

    fun isEmergencyMatch(cleanText: String, languageId: String, customPhrase: String): Boolean {
        if (cleanText.isBlank()) return false

        // 1. Check custom configured trigger phrase
        val cleanCustom = cleanVoiceText(customPhrase)
        if (cleanCustom.isNotEmpty()) {
            if (cleanText.contains(cleanCustom)) return true
            val words = cleanCustom.split(" ").filter { it.isNotBlank() }
            if (words.size > 1 && words.all { cleanText.contains(it) }) return true
        }

        // 2. Check regional dictionary
        val keywords = getTargetKeywordsForLanguage(languageId)
        val textTokens = cleanText.split(" ")
        return keywords.any { kw ->
            val cleanKw = cleanVoiceText(kw)
            cleanText.contains(cleanKw) || textTokens.contains(cleanKw)
        }
    }

    fun isCancelMatch(cleanText: String, languageId: String, customCancel: String): Boolean {
        if (cleanText.isBlank()) return false

        // 1. Check custom cancel phrase
        val cleanCustom = cleanVoiceText(customCancel)
        if (cleanCustom.isNotEmpty() && cleanText.contains(cleanCustom)) return true

        // 2. Check cancel dictionary
        val cancelList = getCancelKeywordsForLanguage(languageId)
        val textTokens = cleanText.split(" ")
        return cancelList.any { kw ->
            val cleanKw = cleanVoiceText(kw)
            cleanText.contains(cleanKw) || textTokens.contains(cleanKw)
        }
    }
}
