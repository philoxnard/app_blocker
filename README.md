# App Blocker - Android App

A native Android application that blocks specified apps (Chrome and YouTube) when activated via QR code scanning.

## Features

- **QR Code Toggle**: Scan a single QR code to toggle app blocking on/off
- **Blocks Chrome Browser**: All Chrome variants (stable, beta, dev, canary)
- **Blocks YouTube**: Main YouTube app and YouTube TV
- **Accessibility Service**: Uses Android Accessibility Service for reliable app monitoring
- **Simple UI**: Clean interface showing status and blocked apps

## How It Works

1. The app uses Android's Accessibility Service to monitor when apps are launched
2. When activated (via QR code), it detects if a blocked app is being opened
3. If a blocked app is detected, it immediately returns to the home screen
4. A toast notification informs the user that the app is blocked

## QR Code

A single QR code has been generated in the project directory:

- `toggle_qr_code.png` - Scan this to **TOGGLE** app blocking on/off

You can print this or display it on another device to scan. Each scan will toggle between ACTIVE and INACTIVE states.

## Building the App

### Prerequisites

- **Android Studio** (Arctic Fox or newer)
- **Android SDK** with API level 34
- **JDK 8** or higher

### Build Steps

1. **Open the project in Android Studio**:
   ```bash
   # Launch Android Studio and select "Open an existing project"
   # Navigate to this directory
   ```

2. **Sync Gradle**:
   - Android Studio should automatically prompt you to sync
   - Or go to: File → Sync Project with Gradle Files

3. **Build the APK**:
   - For development: Build → Build Bundle(s) / APK(s) → Build APK(s)
   - For release: Build → Generate Signed Bundle / APK

4. **Install on device**:
   - Connect your Android device via USB (with USB debugging enabled)
   - Click the "Run" button (green play icon) in Android Studio
   - Or use command line:
     ```bash
     ./gradlew installDebug
     ```

### Building from Command Line

If you prefer command line without Android Studio:

```bash
# Build debug APK
./gradlew assembleDebug

# The APK will be at: app/build/outputs/apk/debug/app-debug.apk

# Install on connected device
./gradlew installDebug
```

## Setup and Usage

### First Time Setup

1. **Install the app** on your Android device
2. **Open the app**
3. **Enable Accessibility Service**:
   - Tap "Enable Accessibility Service" button
   - This opens Android Settings → Accessibility
   - Find "App Blocker" in the list
   - Toggle it ON
   - Accept the permissions warning
   - Return to the app

### Using the App

1. **Toggle Blocking**:
   - Tap "Scan QR Code" button
   - Scan the `toggle_qr_code.png`
   - Status toggles between "ACTIVE" (green) and "INACTIVE" (red)
   - When ACTIVE: Chrome and YouTube are blocked
   - When INACTIVE: Apps can be used normally

2. **When a blocked app is opened** (while ACTIVE):
   - The app immediately returns to home screen
   - A toast notification appears explaining the block

## Permissions Required

- **Camera**: For QR code scanning
- **Accessibility Service**: To monitor app launches (must be manually enabled)

## Blocked Apps

Currently configured to block:
- Chrome Browser (all variants: stable, beta, dev, canary)
- YouTube (main app and TV version)

### To Add More Apps to Block

Edit `AppBlockerService.kt:13` and add package names to the `blockedApps` set:

```kotlin
private val blockedApps = setOf(
    "com.android.chrome",
    "com.google.android.youtube",
    "com.example.anotherapp"  // Add more here
)
```

To find an app's package name, use:
```bash
adb shell pm list packages | grep <app-name>
```

## Project Structure

```
phoneapp/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/appblocker/
│   │   │   ├── MainActivity.kt           # Main UI and QR scanning
│   │   │   ├── AppBlockerService.kt      # Accessibility service for blocking
│   │   │   └── QRCodeGenerator.kt        # QR code generation utility
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml     # Main UI layout
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   └── colors.xml
│   │   │   └── xml/
│   │   │       └── accessibility_service_config.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle                      # App-level Gradle config
├── build.gradle                          # Project-level Gradle config
├── settings.gradle
├── generate_qr_codes.py                  # Script to generate QR code
└── toggle_qr_code.png                    # Toggle QR code
```

## Troubleshooting

### App blocking doesn't work
- Ensure Accessibility Service is enabled: Settings → Accessibility → App Blocker
- Restart the app after enabling the service
- Check that status shows "ACTIVE" after scanning the toggle code

### QR code scanning doesn't work
- Grant camera permission when prompted
- Ensure good lighting when scanning
- Hold the QR code steady in the camera view

### Can't find Accessibility Service in settings
- Make sure the app is installed
- Try rebooting the device
- Check that the app didn't get removed due to security policies

### Regenerate QR Codes
```bash
python3 generate_qr_codes.py
```

## Technical Details

- **Min SDK**: API 24 (Android 7.0)
- **Target SDK**: API 34 (Android 14)
- **Language**: Kotlin
- **Libraries**:
  - ZXing for QR code scanning
  - AndroidX Core and AppCompat
  - Material Design Components

## Security Note

This app uses the Accessibility Service, which is a powerful Android feature. The service only monitors app launches to block specified apps - it does not collect, store, or transmit any data.

## License

This is a personal project. Use and modify as needed.
