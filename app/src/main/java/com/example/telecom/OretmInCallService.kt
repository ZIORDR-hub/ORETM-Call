package com.example.telecom

import android.content.Intent
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import com.example.MainActivity

class OretmInCallService : InCallService() {
    override fun onCreate() {
        super.onCreate()
        OretmCallManager.attachService(this)
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        OretmCallManager.onCallAdded(call)
        // Immediately launch our custom ORETM fullscreen call UI
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            )
            putExtra(EXTRA_FROM_INCALL_SERVICE, true)
        }
        runCatching { startActivity(intent) }
            .onFailure { OretmCallManager.logEvent("Launch InCall UI failed: ${it.message}") }
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        OretmCallManager.onCallRemoved(call)
    }

    @Deprecated("Deprecated in Java")
    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
        OretmCallManager.onAudioStateChanged(audioState)
    }

    override fun onDestroy() {
        OretmCallManager.detachService()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_FROM_INCALL_SERVICE = "extra_from_incall_service"
    }
}
