# Quick Start - Deploy App to Your Phone

Follow these simple steps to get your app on your phone!

## Step 1: Run Setup Script

Open a terminal in this directory and run:

```bash
cd /home/philoxnard/personal/phoneapp
./setup_android.sh
```

This will:
- Install Java
- Install Android SDK
- Install build tools
- Set up everything you need

**Note**: You'll be prompted for your password (it's normal for sudo commands).

This takes about 5-10 minutes depending on your internet speed.

## Step 2: Prepare Your Phone

While that's installing, prepare your phone:

1. **Enable Developer Options**:
   - Open Settings on your phone
   - Go to "About Phone"
   - Find "Build Number"
   - Tap it 7 times (you'll see a message saying "You are now a developer!")

2. **Enable USB Debugging**:
   - Go back to Settings
   - Find "Developer Options" (usually in System or Advanced)
   - Turn on "USB Debugging"

3. **Connect Your Phone**:
   - Plug your phone into your computer with a USB cable
   - On your phone, you'll see a popup "Allow USB Debugging?"
   - Check "Always allow from this computer"
   - Tap "OK"

## Step 3: Close and Reopen Terminal

After the setup script finishes, close your terminal and open a new one. This loads the new environment variables.

## Step 4: Build and Install

```bash
cd /home/philoxnard/personal/phoneapp
./build_and_install.sh
```

This will:
- Build the APK (first time takes 5-10 minutes as it downloads Gradle)
- Install it on your connected phone

## Step 5: Set Up the App on Your Phone

1. Open "App Blocker" on your phone
2. Tap "Enable Accessibility Service"
3. This opens Android Settings → Accessibility
4. Find "App Blocker" in the list
5. Toggle it ON
6. Accept the warning about accessibility services
7. Go back to the app

## Step 6: Test It!

1. Open `toggle_qr_code.png` on another device (computer, tablet, another phone)
   - Or print it out
2. In the App Blocker app, tap "Scan QR Code"
3. Point your phone camera at the QR code
4. Status should change to "ACTIVE" (green)
5. Try opening Chrome or YouTube - they should be blocked!
6. Scan the same QR code again to deactivate

## Troubleshooting

### "No device detected" when running build_and_install.sh

- Make sure USB Debugging is enabled
- Try unplugging and replugging the USB cable
- Check if you see the "Allow USB Debugging" popup on your phone
- Try a different USB cable or USB port

### Build fails with Java errors

- Make sure you closed and reopened your terminal after setup
- Run: `java -version` to verify Java is installed
- If not found, run the setup script again

### Phone not recognized

- Run: `adb devices`
- You should see your phone listed
- If it says "unauthorized", check your phone for the USB debugging prompt

### First build is very slow

- This is normal! The first build downloads Gradle and dependencies
- Can take 5-10 minutes
- Subsequent builds will be much faster

## Alternative: Manual APK Installation

If USB debugging isn't working, you can install manually:

1. Run: `./build_and_install.sh`
2. Even if no device is detected, the APK will be built
3. Copy `app/build/outputs/apk/debug/app-debug.apk` to your phone (via email, cloud storage, etc.)
4. On your phone:
   - Go to Settings → Security
   - Enable "Install Unknown Apps" for your file manager
   - Open the APK file with your file manager
   - Tap "Install"

## Need More Help?

- See `DEPLOY_GUIDE.md` for detailed deployment options
- See `README.md` for full project documentation
- Check that all scripts are executable: `ls -la *.sh`

## Summary

```bash
# One-time setup
./setup_android.sh
# Close and reopen terminal

# Every time you want to build/install
./build_and_install.sh
```

That's it! Enjoy your app blocker!
