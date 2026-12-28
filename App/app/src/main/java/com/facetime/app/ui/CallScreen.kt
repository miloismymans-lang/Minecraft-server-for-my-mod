package com.facetime.app.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.facetime.app.viewmodel.CallViewModel

@Composable
fun CallScreen(viewModel: CallViewModel = viewModel()) {
    val context = LocalContext.current
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val isInCall by viewModel.isInCall.collectAsState()
    val incomingCall by viewModel.incomingCall.collectAsState()
    val videoFrame by viewModel.videoFrame.collectAsState()
    val isCameraOn by viewModel.isCameraOn.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.connect()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A1A))
    ) {
        if (isInCall || incomingCall != null) {
            // Video call screen
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Video feed area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.Black)
                ) {
                    videoFrame?.let { frame ->
                        val bitmap = BitmapFactory.decodeByteArray(frame, 0, frame.size)
                        bitmap?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "Video Feed",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                    } ?: run {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Waiting for video...",
                                color = Color.White,
                                fontSize = 18.sp
                            )
                        }
                    }

                    // Local camera preview (small)
                    if (isCameraOn) {
                        Box(
                            modifier = Modifier
                                .padding(16.dp)
                                .size(120.dp, 160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.DarkGray)
                                .align(Alignment.TopEnd)
                        ) {
                            CameraPreview(
                                onFrameCaptured = { bytes ->
                                    viewModel.sendVideoFrame(bytes)
                                }
                            )
                        }
                    }
                }

                // Call controls
                CallControls(
                    isCameraOn = isCameraOn,
                    onToggleCamera = { viewModel.toggleCamera() },
                    onHangUp = { viewModel.hangUp() }
                )
            }
        } else {
            // Idle screen - phone number input
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Facetime",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 48.dp)
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { viewModel.updatePhoneNumber(it) },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF6200EE),
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = Color(0xFF6200EE),
                        unfocusedLabelColor = Color.Gray
                    )
                )

                Button(
                    onClick = { viewModel.makeCall() },
                    enabled = phoneNumber.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6200EE),
                        disabledContainerColor = Color.Gray
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Call",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Call",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Incoming call dialog
        incomingCall?.let { caller ->
            if (!isInCall) {
                IncomingCallDialog(
                    caller = caller,
                    onAccept = { viewModel.acceptCall(caller) },
                    onDecline = { viewModel.hangUp() }
                )
            }
        }
    }
}

@Composable
fun CallControls(
    isCameraOn: Boolean,
    onToggleCamera: () -> Unit,
    onHangUp: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF2B2B2B)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Camera toggle
            IconButton(
                onClick = onToggleCamera,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(if (isCameraOn) Color(0xFF6200EE) else Color.Gray)
            ) {
                Icon(
                    imageVector = if (isCameraOn) Icons.Default.Videocam else Icons.Default.VideocamOff,
                    contentDescription = "Toggle Camera",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Hang up
            IconButton(
                onClick = onHangUp,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.Red)
            ) {
                Icon(
                    imageVector = Icons.Default.CallEnd,
                    contentDescription = "Hang Up",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

@Composable
fun IncomingCallDialog(
    caller: String,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { },
        title = {
            Text(
                text = "Incoming Call",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(text = "Call from: $caller")
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Icon(imageVector = Icons.Default.Call, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Accept")
            }
        },
        dismissButton = {
            Button(
                onClick = onDecline,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red
                )
            ) {
                Icon(imageVector = Icons.Default.CallEnd, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Decline")
            }
        }
    )
}
