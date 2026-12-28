package com.example.telecom

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.DisconnectCause
import android.telecom.InCallService
import android.telecom.TelecomManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TelecomCallSnapshot(
    val phone: String,
    val displayName: String,
    val state: Int,
    val isIncoming: Boolean,
    val isConnected: Boolean,
    val isHold: Boolean,
    val isMuted: Boolean,
    val isSpeaker: Boolean,
    val connectTimeMillis: Long
)

object OretmCallManager {
    private var inCallService: InCallService? = null
    private var activeCall: Call? = null

    private val _currentCall = MutableStateFlow<TelecomCallSnapshot?>(null)
    val currentCall: StateFlow<TelecomCallSnapshot?> = _currentCall.asStateFlow()

    private val _isServiceBound = MutableStateFlow(false)
    val isServiceBound: StateFlow<Boolean> = _isServiceBound.asStateFlow()

    private val _debugEvents = MutableStateFlow<List<String>>(emptyList())
    val debugEvents: StateFlow<List<String>> = _debugEvents.asStateFlow()

    private val _busyDisconnectPhone = MutableStateFlow<String?>(null)
    val busyDisconnectPhone: StateFlow<String?> = _busyDisconnectPhone.asStateFlow()

    fun consumeBusyDisconnect() { _busyDisconnectPhone.value = null }

