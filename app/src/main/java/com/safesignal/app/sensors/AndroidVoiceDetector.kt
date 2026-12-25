package com.safesignal.app.sensors

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

class AndroidVoiceDetector(
    private val context: Context,
    private val onTriggerPhraseDetected: (String) -> Unit,
    private val onCancelPhraseDetected: (String) -> Unit
) : RecognitionListener {

    private val TAG = "AndroidVoiceDetector"
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListening = false
    private val mainHandler = Handler(Looper.getMainLooper())

    private var targetTriggerPhrase: String = "help help"
    private var targetCancelPhrase: String = "i am safe"
    private var selectedLanguageId: String = "ALL"

    fun updatePhrases(triggerPhrase: String, cancelPhrase: String) {
        if (triggerPhrase.isNotBlank()) targetTriggerPhrase = triggerPhrase.trim().lowercase()
        if (cancelPhrase.isNotBlank()) targetCancelPhrase = cancelPhrase.trim().lowercase()
        Log.d(TAG, "Updated Voice Detector phrases: Trigger='$targetTriggerPhrase', Cancel='$targetCancelPhrase', Lang='$selectedLanguageId'")
    }

    fun updateLanguage(languageId: String) {
        selectedLanguageId = languageId
        Log.d(TAG, "Updated Voice Detector language: $languageId")
    }

    fun startListening() {
        if (isListening) return

        mainHandler.post {
            try {
                if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                    Log.e(TAG, "Speech recognition not available on this Android device.")
                    return@post
                }

                destroyRecognizer()
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(this@AndroidVoiceDetector)
                }

                val targetLang = RegionalLanguageManager.getLanguageById(selectedLanguageId)
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                    putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                    if (selectedLanguageId != "ALL") {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, targetLang.localeTag)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, targetLang.localeTag)
                    }
                }

                speechRecognizer?.startListening(intent)
                isListening = true
                Log.i(TAG, "✅ Continuous Multi-lingual Voice Safety Ear Activated ($selectedLanguageId).")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start speech recognition: ${e.message}")
            }
        }
    }

    fun stop() {
        mainHandler.post {
            isListening = false
            destroyRecognizer()
            Log.i(TAG, "Voice recognition stopped.")
        }
    }

    private fun destroyRecognizer() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
            speechRecognizer = null
        } catch (e: Exception) {
            Log.e(TAG, "Error destroying speech recognizer: ${e.message}")
        }
    }

    private fun restartListening(delayMs: Long = 300L) {
        if (!isListening) return

        mainHandler.removeCallbacksAndMessages(null)
        mainHandler.postDelayed({
            if (isListening) {
                try {
                    destroyRecognizer()
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                        setRecognitionListener(this@AndroidVoiceDetector)
                    }
                    val targetLang = RegionalLanguageManager.getLanguageById(selectedLanguageId)
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                        if (selectedLanguageId != "ALL") {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, targetLang.localeTag)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, targetLang.localeTag)
                        }
                    }
                    speechRecognizer?.startListening(intent)
                } catch (e: Exception) {
                    Log.e(TAG, "Error restarting speech listener: ${e.message}")
                    mainHandler.postDelayed({ if (isListening) restartListening(1000L) }, 1000L)
                }
            }
        }, delayMs)
    }

    override fun onResults(results: Bundle?) {
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        matches?.forEach { text ->
            processHeardText(text)
        }
        restartListening(200L)
    }

    override fun onPartialResults(partialResults: Bundle?) {
        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        matches?.forEach { text ->
            processHeardText(text)
        }
    }

    private fun processHeardText(rawText: String) {
        val cleanText = RegionalLanguageManager.cleanVoiceText(rawText)
        if (cleanText.isEmpty()) return

        Log.d(TAG, "🎙️ Speech heard: '$cleanText'")

        // 1. Check Cancel first (in selected or all regional languages + custom cancel)
        if (RegionalLanguageManager.isCancelMatch(cleanText, selectedLanguageId, targetCancelPhrase)) {
            Log.i(TAG, "✅ Regional Voice Cancel Phrase matched: '$cleanText'")
            onCancelPhraseDetected(cleanText)
            return
        }

        // 2. Check Emergency Triggers (in selected or all regional languages + custom trigger)
        if (RegionalLanguageManager.isEmergencyMatch(cleanText, selectedLanguageId, targetTriggerPhrase)) {
            Log.w(TAG, "🚨 Multi-lingual Emergency Voice Trigger Confirmed: '$cleanText'")
            onTriggerPhraseDetected(cleanText)
        }
    }

    override fun onError(error: Int) {
        Log.d(TAG, "Speech recognition event/error code: $error")
        when (error) {
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                restartListening(1000L)
            }
            else -> {
                restartListening(300L)
            }
        }
    }

    override fun onEndOfSpeech() {
        restartListening(200L)
    }

    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}
}
