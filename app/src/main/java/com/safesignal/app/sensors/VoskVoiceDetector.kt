package com.safesignal.app.sensors

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import org.vosk.android.StorageService
import java.io.File
import java.io.IOException

class VoskVoiceDetector(
    private val context: Context,
    private val onTriggerPhraseDetected: (String) -> Unit,
    private val onCancelPhraseDetected: (String) -> Unit
) : RecognitionListener {

    private val TAG = "VoskVoiceDetector"
    private var model: Model? = null
    private var speechService: SpeechService? = null
    private val gson = Gson()

    private var targetTriggerPhrase: String = "help help"
    private var targetCancelPhrase: String = "i am safe"
    private var isListening = false

    fun updatePhrases(triggerPhrase: String, cancelPhrase: String) {
        targetTriggerPhrase = triggerPhrase.trim().lowercase()
        targetCancelPhrase = cancelPhrase.trim().lowercase()
        Log.d(TAG, "Updated phrases: Trigger='$targetTriggerPhrase', Cancel='$targetCancelPhrase'")
    }

    fun initAndStart(onReady: (() -> Unit)? = null) {
        if (isListening) return

        // Unpack lightweight offline English model from assets if not already unpacked
        StorageService.unpack(
            context,
            "model-en-us",
            "models",
            { unpackedModel: Model ->
                this.model = unpackedModel
                startListening()
                onReady?.invoke()
            },
            { exception: IOException ->
                Log.e(TAG, "Failed to unpack Vosk offline model: ${exception.message}")
            }
        )
    }

    private fun startListening() {
        val currentModel = model ?: return
        try {
            val recognizer = Recognizer(currentModel, 16000.0f)
            speechService = SpeechService(recognizer, 16000.0f)
            speechService?.startListening(this)
            isListening = true
            Log.d(TAG, "Vosk offline voice recognition started successfully.")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting Vosk SpeechService: ${e.message}")
        }
    }

    fun stop() {
        try {
            speechService?.stop()
            speechService?.shutdown()
            speechService = null
            isListening = false
            Log.d(TAG, "Vosk voice recognition stopped.")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping Vosk SpeechService: ${e.message}")
        }
    }

    override fun onPartialResult(hypothesis: String?) {
        hypothesis?.let { checkHypothesisText(it) }
    }

    override fun onResult(hypothesis: String?) {
        hypothesis?.let { checkHypothesisText(it) }
    }

    override fun onFinalResult(hypothesis: String?) {
        hypothesis?.let { checkHypothesisText(it) }
    }

    override fun onError(exception: Exception?) {
        Log.e(TAG, "Vosk recognition error: ${exception?.message}")
    }

    override fun onTimeout() {
        Log.d(TAG, "Vosk recognition timed out, restarting listener...")
        if (isListening) {
            stop()
            startListening()
        }
    }

    private fun checkHypothesisText(jsonResult: String) {
        try {
            val jsonObject = gson.fromJson(jsonResult, JsonObject::class.java)
            val rawText = when {
                jsonObject.has("text") -> jsonObject.get("text").asString
                jsonObject.has("partial") -> jsonObject.get("partial").asString
                else -> ""
            }.trim().lowercase()

            if (rawText.isEmpty()) return

            Log.d(TAG, "Vosk heard audio tokens: '$rawText'")

            val cleanText = rawText.replace("[^a-zA-Z0-9\\s]".toRegex(), " ").replace("\\s+".toRegex(), " ").trim()
            val cleanTrigger = targetTriggerPhrase.lowercase().replace("[^a-zA-Z0-9\\s]".toRegex(), " ").replace("\\s+".toRegex(), " ").trim()
            val cleanCancel = targetCancelPhrase.lowercase().replace("[^a-zA-Z0-9\\s]".toRegex(), " ").replace("\\s+".toRegex(), " ").trim()

            if (cleanTrigger.isEmpty()) return

            // 1. Cancel Check First
            val isCancelMatched = cleanCancel.isNotEmpty() && (cleanText.contains(cleanCancel) || cleanText.contains("safe") || cleanText.contains("cancel"))
            if (isCancelMatched) {
                Log.i(TAG, "✅ Vosk Cancel phrase matched: '$cleanText'")
                onCancelPhraseDetected(cleanText)
                return
            }

            // 2. Strict User-Configured Trigger Match
            val triggerWords = cleanTrigger.split(" ").filter { it.isNotBlank() }
            val isAllTriggerWordsPresent = triggerWords.size > 1 && triggerWords.all { cleanText.contains(it) }

            if (cleanText.contains(cleanTrigger) || isAllTriggerWordsPresent) {
                Log.w(TAG, "🚨 Vosk User Trigger phrase matched: '$cleanTrigger' in '$cleanText'")
                onTriggerPhraseDetected(cleanText)
            } else {
                Log.d(TAG, "Vosk heard '$cleanText', ignoring as it does not match '$cleanTrigger'")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse Vosk JSON: ${e.message}")
        }
    }
}
