package com.movsvc.recording

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.util.Log
import com.facebook.react.bridge.*
import com.facebook.react.modules.core.DeviceEventManagerModule.RCTDeviceEventEmitter

class ScreenRecorderModule(reactContext: ReactApplicationContext) :
    ReactContextBaseJavaModule(reactContext), ActivityEventListener {

    private val REQUEST_CODE_SCREEN_CAPTURE = 4242
    
    // Note: We don't use the 'pendingResolve' Promise for MediaProjection results
    // We send results via React Native Events (RCTDeviceEventEmitter)
    // private var pendingResolve: Promise? = null 

    init {
        // Register this module to listen for Activity results (like the MediaProjection dialog result)
        reactContext.addActivityEventListener(this)
    }

    override fun getName(): String = "ScreenRecorder"

    @ReactMethod
    fun startScreenRecording() {
        val activity: Activity? = currentActivity
        if (activity == null) {
            sendError("Activity not available")
            return
        }
        try {
            // Get the system service to manage screen projection
            val mediaProjectionManager = activity.getSystemService(android.content.Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            
            // Create the system intent that triggers the "Start capturing" dialog
            val intent = mediaProjectionManager.createScreenCaptureIntent()
            
            // Start the activity expecting a result (the user's permission)
            activity.startActivityForResult(intent, REQUEST_CODE_SCREEN_CAPTURE)
        } catch (e: Exception) {
            sendError(e.message ?: "unknown")
        }
    }

    @ReactMethod
    fun stopScreenRecording() {
        val ctx = reactApplicationContext
        // Create an intent to stop the recording service
        val stopIntent = Intent(ctx, RecordingService::class.java).apply {
            action = RecordingService.ACTION_STOP
        }
        ctx.startService(stopIntent)
    }

    private fun sendEvent(eventName: String, params: WritableMap?) {
        reactApplicationContext
            .getJSModule(RCTDeviceEventEmitter::class.java)
            .emit(eventName, params)
    }

    private fun sendError(message: String) {
        val map = Arguments.createMap()
        map.putString("message", message)
        sendEvent("onRecordingError", map)
    }

    override fun onActivityResult(activity: Activity?, requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode != REQUEST_CODE_SCREEN_CAPTURE) return

        if (resultCode != Activity.RESULT_OK || data == null) {
            sendError("Screen capture permission denied")
            return
        }

        // Permission granted, now start the recording service
        try {
            val ctx = reactApplicationContext
            val serviceIntent = Intent(ctx, RecordingService::class.java).apply {
                action = RecordingService.ACTION_START
                // Pass the permission result code and intent data to the service
                putExtra(RecordingService.EXTRA_RESULT_CODE, resultCode)
                putExtra(RecordingService.EXTRA_RESULT_INTENT, data)
            }
            // Use startService to launch the Foreground Service
            ctx.startService(serviceIntent)
            
            // Notify JS that recording has started
            val map = Arguments.createMap()
            sendEvent("onRecordingStarted", map)
        } catch (e: Exception) {
            sendError(e.message ?: "start service failed")
        }
    }

    override fun onNewIntent(intent: Intent?) {
        // no-op
    }
}