package com.facetime.app.network

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.*
import java.util.concurrent.TimeUnit

class SignalingClient(private val serverUrl: String = "wss://YOUR-APP-NAME.up.railway.app") {
    private var webSocket: WebSocket? = null
    private val gson = Gson()
    private val client = OkHttpClient.Builder()
        .pingInterval(30, TimeUnit.SECONDS)
        .build()

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val _incomingCall = MutableStateFlow<String?>(null)
    val incomingCall: StateFlow<String?> = _incomingCall

    private val _callAccepted = MutableStateFlow(false)
    val callAccepted: StateFlow<Boolean> = _callAccepted

    private val _videoFrame = MutableStateFlow<ByteArray?>(null)
    val videoFrame: StateFlow<ByteArray?> = _videoFrame

    var onIceCandidate: ((String) -> Unit)? = null
    var onOffer: ((String) -> Unit)? = null
    var onAnswer: ((String) -> Unit)? = null

    fun connect() {
        val request = Request.Builder().url(serverUrl).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket connected")
                _connectionState.value = ConnectionState.CONNECTED
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleMessage(text)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket error", t)
                _connectionState.value = ConnectionState.DISCONNECTED
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closing: $reason")
                _connectionState.value = ConnectionState.DISCONNECTED
            }
        })
    }

    private fun handleMessage(message: String) {
        try {
            val json = gson.fromJson(message, JsonObject::class.java)
            val type = json.get("type")?.asString ?: return

            when (type) {
                "connected" -> {
                    Log.d(TAG, "Client ID received: ${json.get("clientId")?.asString}")
                }
                "incoming_call" -> {
                    val from = json.get("from")?.asString ?: "Unknown"
                    _incomingCall.value = from
                }
                "call_accepted" -> {
                    _callAccepted.value = true
                }
                "call_ended" -> {
                    _callAccepted.value = false
                    _incomingCall.value = null
                }
                "video_frame" -> {
                    val data = json.get("data")?.asString
                    if (data != null) {
                        val bytes = android.util.Base64.decode(data, android.util.Base64.DEFAULT)
                        _videoFrame.value = bytes
                    }
                }
                "ice_candidate" -> {
                    val candidate = json.get("candidate")?.asString
                    if (candidate != null) {
                        onIceCandidate?.invoke(candidate)
                    }
                }
                "offer" -> {
                    val sdp = json.get("sdp")?.asString
                    if (sdp != null) {
                        onOffer?.invoke(sdp)
                    }
                }
                "answer" -> {
                    val sdp = json.get("sdp")?.asString
                    if (sdp != null) {
                        onAnswer?.invoke(sdp)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling message", e)
        }
    }

    fun makeCall(phoneNumber: String) {
        val json = JsonObject().apply {
            addProperty("type", "call")
            addProperty("to", phoneNumber)
            addProperty("from", "android_user")
        }
        sendMessage(json.toString())
    }

    fun acceptCall(callId: String) {
        val json = JsonObject().apply {
            addProperty("type", "accept")
            addProperty("callId", callId)
        }
        sendMessage(json.toString())
        _callAccepted.value = true
    }

    fun hangUp(callId: String = "") {
        val json = JsonObject().apply {
            addProperty("type", "hangup")
            addProperty("callId", callId)
        }
        sendMessage(json.toString())
        _callAccepted.value = false
        _incomingCall.value = null
    }

    fun sendVideoFrame(frameData: ByteArray) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val base64 = android.util.Base64.encodeToString(frameData, android.util.Base64.NO_WRAP)
                val json = JsonObject().apply {
                    addProperty("type", "video_frame")
                    addProperty("data", base64)
                }
                sendMessage(json.toString())
            } catch (e: Exception) {
                Log.e(TAG, "Error sending video frame", e)
            }
        }
    }

    fun sendIceCandidate(candidate: String) {
        val json = JsonObject().apply {
            addProperty("type", "ice_candidate")
            addProperty("candidate", candidate)
        }
        sendMessage(json.toString())
    }

    fun sendOffer(sdp: String) {
        val json = JsonObject().apply {
            addProperty("type", "offer")
            addProperty("sdp", sdp)
        }
        sendMessage(json.toString())
    }

    fun sendAnswer(sdp: String) {
        val json = JsonObject().apply {
            addProperty("type", "answer")
            addProperty("sdp", sdp)
        }
        sendMessage(json.toString())
    }

    private fun sendMessage(message: String) {
        webSocket?.send(message)
    }

    fun disconnect() {
        webSocket?.close(1000, "Client disconnecting")
        _connectionState.value = ConnectionState.DISCONNECTED
    }

    enum class ConnectionState {
        CONNECTED, DISCONNECTED
    }

    companion object {
        private const val TAG = "SignalingClient"
    }
}
