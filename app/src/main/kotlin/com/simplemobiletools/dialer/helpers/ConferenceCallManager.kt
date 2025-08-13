package com.simplemobiletools.dialer.helpers

import android.content.Context
import android.net.Uri
import android.telecom.Call
import android.telecom.TelecomManager
import com.simplemobiletools.dialer.models.SOSContact

import android.os.Handler
import android.os.Looper

object ConferenceCallManager {
    private lateinit var context: Context
    private lateinit var numbersToCall: List<SOSContact>
    private val telecomManager by lazy { context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager }
    private val activeCalls = mutableListOf<Call>()
    private var callIndex = 0
    private val handler = Handler(Looper.getMainLooper())
    private var timeoutRunnable: Runnable? = null

    private val callCallback = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            when (state) {
                Call.STATE_ACTIVE -> {
                    handler.removeCallbacks(timeoutRunnable!!)
                    activeCalls.add(call)
                    call.unregisterCallback(this)
                    if (activeCalls.size == numbersToCall.size) {
                        mergeCalls()
                    } else {
                        placeNextCall()
                    }
                }
                Call.STATE_DISCONNECTED, Call.STATE_REJECTED -> {
                    handler.removeCallbacks(timeoutRunnable!!)
                    call.unregisterCallback(this)
                    placeNextCall()
                }
            }
        }
    }

    fun start(context: Context, numbersToCall: List<SOSContact>) {
        this.context = context
        this.numbersToCall = numbersToCall
        activeCalls.clear()
        callIndex = 0
        if (numbersToCall.isNotEmpty()) {
            placeNextCall()
        }
    }

    fun registerCallback(call: Call) {
        call.registerCallback(callCallback)
    }

    private fun placeNextCall() {
        if (callIndex < numbersToCall.size) {
            val number = numbersToCall[callIndex].number
            val uri = Uri.fromParts("tel", number, null)
            telecomManager.placeCall(uri, null)
            callIndex++

            timeoutRunnable = Runnable {
                placeNextCall()
            }
            handler.postDelayed(timeoutRunnable!!, 15000)
        }
    }

    private fun mergeCalls() {
        if (activeCalls.size < 2) {
            return
        }
        val firstCall = activeCalls.first()
        val conferenceableCalls = activeCalls.drop(1)
        conferenceableCalls.forEach {
            firstCall.conference(it)
        }
    }
}
