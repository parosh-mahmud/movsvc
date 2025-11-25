package com.movsvc.recording

import android.app.*
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.facebook.react.bridge.Arguments
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class RecordingService : Service() {

    companion object {
        const val TAG = "RecordingService"
        const val ACTION_START = "com.movsvc.ACTION_START_RECORDING"
        const val ACTION_STOP = "com.movsvc.ACTION_STOP_RECORDING"
        const val EXTRA_RESULT_CODE = "extra_result_code"
        const val EXTRA_RESULT_INTENT = "extra_result_intent"
        const val CHANNEL_ID = "recording_channel"
    }

    private var mediaProjection: MediaProjection? = null
    private var mediaRecorder: MediaRecorder? = null
    private var projectionManager: MediaProjectionManager? = null
    private var outputFile: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_START) {
            val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
            // Use getParcelableExtra<Intent> to retrieve the projection intent data
            @Suppress("DEPRECATION")
            val resultData = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(EXTRA_RESULT_INTENT, Intent::class.java)
            } else {
                intent.getParcelableExtra(EXTRA_RESULT_INTENT)
            }
            
            if (resultData != null) startRecording(resultCode, resultData)
            else {
                sendError("No projection data")
                stopSelf()
            }
        } else if (action == ACTION_STOP) {
            stopRecording()
        }
        return START_NOT_STICKY
    }

    private fun startRecording(resultCode: Int, data: Intent) {
        try {
            // 1. Setup file path
            val now = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "screen_record_$now.mp4"
            // Saves to app-private external storage (safer permissions-wise)
            val outputDir = getExternalFilesDir(Environment.DIRECTORY_MOVIES) 
            val outFile = File(outputDir, fileName)
            outputFile = outFile.absolutePath

            // 2. Setup MediaRecorder
            mediaRecorder = MediaRecorder().apply {
                // IMPORTANT: Audio source MUST be set first if included
                setAudioSource(MediaRecorder.AudioSource.MIC) 
                setVideoSource(MediaRecorder.VideoSource.SURFACE)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setOutputFile(outputFile)
                setVideoEncoder(MediaRecorder.VideoEncoder.H264)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                // Set fixed resolution. You may want to detect screen size dynamically
                setVideoSize(1280, 720) 
                setVideoEncodingBitRate(5 * 1000 * 1000) // 5 Mbps
                setVideoFrameRate(30)
                prepare()
            }

            // 3. Setup MediaProjection and Virtual Display
            mediaProjection = projectionManager?.getMediaProjection(resultCode, data)
            // Creates a virtual display that mirrors the screen content to the MediaRecorder's surface
            val virtualDisplay = mediaProjection?.createVirtualDisplay(
                "ScreenRecording",
                1280, 720, resources.displayMetrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                mediaRecorder?.surface, null, null
            )

            // 4. Start recording and foreground service
            mediaRecorder?.start()
            startForegroundWithNotification()
        } catch (e: Exception) {
            Log.e(TAG, "startRecording failed", e)
            sendError(e.message ?: "startRecording exception")
            stopSelf()
        }
    }

    private fun stopRecording() {
        try {
            // Stop and release resources in order
            mediaRecorder?.stop()
            mediaRecorder?.reset()
            mediaRecorder?.release()
            mediaRecorder = null

            mediaProjection?.stop()
            mediaProjection = null

            // Notify JS with file path
            val map = Arguments.createMap()
            map.putString("filePath", outputFile)
            sendEventToJS("onRecordingStopped", map)
        } catch (e: Exception) {
            Log.e(TAG, "stopRecording error", e)
            // Note: sendError will use the old ReactContext if available, which might be null
            sendError(e.message ?: "stopRecording exception") 
        } finally {
            stopForeground(true)
            stopSelf()
        }
    }

    private fun sendError(message: String) {
        val map = Arguments.createMap()
        map.putString("message", message)
        sendEventToJS("onRecordingError", map)
    }

    private fun sendEventToJS(eventName: String, params: com.facebook.react.bridge.WritableMap) {
        // Safely access the current React Context to send the event back to JavaScript
        val reactContext = (application as? com.facebook.react.ReactApplication)?.reactNativeHost?.reactInstanceManager?.currentReactContext
        reactContext?.getJSModule(com.facebook.react.modules.core.DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            ?.emit(eventName, params)
    }

    private fun startForegroundWithNotification() {
        // Intent to return user to the app when they tap the notification
        // Ensure you replace com.movsvc.MainActivity::class.java with your actual MainActivity path if different
        val notificationIntent = Intent(this, com.movsvc.MainActivity::class.java)
        
        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
        val pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, pendingIntentFlags)
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Recording in progress")
            .setContentText("Screen and microphone are active. Tap to open the app.")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now) // Use a proper icon here (e.g., R.drawable.ic_record)
            .setContentIntent(pendingIntent)
            .setOngoing(true) // Ensures the notification cannot be swiped away
            .build()
            
        // Start the service as a Foreground Service with ID 1
        startForeground(1, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            // IMPORTANT: Use IMPORTANCE_LOW to minimize distraction, as required for persistent recording notifications
            val channel = NotificationChannel(CHANNEL_ID, "Screen recording", NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(channel)
        }
    }
}