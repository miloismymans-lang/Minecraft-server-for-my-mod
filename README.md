# Facetime Mod - Minecraft to Android Video Calling

A complete video calling system that allows Minecraft players to make video calls with Android app users using in-game phones and virtual cameras.

## Project Structure

```
Facetime/
├── mod/          # Minecraft Forge mod (1.26.4 / Forge 68.0.2)
├── app/          # Android application
└── server/       # WebSocket signaling server (Node.js)
```

## Features

### Minecraft Mod
- **In-game Phone Item**: Right-click to open phone UI
- **Virtual Camera**: Streams the Minecraft game view to mobile users
- **Video Calling**: Make and receive calls using phone numbers
- **Video Feed Display**: View incoming video from mobile users
- **Camera Toggle**: Turn virtual camera on/off during calls

### Android App
- **FaceTime-style Interface**: Clean, modern UI for video calls
- **Phone Camera Streaming**: Stream your phone camera to Minecraft players
- **Video Display**: View the Minecraft player's game view
- **Call Management**: Make calls, answer/decline incoming calls, hang up

### Signaling Server
- WebSocket-based real-time communication
- Call routing and management
- Video frame forwarding
- Connection state management

## Setup Instructions

### 1. Signaling Server

```bash
cd server
npm install
npm start
```

The server will run on `ws://localhost:8080` by default.

### 2. Minecraft Mod

**Prerequisites:**
- Java 21
- Minecraft 1.26.4
- Forge 68.0.2
- Minecraft 1.21.4
- Forge 54.0.2

**Build:**
```bash
cd mod
gradlew build
```

The compiled mod JAR will be in `mod/build/libs/`.

**Installation:**
1. Install Minecraft 1.21.4
2. Install Forge 54.0.2
3. Copy the mod JAR to your `.minecraft/mods` folder
4. Launch Minecraft

**Usage:**
1. In-game, obtain the Phone item: `/give @s facetime:phone`
2. Right-click to open the phone interface
3. Enter a phone number and click "Call"
4. Toggle camera on to stream your game view
5. Hang up to end the call

### 3. Android App

**Prerequisites:**
- Android Studio Arctic Fox or later
- Android SDK 24+ (Android 7.0+)
- Gradle 8.4

**Build:**
```bash
cd app
gradlew assembleDebug
```

The APK will be in `app/app/build/outputs/apk/debug/`.

**Or build in Android Studio:**
1. Open the `app` folder in Android Studio
2. Build > Build Bundle(s) / APK(s) > Build APK(s)

**Installation:**
1. Enable "Unknown Sources" in Android settings
2. Transfer the APK to your Android device
3. Install the APK
4. Grant camera and microphone permissions

**Usage:**
1. Open the app
2. Enter the Minecraft player's phone number
3. Tap "Call" to initiate a call
4. Toggle camera to stream your phone camera
5. Tap "Hang Up" to end the call

## Configuration

### Server URL

**Minecraft Mod:**
Edit `mod/src/main/java/com/facetime/client/CallManager.java`:
```java
private static final String SERVER_URL = "ws://YOUR_SERVER_IP:8080";
```

**Android App:**
Edit `app/app/src/main/java/com/facetime/app/network/SignalingClient.kt`:
```kotlin
class SignalingClient(private val serverUrl: String = "ws://YOUR_SERVER_IP:8080")
```

For Android emulator connecting to localhost, use `10.0.2.2` instead of `localhost`.

## Phone Numbers

Each user gets a unique phone number for identification. The system uses string-based phone numbers, so you can use:
- Numeric: "1234567890"
- Alphanumeric: "player1", "user123"
- Any unique identifier

## Technical Details

### Communication Flow
1. Both clients connect to the WebSocket signaling server
2. Caller sends call request with target phone number
3. Server routes call to recipient
4. Recipient accepts/declines call
5. Video frames are captured, encoded as JPEG, base64-encoded, and sent through the server
6. Frames are decoded and displayed on the other end

### Video Streaming
- **Minecraft**: Captures framebuffer at ~30 FPS, encodes as JPEG
- **Android**: Captures camera frames at ~10 FPS, encodes as JPEG
- **Compression**: JPEG quality 80% for bandwidth efficiency
- **Transport**: Base64-encoded via WebSocket

### Performance
- Video resolution is automatically scaled based on game/camera resolution
- Frame rate throttling prevents excessive bandwidth usage
- Asynchronous processing prevents game/app lag

## Troubleshooting

### Mod doesn't load
- Verify Minecraft version 1.26.4 and Forge 68.0.2
- Check logs in `.minecraft/logs/latest.log`
- Ensure Java 21 is installed

### Can't connect to server
- Verify server is running
- Check firewall settings
- Ensure correct server URL in both mod and app
- For Android emulator, use `10.0.2.2` instead of `localhost`

### No video feed
- Ensure camera is toggled on
- Check permissions (Android)
- Verify call is active
- Check server logs for errors

### Poor video quality
- Adjust JPEG quality in respective source files
- Reduce frame capture rate
- Ensure stable network connection

## Development

### Adding Features
- **Mod**: Add items/blocks in `com.facetime.init`
- **App**: Add screens in `com.facetime.app.ui`
- **Server**: Extend message handlers in `server.js`

### Testing
- Use Android emulator for app testing
- Use Minecraft's development environment for mod testing
- Test locally before deploying to external server

## License

MIT License - See LICENSE file for details

## Credits

Built with:
- Minecraft Forge
- Android Jetpack Compose
- WebSocket (ws, OkHttp)
- CameraX
- Node.js/Express
