# Deployment Guide

## Deploy to Your Phone

### Method 1: Using Android Studio (Easiest)

1. **Install Android Studio**
   - Download from: https://developer.android.com/studio
   - Install and complete the setup wizard
   - It will automatically install the Android SDK

2. **Open the Project**
   - Launch Android Studio
   - Click "Open" on the welcome screen
   - Navigate to and select the `phoneapp` folder
   - Wait for Gradle sync to complete (may take a few minutes the first time)

3. **Prepare Your Phone**
   - On your Android phone: Settings → About Phone
   - Tap "Build Number" 7 times to enable Developer Options
   - Go to Settings → Developer Options
   - Enable "USB Debugging"
   - Connect phone to computer via USB cable
   - Accept the "Allow USB Debugging" prompt on your phone

4. **Run the App**
   - In Android Studio, your phone should appear in the device dropdown (top toolbar)
   - Click the green "Run" button (play icon)
   - The app will build and install automatically
   - It will launch on your phone when done

### Method 2: Build APK and Install Manually

If you don't want to use Android Studio:

1. **Install Android SDK Command Line Tools**
   ```bash
   # On Ubuntu/Debian
   sudo apt install android-sdk

   # Or download from: https://developer.android.com/studio#command-tools
   ```

2. **Build the APK**
   ```bash
   cd /home/philoxnard/personal/phoneapp

   # First time only - accept licenses
   yes | sdkmanager --licenses

   # Build debug APK
   ./gradlew assembleDebug
   ```

   The APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

3. **Install via USB (ADB)**
   ```bash
   # Enable USB debugging on your phone first (see Method 1, step 3)

   # Install ADB if needed
   sudo apt install adb

   # Connect phone via USB, then:
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

4. **OR Install via File Transfer**
   - Copy `app-debug.apk` to your phone (USB, email, cloud storage, etc.)
   - On your phone: Settings → Security
   - Enable "Install from Unknown Sources" or "Install Unknown Apps"
   - Use a file manager to open the APK file
   - Tap "Install"

### Method 3: Using Wireless Debugging (Android 11+)

1. **Enable Wireless Debugging on Phone**
   - Settings → Developer Options → Wireless Debugging
   - Turn it ON
   - Tap "Pair device with pairing code"
   - Note the IP address and port

2. **Connect from Computer**
   ```bash
   # Pair first (one time only)
   adb pair <IP>:<PORT>
   # Enter the pairing code from your phone

   # Connect
   adb connect <IP>:<PORT>

   # Now install
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

## Making the App Widely Available

### Option 1: Google Play Store (Recommended for Wide Distribution)

**Pros:**
- Most trusted by users
- Automatic updates
- Largest reach
- Built-in payment system

**Cons:**
- $25 one-time developer registration fee
- App review process (can take days)
- Must comply with strict policies
- May have issues with Accessibility Service apps (Google scrutinizes these heavily)

**Steps:**
1. Create a Google Play Developer account: https://play.google.com/console
2. Pay the $25 registration fee
3. Build a signed release APK:
   ```bash
   # Generate signing key
   keytool -genkey -v -keystore my-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias my-key-alias

   # In Android Studio: Build → Generate Signed Bundle / APK
   # Or configure signing in build.gradle and run:
   ./gradlew assembleRelease
   ```
4. Create app listing (screenshots, description, privacy policy)
5. Submit for review
6. **Important**: You'll need to justify the Accessibility Service usage with a detailed explanation and video demo

### Option 2: F-Droid (Best for Open Source/Privacy-Focused)

**Pros:**
- Free and open source
- No registration fee
- Privacy-focused audience
- Reproducible builds

**Cons:**
- Smaller audience
- Must be open source
- Slower update process
- Manual submission process

**Steps:**
1. Open source your code (e.g., GitHub, GitLab)
2. Submit to F-Droid: https://f-droid.org/docs/Submitting_to_F-Droid/
3. Follow their metadata requirements
4. Wait for review and inclusion

### Option 3: Direct APK Distribution

**Pros:**
- Complete control
- No fees or reviews
- Instant updates
- No store policies

**Cons:**
- Users must enable "Unknown Sources"
- No automatic updates
- Security concerns for users
- Manual distribution

**Methods:**
- Host APK on your website
- Share via GitHub Releases
- Use services like APKPure, APKMirror (must contact them)
- Share directly with individuals

**Best Practice:**
```bash
# Build signed release APK
./gradlew assembleRelease

# Host on GitHub:
# 1. Create GitHub repository
# 2. Go to Releases → Create new release
# 3. Upload the APK file
# 4. Users download and install
```

### Option 4: Amazon Appstore

**Pros:**
- Free registration
- Access to Amazon device users
- Less strict than Google Play

**Cons:**
- Smaller audience
- Amazon device focus
- Still has review process

**Steps:**
1. Register at: https://developer.amazon.com/apps-and-games
2. Follow similar process to Google Play

### Option 5: Samsung Galaxy Store

**Pros:**
- Large Samsung user base
- Free registration
- Less competitive than Play Store

**Cons:**
- Samsung devices only
- Review process required

## Important Considerations for This App

### Accessibility Service Concerns

Your app uses Accessibility Services, which app stores scrutinize heavily because they can be misused. When submitting:

1. **Provide detailed justification:**
   - Explain exactly why you need it (app blocking functionality)
   - Show that you're not collecting data
   - Demonstrate it's the only way to achieve the functionality

2. **Privacy Policy Required:**
   - Even if you don't collect data, you need a privacy policy
   - Must explain Accessibility Service usage
   - Host it on a public URL

3. **Demo Video:**
   - Show exactly how the app works
   - Demonstrate the accessibility service in action
   - Prove it's not malicious

4. **Be Prepared for Rejection:**
   - Google Play often rejects Accessibility Service apps
   - Have a clear appeal ready with documentation

### Sample Privacy Policy Template

```
Privacy Policy for App Blocker

Last updated: [Date]

App Blocker ("we", "our", or "us") operates the App Blocker mobile application.

Data Collection:
- We do NOT collect, store, or transmit any user data
- We do NOT track usage or analytics
- All data remains on your device

Accessibility Service:
- Used solely to detect when specified apps are launched
- Does not read, store, or transmit any screen content
- No data is collected from other applications
- Service can be disabled at any time in Android Settings

Permissions:
- Camera: Used only for QR code scanning
- Accessibility Service: Used only to monitor app launches for blocking

Contact:
[Your email]

Changes to This Policy:
We may update this policy. Changes will be posted on this page.
```

## Recommendation

For your use case, I'd suggest:

1. **Personal/Friends Use**: Build APK and share directly
2. **Small Community**: Host on GitHub with releases
3. **Wide Distribution**: Try F-Droid first (if open source), then Google Play with detailed justification
4. **Quick Testing**: Use Android Studio method to install on your phone now

Would you like help with any specific distribution method?
