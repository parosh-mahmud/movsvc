// ScreenRecorderModule.kt
package com.screenrecorderapp.recording

import android.app.Activity
import android.content.Intent
import android.util.Log
import com.facebook.react.bridge.*
import com.facebook.react.modules.core.DeviceEventManagerModule.RCTDeviceEventEmitter

class ScreenRecorderModule(reactContext: ReactApplicationContext) :
    ReactContextBaseJavaModule(reactContext), ActivityEventListener {

    private val REQUEST_CODE_SCREEN_CAPTURE = 4242
    private var pendingResolve: Promise? = null

    init {
        reactContext.addActivityEventListener(this)
    }

    override fun getName(): String = "ScreenRecorder"

    @ReactMethod
    fun startScreenRecording() {
        val activity: Activity? = reactApplicationContext.currentActivity
        if (activity == null) {
            sendError("Activity not available")
            return
        }
        try {
            val mediaProjectionManager = activity.getSystemService(android.content.Context.MEDIA_PROJECTION_SERVICE) as android.media.projection.MediaProjectionManager
            val intent = mediaProjectionManager.createScreenCaptureIntent()
            activity.startActivityForResult(intent, REQUEST_CODE_SCREEN_CAPTURE)
        } catch (e: Exception) {
            Log.e("ScreenRecorder", "startScreenRecording error", e)
            sendError(e.message ?: "unknown")
        }
    }

    @ReactMethod
    fun stopScreenRecording() {
        val ctx = reactApplicationContext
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

    override fun onActivityResult(activity: Activity, requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode != REQUEST_CODE_SCREEN_CAPTURE) return

        if (resultCode != Activity.RESULT_OK || data == null) {
            sendError("Screen capture permission denied")
            return
        }

        // Start the recording service with projection permission data
        try {
            val ctx = reactApplicationContext
            val serviceIntent = Intent(ctx, RecordingService::class.java).apply {
                action = RecordingService.ACTION_START
                putExtra(RecordingService.EXTRA_RESULT_CODE, resultCode)
                putExtra(RecordingService.EXTRA_RESULT_INTENT, data)
            }
            ctx.startService(serviceIntent)
            val map = Arguments.createMap()
            sendEvent("onRecordingStarted", map)
        } catch (e: Exception) {
            Log.e("ScreenRecorder", "Failed to start service", e)
            sendError(e.message ?: "start service failed")
        }
    }

    override fun onNewIntent(intent: Intent) {
        // no-op
    }
}
