# Build Instructions

## Quick Start

### 1. Start the Signaling Server (Required First!)

```bash
cd server
npm install
npm start
```

Leave this running in a terminal window. The server must be running for the mod and app to communicate.

### 2. Build the Minecraft Mod

**Windows:**
```bash
cd mod
.\gradlew.bat build
```

**Linux/Mac:**
```bash
cd mod
./gradlew build
```

Output: `mod/build/libs/facetime-mod-1.0.0.jar`

### 3. Build the Android App

**Using Gradle (Windows):**
```bash
cd app
.\gradlew.bat assembleDebug
```

**Using Gradle (Linux/Mac):**
```bash
cd app
./gradlew assembleDebug
```

**Using Android Studio:**
1. Open Android Studio
2. File > Open > Select the `app` folder
3. Build > Build Bundle(s) / APK(s) > Build APK(s)

Output: `app/app/build/outputs/apk/debug/app-debug.apk`

## Installation

### Minecraft Mod
1. Install Minecraft 1.26.4
2. Install Forge 68.0.2 for 1.26.4
3. Copy `facetime-mod-1.0.0.jar` to `.minecraft/mods/`
4. Launch Minecraft with Forge profile

### Android App
1. Transfer APK to Android device
2. Enable "Install from Unknown Sources" in device settings
3. Install the APK
4. Grant camera and microphone permissions when prompted

## First Use

1. **Start the server** (must be running!)
2. **Get the phone item in Minecraft**: `/give @s facetime:phone`
3. **Right-click** the phone to open the interface
4. **On Android**, open the app
5. **Enter a phone number** (can be any string like "minecraft1" or "mobile1")
6. **Call each other** using the phone numbers

## Network Configuration

If running on different machines/networks:

### Find your server IP:
- Windows: `ipconfig`
- Linux/Mac: `ifconfig` or `ip addr`

### Update in Minecraft mod:
File: `mod/src/main/java/com/facetime/client/CallManager.java`
```java
private static final String SERVER_URL = "ws://YOUR_IP_HERE:8080";
```

### Update in Android app:
File: `app/app/src/main/java/com/facetime/app/network/SignalingClient.kt`
```kotlin
class SignalingClient(private val serverUrl: String = "ws://YOUR_IP_HERE:8080")
```

**Note for Android Emulator:**
- Use `10.0.2.2` instead of `localhost` to connect to host machine
- Use actual IP address if testing on physical device

## Troubleshooting

### Mod won't build
- Ensure Java 21 is installed: `java -version`
- Run `gradlew clean` then try building again
- Check internet connection (downloads dependencies)

### App won't build
- Ensure Android SDK is installed
- Update Android Studio to latest version
- Sync Gradle files in Android Studio

### Can't connect
- Verify server is running (you should see "Facetime signaling server running on port 8080")
- Check firewall isn't blocking port 8080
- Verify IP addresses are correct
- For Android emulator, use `10.0.2.2` not `localhost`

### No video
- Ensure camera toggle is ON (button should say "Camera: ON")
- Check that call is actually connected
- Verify network stability
- Check server logs for errors

## Development Mode

### Hot Reload Minecraft Mod
```bash
cd mod
.\gradlew.bat runClient
```

This launches Minecraft with the mod already loaded for testing.

### Android App with Emulator
1. Open Android Studio
2. Create/start an Android Virtual Device (AVD)
3. Run > Run 'app'

The app will be installed and launched in the emulator.
