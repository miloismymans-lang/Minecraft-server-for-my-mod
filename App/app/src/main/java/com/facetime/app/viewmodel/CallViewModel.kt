package com.facetime.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facetime.app.network.SignalingClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CallViewModel : ViewModel() {
    private val signalingClient = SignalingClient()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: StateFlow<String> = _phoneNumber

    private val _isInCall = MutableStateFlow(false)
    val isInCall: StateFlow<Boolean> = _isInCall

    private val _incomingCall = MutableStateFlow<String?>(null)
    val incomingCall: StateFlow<String?> = _incomingCall

    private val _videoFrame = MutableStateFlow<ByteArray?>(null)
    val videoFrame: StateFlow<ByteArray?> = _videoFrame

    private val _isCameraOn = MutableStateFlow(false)
    val isCameraOn: StateFlow<Boolean> = _isCameraOn

    private var currentCallId = ""

    init {
        viewModelScope.launch {
            signalingClient.incomingCall.collect { caller ->
                _incomingCall.value = caller
            }
        }

        viewModelScope.launch {
            signalingClient.callAccepted.collect { accepted ->
                if (accepted) {
                    _isInCall.value = true
                    _incomingCall.value = null
                } else {
                    _isInCall.value = false
                }
            }
        }

        viewModelScope.launch {
            signalingClient.videoFrame.collect { frame ->
                _videoFrame.value = frame
            }
        }
    }

    fun connect() {
        signalingClient.connect()
    }

    fun updatePhoneNumber(number: String) {
        _phoneNumber.value = number
    }

    fun makeCall() {
        if (_phoneNumber.value.isNotEmpty()) {
            signalingClient.makeCall(_phoneNumber.value)
            currentCallId = _phoneNumber.value
        }
    }

    fun acceptCall(callId: String) {
        signalingClient.acceptCall(callId)
        currentCallId = callId
        _isInCall.value = true
        _incomingCall.value = null
    }

    fun hangUp() {
        signalingClient.hangUp(currentCallId)
        _isInCall.value = false
        _incomingCall.value = null
        _isCameraOn.value = false
        _videoFrame.value = null
    }

    fun toggleCamera() {
        _isCameraOn.value = !_isCameraOn.value
    }

    fun sendVideoFrame(frameData: ByteArray) {
        if (_isInCall.value && _isCameraOn.value) {
            signalingClient.sendVideoFrame(frameData)
        }
    }

    override fun onCleared() {
        super.onCleared()
        signalingClient.disconnect()
    }
}
