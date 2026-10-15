package com.safesignal.app.camera

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

class EvidenceVideoRecorder(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val onChunkSaved: (File, Int) -> Unit
) {

    private val TAG = "EvidenceVideoRecorder"
    private var videoCapture: VideoCapture<Recorder>? = null
    private var activeRecording: Recording? = null
    private var isRecording = false
    private var chunkIndex = 0
    private var chunkTimerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    val CHUNK_DURATION_MS = 30_000L // 30 seconds chunks

    @SuppressLint("MissingPermission")
    fun startRecording(alertId: String) {
        if (isRecording) return
        isRecording = true
        chunkIndex = 0

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()

                // High compression quality (SD 480p or 720p) for faster emergency cloud uploads
                val recorder = Recorder.Builder()
                    .setQualitySelector(QualitySelector.from(Quality.SD, FallbackStrategy.lowerQualityOrHigherThan(Quality.SD)))
                    .build()

                videoCapture = VideoCapture.withOutput(recorder)

                // Choose back camera (or front if back not available)
                val cameraSelector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } else {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                }

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    videoCapture
                )

                Log.d(TAG, "CameraX successfully bound to lifecycle.")
                recordNextChunk(alertId)

            } catch (e: Exception) {
                Log.e(TAG, "Failed to bind CameraX lifecycle: ${e.message}")
            }
        }, ContextCompat.getMainExecutor(context))
    }

    @SuppressLint("MissingPermission")
    private fun recordNextChunk(alertId: String) {
        if (!isRecording) return

        val capture = videoCapture ?: return
        val currentChunkNum = chunkIndex++

        val outputDir = File(context.filesDir, "evidence_records").apply { mkdirs() }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
        val videoFile = File(outputDir, "evidence_${alertId}_chunk_${currentChunkNum}_${timeStamp}.mp4")

        val fileOutputOptions = FileOutputOptions.Builder(videoFile).build()

        try {
            val pendingRecording = capture.output
                .prepareRecording(context, fileOutputOptions)
                .withAudioEnabled()

            activeRecording = pendingRecording.start(ContextCompat.getMainExecutor(context)) { recordEvent ->
                when (recordEvent) {
                    is VideoRecordEvent.Start -> {
                        Log.d(TAG, "Started recording chunk #$currentChunkNum")
                    }
                    is VideoRecordEvent.Finalize -> {
                        if (!recordEvent.hasError()) {
                            Log.i(TAG, "Chunk #$currentChunkNum completed successfully: ${videoFile.absolutePath}")
                            onChunkSaved(videoFile, currentChunkNum)
                        } else {
                            Log.e(TAG, "Video recording chunk error: ${recordEvent.error}")
                        }

                        // Seamlessly schedule next chunk if still active
                        if (isRecording) {
                            recordNextChunk(alertId)
                        }
                    }
                }
            }

            // Schedule chunk rotation after CHUNK_DURATION_MS
            chunkTimerJob?.cancel()
            chunkTimerJob = scope.launch {
                delay(CHUNK_DURATION_MS)
                if (isRecording) {
                    Log.d(TAG, "Rotating video chunk...")
                    activeRecording?.stop()
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to start recording chunk: ${e.message}")
        }
    }

    fun stopRecording() {
        if (!isRecording) return
        isRecording = false
        chunkTimerJob?.cancel()
        try {
            activeRecording?.stop()
            activeRecording = null
            Log.d(TAG, "Evidence recording stopped.")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping active recording: ${e.message}")
        }
    }
}
