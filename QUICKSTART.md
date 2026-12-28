# Quick Start Guide - Facetime Mod

## What You've Got

A complete video calling system connecting Minecraft 1.26.4 players with Android mobile users:

- 📱 **Minecraft Mod**: In-game phone item with virtual camera streaming
- 📲 **Android App**: FaceTime-style mobile app with real camera
- 🌐 **Signaling Server**: Node.js WebSocket server to connect them

## Setup (5 minutes)

### Step 1: Start the Server (Do This First!)

```bash
cd server
npm install
npm start
```

You should see: `Facetime signaling server running on port 8080`

**Leave this running!** Open a new terminal for the next steps.

---

### Step 2: Build the Minecraft Mod

**Windows:**
```bash
cd mod
.\gradlew.bat build
```

**Mac/Linux:**
```bash
cd mod
chmod +x gradlew
./gradlew build
```

The mod JAR will be at: `mod/build/libs/facetime-mod-1.0.0.jar`

**Install it:**
1. Copy the JAR to your `.minecraft/mods/` folder
2. Make sure you have Minecraft 1.26.4 with Forge 68.0.2 installed
3. Launch Minecraft

---

### Step 3: Build the Android App

**Option A - Using Gradle (Windows):**
```bash
cd app
.\gradlew.bat assembleDebug
```

**Option B - Using Gradle (Mac/Linux):**
```bash
cd app
chmod +x gradlew
./gradlew assembleDebug
```

**Option C - Using Android Studio:**
1. Open Android Studio
2. File > Open > Select the `app` folder
3. Wait for Gradle sync
4. Build > Build Bundle(s) / APK(s) > Build APK(s)

The APK will be at: `app/app/build/outputs/apk/debug/app-debug.apk`

**Install it:**
1. Transfer the APK to your Android phone
2. Enable "Install from Unknown Sources"
3. Install the APK
4. Grant Camera and Microphone permissions

---

## First Call

### In Minecraft:
1. Get the phone: `/give @s facetime:phone`
2. Right-click to open the phone UI
3. Enter a phone number (e.g., "mobile1")
4. Click **Call**
5. Toggle **Camera ON** to stream your game view

### On Android:
1. Open the Facetime app
2. Enter a phone number (e.g., "minecraft1")
3. Tap **Call**
4. When you get an incoming call, tap **Accept**
5. Toggle camera to stream your phone camera

---

## Network Configuration

### Same Computer (Default)
- Minecraft and Server: Already configured ✅
- Android Emulator: Already configured to use `10.0.2.2` ✅
- Android Physical Device: See below ⬇️

### Android on Same WiFi as Computer

1. **Find your computer's IP address:**
   - Windows: `ipconfig` (look for IPv4 Address)
   - Mac/Linux: `ifconfig` or `ip addr`
   - Example: `192.168.1.100`

2. **Update Android app:**

   Edit: `app/app/src/main/java/com/facetime/app/network/SignalingClient.kt`
   
   Change:
   ```kotlin
   class SignalingClient(private val serverUrl: String = "ws://10.0.2.2:8080")
   ```
   
   To:
   ```kotlin
   class SignalingClient(private val serverUrl: String = "ws://192.168.1.100:8080")
   ```
   
   (Replace `192.168.1.100` with your actual IP)

3. **Rebuild the app** and reinstall the APK

### Different Networks (Advanced)

You'll need to:
- Port forward 8080 on your router
- Use your public IP address
- Update both mod and app with the public IP
- Consider security (this is for testing only!)

---

## Troubleshooting

### "Can't connect to server"
- ✅ Is the server running? Check the terminal
- ✅ Is firewall blocking port 8080? Allow it
- ✅ Using Android emulator? Must use `10.0.2.2`, not `localhost`
- ✅ Using real Android device? Must use computer's IP, not `localhost`

### "Mod won't load in Minecraft"
- ✅ Correct Minecraft version? (1.26.4)
- ✅ Correct Forge version? (68.0.2)
- ✅ Java 21 installed? Run `java -version`
- ✅ Check logs: `.minecraft/logs/latest.log`

### "No video showing"
- ✅ Is camera toggle ON? (button should say "Camera: ON")
- ✅ Are you actually in a call? (not just dialing)
- ✅ Check server terminal for errors
- ✅ Try ending and restarting the call

### "Gradle build failed"
- ✅ Internet connection? (needs to download dependencies)
- ✅ Run `gradlew clean` then try again
- ✅ Delete `.gradle` folder and try again

---

## Usage Tips

### Phone Numbers
- Can be anything: "player1", "phone123", "1234567890"
- Both parties need to know each other's numbers
- Numbers are case-sensitive

### Performance
- Lower resolution = better performance
- Adjust JPEG quality in source code if needed
- Video runs at ~30 FPS (Minecraft) and ~10 FPS (Android)

### Development
Run Minecraft mod in dev mode:
```bash
cd mod
.\gradlew.bat runClient
```

This launches Minecraft with the mod already loaded.

---

## What's Next?

Check out the full `README.md` for:
- Detailed technical information
- Architecture overview
- How to modify the code
- Advanced configuration options

## Need Help?

1. Check the server logs (terminal where you ran `npm start`)
2. Check Minecraft logs (`.minecraft/logs/latest.log`)
3. Check Android logcat in Android Studio
4. All issues? Check that the server is actually running!

---

**🎉 Enjoy your Minecraft-to-Mobile video calls!**