    private val callCallback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            logEvent("Call.onStateChanged -> ${stateName(state)}")
            publishSnapshot(call, state)
        }

        override fun onDetailsChanged(call: Call, details: Call.Details) {
            publishSnapshot(call, callStateCompat(call))
        }
    }

    fun attachService(service: InCallService) {
        inCallService = service
        _isServiceBound.value = true
        logEvent("OretmInCallService bound")
    }

    fun detachService() {
        inCallService = null
        _isServiceBound.value = false
        logEvent("OretmInCallService unbound")
    }

    fun onCallAdded(call: Call) {
        activeCall?.unregisterCallback(callCallback)
        activeCall = call
        call.registerCallback(callCallback)
        val state = callStateCompat(call)
        logEvent("Call added: ${extractPhone(call)} (${stateName(state)})")
        publishSnapshot(call, state)
    }

    fun onCallRemoved(call: Call) {
        call.unregisterCallback(callCallback)
        val phone = extractPhone(call)
        val cause = call.details?.disconnectCause?.code
        if (cause == DisconnectCause.BUSY && phone != "Hidden") {
            _busyDisconnectPhone.value = phone
            logEvent("DisconnectCause.BUSY -> $phone")
        }
        if (activeCall == call) {
            activeCall = null
            _currentCall.value = null
            logEvent("Call removed")
        }
    }

    fun onAudioStateChanged(audioState: CallAudioState?) {
        val current = _currentCall.value ?: return
        if (audioState == null) return
        _currentCall.value = current.copy(
            isMuted = audioState.isMuted,
            isSpeaker = (audioState.route and CallAudioState.ROUTE_SPEAKER) != 0
        )
    }

    fun answer() {
        activeCall?.let {
            runCatching {
                it.answer(0)
                logEvent("telecom.answer()")
            }.onFailure { err -> logEvent("telecom.answer failed: ${err.message}") }
        }
    }

    fun disconnect() {
        activeCall?.let { call ->
            runCatching {
                if (callStateCompat(call) == Call.STATE_RINGING) {
                    call.reject(false, null)
                    logEvent("telecom.reject()")
                } else {
                    call.disconnect()
                    logEvent("telecom.disconnect()")
                }
            }.onFailure { err -> logEvent("telecom.disconnect failed: ${err.message}") }
        }
    }

    fun rejectWithMessage(message: String) {
        activeCall?.let {
            runCatching {
                it.reject(true, message)
                logEvent("telecom.rejectWithMessage()")
            }.onFailure { err -> logEvent("telecom.rejectWithMessage failed: ${err.message}") }
        }
    }

    fun toggleHold() {
        val call = activeCall ?: return
        runCatching {
            if (callStateCompat(call) == Call.STATE_HOLDING) {
                call.unhold()
                logEvent("telecom.unhold()")
            } else {
                call.hold()
                logEvent("telecom.hold()")
            }
        }.onFailure { err -> logEvent("telecom.toggleHold failed: ${err.message}") }
    }

    fun setMuted(muted: Boolean) {
        runCatching {
            inCallService?.setMuted(muted)
            _currentCall.update { it?.copy(isMuted = muted) }
            logEvent("telecom.setMuted($muted)")
        }.onFailure { err -> logEvent("telecom.setMuted failed: ${err.message}") }
    }

    fun setSpeaker(speaker: Boolean) {
        runCatching {
            val route = if (speaker) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_WIRED_OR_EARPIECE
            inCallService?.setAudioRoute(route)
            _currentCall.update { it?.copy(isSpeaker = speaker) }
            logEvent("telecom.setAudioRoute(speaker=$speaker)")
        }.onFailure { err -> logEvent("telecom.setAudioRoute failed: ${err.message}") }
    }

    fun playDtmf(digit: Char) {
        activeCall?.let {
            runCatching {
                it.playDtmfTone(digit)
                it.stopDtmfTone()
                logEvent("telecom.playDtmf($digit)")
            }.onFailure { err -> logEvent("telecom.playDtmf failed: ${err.message}") }
        }
    }

    @SuppressLint("MissingPermission")
    fun placeCall(context: Context, rawPhone: String): PlaceCallResult {
        val clean = rawPhone.trim()
        if (clean.isEmpty()) return PlaceCallResult.EMPTY
        val uri = Uri.fromParts("tel", clean, null)
        val isDefault = SystemPhoneDataSource.isDefaultDialer(context)
        val hasCallPhone = SystemPhoneDataSource.hasCallPhonePermission(context)

        if (isDefault && hasCallPhone) {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            if (tm != null) {
                return runCatching {
                    val extras = Bundle().apply {
                        putBoolean(TelecomManager.EXTRA_START_CALL_WITH_SPEAKERPHONE, false)
                    }
                    tm.placeCall(uri, extras)
                    logEvent("TelecomManager.placeCall($clean)")
                    PlaceCallResult.PLACED_VIA_TELECOM
                }.getOrElse { err ->
                    logEvent("TelecomManager.placeCall failed: ${err.message}")
                    fallbackIntentCall(context, uri, hasCallPhone)
                }
            }
        }
        return fallbackIntentCall(context, uri, hasCallPhone)
    }

    private fun fallbackIntentCall(context: Context, uri: Uri, hasCallPhone: Boolean): PlaceCallResult {
        val action = if (hasCallPhone) Intent.ACTION_CALL else Intent.ACTION_DIAL
        val intent = Intent(action, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            logEvent("Fallback Intent($action)")
            if (hasCallPhone) PlaceCallResult.PLACED_VIA_ACTION_CALL else PlaceCallResult.OPENED_SYSTEM_DIALER
        }.getOrElse {
            logEvent("Fallback call intent failed: ${it.message}")
            PlaceCallResult.FAILED
        }
    }

    fun logEvent(msg: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        _debugEvents.update { (listOf("[$time] $msg") + it).take(30) }
    }

    fun clearDebugEvents() {
        _debugEvents.value = emptyList()
    }

    private fun publishSnapshot(call: Call, state: Int) {
        val phone = extractPhone(call)
        val displayName = call.details?.callerDisplayName?.takeIf { it.isNotBlank() } ?: phone
        val audio = inCallService?.callAudioState
        _currentCall.value = TelecomCallSnapshot(
            phone = phone,
            displayName = displayName,
            state = state,
            isIncoming = state == Call.STATE_RINGING,
            isConnected = state == Call.STATE_ACTIVE || state == Call.STATE_HOLDING,
            isHold = state == Call.STATE_HOLDING,
            isMuted = audio?.isMuted ?: false,
            isSpeaker = ((audio?.route ?: 0) and CallAudioState.ROUTE_SPEAKER) != 0,
            connectTimeMillis = call.details?.connectTimeMillis ?: System.currentTimeMillis()
        )
    }

    private fun extractPhone(call: Call): String =
        call.details?.handle?.schemeSpecificPart?.takeIf { it.isNotBlank() } ?: "Hidden"

    @Suppress("DEPRECATION")
    private fun callStateCompat(call: Call): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            call.details?.state ?: Call.STATE_NEW
        } else {
            call.state
        }

    private fun stateName(state: Int): String = when (state) {
        Call.STATE_NEW -> "NEW"
        Call.STATE_DIALING -> "DIALING"
        Call.STATE_RINGING -> "RINGING"
        Call.STATE_HOLDING -> "HOLDING"
        Call.STATE_ACTIVE -> "ACTIVE"
        Call.STATE_DISCONNECTED -> "DISCONNECTED"
        Call.STATE_CONNECTING -> "CONNECTING"
        Call.STATE_DISCONNECTING -> "DISCONNECTING"
        else -> "STATE_$state"
    }

    enum class PlaceCallResult {
        PLACED_VIA_TELECOM,
        PLACED_VIA_ACTION_CALL,
        OPENED_SYSTEM_DIALER,
        EMPTY,
        FAILED
    }
}
